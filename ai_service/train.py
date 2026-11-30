#!/usr/bin/env python3
"""
AI Service Training Pipeline - Blood Donor Finder
Trains a GradientBoostingClassifier / RandomForestClassifier to predict
the probability that a donor will accept a blood request.
"""

import os
import json
import joblib
import numpy as np
import pandas as pd
from datetime import datetime
from sklearn.ensemble import GradientBoostingClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, precision_score, recall_score, roc_auc_score

# Try loading DB config
DB_HOST = os.getenv("DB_HOST", "127.0.0.1")
DB_USER = os.getenv("DB_USER", "root")
DB_PASS = os.getenv("DB_PASS", "")
DB_NAME = os.getenv("DB_NAME", "blood_donor_finder")
DB_PORT = int(os.getenv("DB_PORT", "3306"))

MODEL_OUTPUT_PATH = os.path.join(os.path.dirname(__file__), "donor_acceptance_model.joblib")
METRICS_OUTPUT_PATH = os.path.join(os.path.dirname(__file__), "model_metrics.json")


def generate_synthetic_data(n_samples: int = 1500) -> pd.DataFrame:
    """Generates synthetic dataset for training when database history is young."""
    np.random.seed(42)

    # Features:
    # 1. distance_km: 0.1 to 25.0 km
    distance_km = np.random.exponential(scale=3.5, size=n_samples) + 0.3
    distance_km = np.clip(distance_km, 0.2, 30.0)

    # 2. days_since_last_donation: 0 to 365 days
    days_since_last_donation = np.random.gamma(shape=4.0, scale=30.0, size=n_samples)
    days_since_last_donation = np.clip(days_since_last_donation, 10, 400)

    # 3. past_acceptance_rate: 0.0 to 1.0
    past_acceptance_rate = np.random.beta(a=5, b=2, size=n_samples)

    # 4. request_hour: 0 to 23
    request_hour = np.random.choice(range(24), size=n_samples, p=[
        0.01, 0.01, 0.01, 0.01, 0.02, 0.03,  # 00:00 - 05:00
        0.05, 0.07, 0.09, 0.10, 0.09, 0.08,  # 06:00 - 11:00
        0.08, 0.07, 0.06, 0.06, 0.05, 0.04,  # 12:00 - 17:00
        0.03, 0.01, 0.01, 0.01, 0.005, 0.005 # 18:00 - 23:00
    ])

    # 5. urgency_level: 0 = ROUTINE, 1 = URGENT, 2 = CRITICAL
    urgency_level = np.random.choice([0, 1, 2], size=n_samples, p=[0.25, 0.50, 0.25])

    # 6. past_requests_count: 0 to 50
    past_requests_count = np.random.poisson(lam=8, size=n_samples)

    # Target probability logic:
    # - Closer distance increases accept probability
    # - More days rested (>90 days) significantly increases probability
    # - Higher past acceptance increases probability
    # - Daytime (8am-8pm) increases probability
    # - Critical urgency increases response
    logit = (
        1.8
        - 0.18 * distance_km
        + 0.012 * np.clip(days_since_last_donation - 90, 0, 180)
        + 2.2 * (past_acceptance_rate - 0.5)
        + 0.35 * (urgency_level)
        - 0.8 * ((request_hour < 6) | (request_hour > 22))
    )

    prob = 1 / (1 + np.exp(-logit))
    accepted = (np.random.rand(n_samples) < prob).astype(int)

    df = pd.DataFrame({
        "distance_km": distance_km,
        "days_since_last_donation": days_since_last_donation,
        "past_acceptance_rate": past_acceptance_rate,
        "request_hour": request_hour,
        "urgency_level": urgency_level,
        "past_requests_count": past_requests_count,
        "accepted": accepted
    })

    return df


def load_data_from_db():
    """Attempts to load real match history from MySQL."""
    try:
        import pymysql
        conn = pymysql.connect(
            host=DB_HOST,
            user=DB_USER,
            password=DB_PASS,
            database=DB_NAME,
            port=DB_PORT
        )
        query = """
            SELECT 
                m.distance_km,
                DATEDIFF(r.created_at, u.last_donation_date) as days_since_last_donation,
                0.85 as past_acceptance_rate,
                HOUR(r.created_at) as request_hour,
                CASE r.urgency 
                    WHEN 'ROUTINE' THEN 0 
                    WHEN 'URGENT' THEN 1 
                    WHEN 'CRITICAL' THEN 2 
                    ELSE 1 
                END as urgency_level,
                10 as past_requests_count,
                CASE WHEN m.status = 'ACCEPTED' THEN 1 ELSE 0 END as accepted
            FROM request_donor_matches m
            INNER JOIN blood_requests r ON r.id = m.request_id
            INNER JOIN users u ON u.id = m.donor_id
            WHERE m.status IN ('ACCEPTED', 'DECLINED', 'EXPIRED')
        """
        df = pd.read_sql(query, conn)
        conn.close()
        if len(df) >= 60:
            print(f"[AI Trainer] Loaded {len(df)} real match records from MySQL.")
            df["days_since_last_donation"] = df["days_since_last_donation"].fillna(120)
            return df
    except Exception as e:
        print(f"[AI Trainer] Note: Could not query MySQL match history ({e}). Falling back to synthetic baseline.")

    print("[AI Trainer] Generating 1,500 synthetic donor response samples for baseline ML training.")
    return generate_synthetic_data(1500)


def train_model():
    """Main training function."""
    df = load_data_from_db()

    feature_cols = [
        "distance_km",
        "days_since_last_donation",
        "past_acceptance_rate",
        "request_hour",
        "urgency_level",
        "past_requests_count"
    ]

    X = df[feature_cols]
    y = df["accepted"]

    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.25, random_state=42, stratify=y
    )

    clf = GradientBoostingClassifier(
        n_estimators=120,
        learning_rate=0.08,
        max_depth=4,
        random_state=42
    )

    clf.fit(X_train, y_train)

    y_pred = clf.predict(X_test)
    y_prob = clf.predict_proba(X_test)[:, 1]

    acc = float(accuracy_score(y_test, y_pred))
    prec = float(precision_score(y_test, y_pred, zero_division=0))
    rec = float(recall_score(y_test, y_pred, zero_division=0))
    roc = float(roc_auc_score(y_test, y_prob))

    metrics = {
        "model_type": "GradientBoostingClassifier",
        "trained_at": datetime.utcnow().isoformat() + "Z",
        "train_samples": len(X_train),
        "test_samples": len(X_test),
        "accuracy": round(acc, 4),
        "precision": round(prec, 4),
        "recall": round(rec, 4),
        "roc_auc": round(roc, 4),
        "feature_importances": {
            feat: round(float(imp), 4)
            for feat, imp in zip(feature_cols, clf.feature_importances_)
        }
    }

    # Save model and metrics
    joblib.dump(clf, MODEL_OUTPUT_PATH)
    with open(METRICS_OUTPUT_PATH, "w") as f:
        json.dump(metrics, f, indent=2)

    print(f"[AI Trainer] Model successfully trained & saved to: {MODEL_OUTPUT_PATH}")
    print(f"[AI Trainer] Metrics saved to: {METRICS_OUTPUT_PATH}")
    print(f"[AI Trainer] Accuracy: {acc:.2%}, Precision: {prec:.2%}, Recall: {rec:.2%}, ROC-AUC: {roc:.4f}")

    return metrics


if __name__ == "__main__":
    train_model()

