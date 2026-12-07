import os
import json
import pandas as pd
import joblib
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

# Initialize FastAPI App
app = FastAPI(
    title="GeneSafeRx ML Risk Prediction API",
    description="Educational prototype REST API serving Random Forest Warfarin risk predictions.",
    version="1.0.0"
)

# Global model and feature specs
MODEL = None
FEATURE_ORDER = None
CLASSES = None

def load_ml_model():
    global MODEL, FEATURE_ORDER, CLASSES
    base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    model_path = os.path.join(base_dir, 'ml', 'model', 'random_forest.pkl')
    features_path = os.path.join(base_dir, 'ml', 'model', 'features.json')
    
    if not os.path.exists(model_path):
        raise FileNotFoundError(f"Model file not found at: {model_path}")
    if not os.path.exists(features_path):
        raise FileNotFoundError(f"Features file not found at: {features_path}")
        
    MODEL = joblib.load(model_path)
    with open(features_path, 'r', encoding='utf-8') as f:
        FEATURE_ORDER = json.load(f)
    CLASSES = list(MODEL.classes_)
    print(f"Loaded ML Model successfully. Classes: {CLASSES}. Features: {FEATURE_ORDER}")

# Load model on module import/startup
load_ml_model()

# Pydantic Request Model
class PredictRequest(BaseModel):
    cyp2c9_encoded: int = Field(..., description="CYP2C9 metabolism tier (0=Normal, 1=Moderate, 2=Slow, 3=Very slow)")
    vkorc1_encoded: int = Field(..., description="VKORC1 sensitivity tier (0=Normal, 1=High, 2=Very high)")
    age: int = Field(..., ge=1, le=120, description="Patient age in years")
    gender_encoded: int = Field(..., description="Gender (0=Male, 1=Female)")
    weight: float = Field(..., gt=0, description="Patient weight in kg")
    f1: int = Field(..., ge=0, le=2, description="Non-normal genetic factor count (0, 1, or 2)")

    class Config:
        json_schema_extra = {
            "example": {
                "cyp2c9_encoded": 0,
                "vkorc1_encoded": 1,
                "age": 45,
                "gender_encoded": 1,
                "weight": 65.5,
                "f1": 1
            }
        }

@app.get("/health")
def health_check():
    """Health check endpoint confirming API status and model load state."""
    return {
        "status": "ok",
        "model_loaded": MODEL is not None,
        "classes": CLASSES,
        "feature_order": FEATURE_ORDER
    }

@app.post("/predict")
def predict_risk(request: PredictRequest):
    """Predicts Warfarin response risk level (LOW, MODERATE, HIGH) and returns class probabilities."""
    if MODEL is None or FEATURE_ORDER is None:
        raise HTTPException(status_code=500, detail="ML model is not loaded.")
        
    # Arrange features in exact training feature order
    req_dict = request.model_dump()
    input_row = [req_dict[feat] for feat in FEATURE_ORDER]
    df_input = pd.DataFrame([input_row], columns=FEATURE_ORDER)
    
    # Predict risk level and probabilities
    pred_label = MODEL.predict(df_input)[0]
    prob_values = MODEL.predict_proba(df_input)[0]
    
    probabilities = {cls: round(float(prob), 4) for cls, prob in zip(CLASSES, prob_values)}
    
    return {
        "risk_level": pred_label,
        "probabilities": probabilities
    }
