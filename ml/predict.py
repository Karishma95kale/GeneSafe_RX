import os
import json
import pandas as pd
import joblib

class RiskPredictor:
    def __init__(self, model_dir=None):
        if model_dir is None:
            base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
            model_dir = os.path.join(base_dir, 'ml', 'model')
            
        self.model_path = os.path.join(model_dir, 'random_forest.pkl')
        self.features_path = os.path.join(model_dir, 'features.json')
        
        if not os.path.exists(self.model_path) or not os.path.exists(self.features_path):
            raise FileNotFoundError(f"Model or features file missing in {model_dir}")
            
        self.model = joblib.load(self.model_path)
        with open(self.features_path, 'r', encoding='utf-8') as f:
            self.expected_features = json.load(f)
            
        self.classes = list(self.model.classes_)

    def predict(self, feature_dict):
        """
        Accepts a dict or pandas Series containing patient features.
        Returns a dict with predicted risk label and probabilities.
        """
        input_data = []
        for feat in self.expected_features:
            if feat not in feature_dict:
                raise ValueError(f"Missing required feature: {feat}")
            input_data.append(feature_dict[feat])
            
        df_input = pd.DataFrame([input_data], columns=self.expected_features)
        
        pred_label = self.model.predict(df_input)[0]
        prob_values = self.model.predict_proba(df_input)[0]
        
        probabilities = {cls: round(float(prob), 4) for cls, prob in zip(self.classes, prob_values)}
        
        return {
            'predicted_risk': pred_label,
            'probabilities': probabilities
        }

def run_test_sample():
    base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    dataset_path = os.path.join(base_dir, 'data', 'ml_dataset.csv')
    
    predictor = RiskPredictor()
    df = pd.read_csv(dataset_path)
    
    print("=== STEP 13: TEST PREDICTION SCRIPT ===")
    print("Testing model predictions on sample patient records from ml_dataset.csv:\n")
    
    sample_indices = [0, 10, 50, 100, 500]
    for idx in sample_indices:
        row = df.iloc[idx]
        patient_id = row['patient_id']
        actual_label = row['risk_label']
        
        feat_dict = {
            'cyp2c9_encoded': row['cyp2c9_encoded'],
            'vkorc1_encoded': row['vkorc1_encoded'],
            'age': row['age'],
            'gender_encoded': row['gender_encoded'],
            'weight': row['weight'],
            'f1': row['f1']
        }
        
        res = predictor.predict(feat_dict)
        pred_label = res['predicted_risk']
        probs = res['probabilities']
        
        match_str = "MATCH" if pred_label == actual_label else "MISMATCH"
        print(f"Patient ID: {patient_id}")
        print(f"  Inputs: CYP2C9={row['cyp2c9_encoded']}, VKORC1={row['vkorc1_encoded']}, Age={row['age']}, Gender={row['gender_encoded']}, Weight={row['weight']}, f1={row['f1']}")
        print(f"  Actual Label:    {actual_label}")
        print(f"  Predicted Label: {pred_label} ({match_str})")
        print(f"  Probabilities:   {probs}\n")

if __name__ == '__main__':
    run_test_sample()
