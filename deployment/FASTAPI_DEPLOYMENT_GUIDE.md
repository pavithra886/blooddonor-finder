# FastAPI AI Microservice Deployment Guide (`ai_service/`)

## 1. Preserved Models & Assets
- `ai_service/donor_acceptance_model.joblib` (GradientBoostingClassifier)
- `ai_service/rag_engine.py` + `knowledge_base.py` + `vector_store.py` (SentenceTransformer `all-MiniLM-L6-v2` + FAISS 41 WHO/NBTC medical chunks + Gemini API with grounded fallback)

## 2. Installation
```powershell
cd ai_service
python -m venv venv
.\venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

## 3. Production Startup (Bind to Localhost Only)
Because `backend/controllers/AiController.php` and `backend/services/AiClient.php` proxy all AI calls server-to-server, bind Uvicorn to `127.0.0.1:8000` (do not expose port `8000` publicly):
```powershell
.\venv\Scripts\python.exe -m uvicorn main:app --host 127.0.0.1 --port 8000 --workers 1
```
*(Or `python main.py` from inside `ai_service/` with `venv` activated.)*

## 4. Health Check
```powershell
Invoke-WebRequest -Uri "http://127.0.0.1:8000/health" -UseBasicParsing
```
Expected: `200 OK` with `"status":"healthy"` and `"model_loaded":true`.
