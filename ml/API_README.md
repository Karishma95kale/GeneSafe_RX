# GeneSafeRx Python ML Prediction API

> [!IMPORTANT]
> **Educational & Prototype Disclaimer**:
> 1. This API is an educational/synthetic prototype demonstration.
> 2. The Random Forest model was trained using the project's synthetic dataset (`data/ml_dataset.csv`).
> 3. The risk labels (`LOW`, `MODERATE`, `HIGH`) are derived from the project's synthetic rule-based logic.
> 4. Model performance must NOT be interpreted as clinical predictive accuracy or real-world medical validation.
> 5. This system is decision-support only and does NOT independently prescribe or recommend a Warfarin dose.

---

## 1. Environment & Installation

To install all required dependencies for the API service:

```bash
pip install -r ml/requirements.txt
```

---

## 2. How to Start the API Server

From the project root directory (`DrugResponseProject/`), run:

```bash
python -m uvicorn ml.api:app --host 127.0.0.1 --port 8000 --reload
```

- **Base API URL**: `http://127.0.0.1:8000`
- **Interactive Swagger Documentation**: `http://127.0.0.1:8000/docs`
- **ReDoc Documentation**: `http://127.0.0.1:8000/redoc`

---

## 3. Model & Feature Specification

- **Model File**: `ml/model/random_forest.pkl`
- **Feature Specification File**: `ml/model/features.json`
- **Exact Input Feature Order**:
  1. `cyp2c9_encoded` (int: 0=Normal, 1=Moderate, 2=Slow, 3=Very slow)
  2. `vkorc1_encoded` (int: 0=Normal, 1=High, 2=Very high)
  3. `age` (int: patient age in years)
  4. `gender_encoded` (int: 0=Male, 1=Female)
  5. `weight` (float: weight in kg)
  6. `f1` (int: count of non-normal genetic factors, range 0–2)

> [!NOTE]
> `patient_id`, `f2`, and `f3` must **NOT** be sent to the `/predict` endpoint.

---

## 4. API Endpoints Contract

### `GET /health`
Checks the operational status of the API and verifies that the Random Forest model is loaded.

- **Request**: `GET http://127.0.0.1:8000/health`
- **Response JSON Example**:
  ```json
  {
    "status": "ok",
    "model_loaded": true,
    "classes": ["HIGH", "LOW", "MODERATE"],
    "feature_order": ["cyp2c9_encoded", "vkorc1_encoded", "age", "gender_encoded", "weight", "f1"]
  }
  ```

---

### `POST /predict`
Submits patient feature values and receives the predicted risk level (`LOW`, `MODERATE`, `HIGH`) along with exact class probabilities calculated via `model.predict_proba()`.

- **Request**: `POST http://127.0.0.1:8000/predict`
- **Header**: `Content-Type: application/json`
- **Request JSON Example**:
  ```json
  {
    "cyp2c9_encoded": 0,
    "vkorc1_encoded": 1,
    "age": 45,
    "gender_encoded": 1,
    "weight": 65.5,
    "f1": 1
  }
  ```
- **Response JSON Example**:
  ```json
  {
    "risk_level": "HIGH",
    "probabilities": {
      "HIGH": 1.0,
      "LOW": 0.0,
      "MODERATE": 0.0
    }
  }
  ```
