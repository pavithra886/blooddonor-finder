# Blood Donor AI Microservice

This microservice provides intelligent, multi-factor AI scoring for blood donor matching and predictive demand forecasting for the **Blood Donor Finder** ecosystem.

## Features
- **Transparent Rule-Based Scorer**: Implements exact breakdown matching Screen 14 (Blood compatibility 40 pts, Distance 30 pts, Rest period 20 pts, Reliability bonus 10 pts).
- **Machine Learning Acceptance Classifier**: GradientBoostingClassifier / RandomForest predicting the probability that a prospective donor will accept an emergency request.
- **Demand Forecasting**: `POST /predict-demand` estimates blood reserve requirements by blood group and locality.
- **Resilient Fallback**: Operates standalone or connected to the MySQL `blood_donor_finder` database. Automatically generates synthetic training baseline if the database history is young.

---

## Quickstart

### 1. Install Dependencies
```bash
cd ai_service
python -m venv venv
# Windows:
.\venv\Scripts\activate
# Linux/Mac:
source venv/bin/activate

pip install -r requirements.txt
```

### 2. Train the Model
Trains the model, generates `donor_acceptance_model.joblib`, and outputs metrics to `model_metrics.json`:
```bash
python train.py
```

### 3. Run the FastAPI Server
```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```
The interactive Swagger API documentation is immediately available at:
👉 **`http://localhost:8000/docs`**

---

## API Endpoints

### 1. `POST /score`
Scores and ranks a list of candidate donors for a specific emergency blood request.

**Sample Request:**
```json
{
  "request": {
    "id": "BL1042",
    "blood_group": "B+",
    "urgency": "URGENT",
    "hospital_lat": 12.9582,
    "hospital_lng": 77.6485,
    "needed_by": "Today, 2:00 PM"
  },
  "donors": [
    {
      "id": "d1",
      "name": "Aarav Sharma",
      "blood_group": "B+",
      "lat": 12.9784,
      "lng": 77.6408,
      "days_rested": 122,
      "reliability_score": 98
    },
    {
      "id": "d2",
      "name": "Priya Rao",
      "blood_group": "B-",
      "lat": 12.9812,
      "lng": 77.6425,
      "days_rested": 122,
      "reliability_score": 94
    }
  ]
}
```

**Sample Response:**
```json
{
  "success": true,
  "count": 2,
  "top_match_id": "d1",
  "matches": [
    {
      "donor_id": "d1",
      "donor_name": "Aarav Sharma",
      "blood_group": "B+",
      "distance_km": 1.2,
      "total_score": 98,
      "acceptance_probability": 0.942,
      "breakdown": {
        "blood_group_score": 40,
        "distance_score": 28,
        "rest_period_score": 20,
        "reliability_bonus": 10,
        "total_score": 98,
        "acceptance_probability": 0.942,
        "reason": "Optimal match: Exact B+ match, only 1.2 km away, fully rested (122 days), and high response probability."
      },
      "reason": "Optimal match: Exact B+ match, only 1.2 km away, fully rested (122 days), and high response probability."
    }
  ]
}
```

### 2. `POST /predict-demand`
Forecasts units needed by blood type.

**Request:**
```json
{
  "area": "Indiranagar, Bengaluru",
  "blood_group": "B+",
  "days_ahead": 7
}
```

### 3. `GET /health` & `GET /metrics`
Returns current service health, whether the joblib model is loaded in memory, and accuracy/precision/recall scores.

