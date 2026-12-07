import os
import json
import pandas as pd
import numpy as np
from sklearn.model_selection import train_test_split, StratifiedKFold, cross_val_score
from sklearn.ensemble import RandomForestClassifier
import joblib

def main():
    base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    dataset_path = os.path.join(base_dir, 'data', 'ml_dataset.csv')
    model_dir = os.path.join(base_dir, 'ml', 'model')
    os.makedirs(model_dir, exist_ok=True)
    
    print("=== STEP 2: LOAD DATASET ===")
    df = pd.read_csv(dataset_path)
    print(f"Dataset Loaded: {len(df)} rows, {len(df.columns)} columns")
    print(f"Missing values: {df.isnull().sum().sum()}")
    
    # Feature Selection
    feature_cols = ['cyp2c9_encoded', 'vkorc1_encoded', 'age', 'gender_encoded', 'weight', 'f1']
    target_col = 'risk_label'
    
    print("\n=== STEP 3: SELECT FEATURES ===")
    print(f"Features (X): {feature_cols}")
    print(f"Excluded Features: ['patient_id', 'f2', 'f3']")
    print(f"Target (y): {target_col}")
    
    X = df[feature_cols]
    y = df[target_col]
    
    print("\n=== STEP 4: CHECK CLASS DISTRIBUTION ===")
    class_counts = y.value_counts()
    class_percents = y.value_counts(normalize=True) * 100
    for cls in ['LOW', 'MODERATE', 'HIGH']:
        count = class_counts.get(cls, 0)
        pct = class_percents.get(cls, 0.0)
        print(f"  {cls}: {count} records ({pct:.2f}%)")
        
    print("\n=== STEP 5: TRAIN/TEST SPLIT (80/20 Stratified, random_state=42) ===")
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.20, stratify=y, random_state=42
    )
    print(f"Training Set: {len(X_train)} samples")
    print(f"Testing Set:  {len(X_test)} samples")
    
    # Save split datasets for evaluate_model.py
    split_dir = os.path.join(base_dir, 'ml', 'data_splits')
    os.makedirs(split_dir, exist_ok=True)
    X_train.to_csv(os.path.join(split_dir, 'X_train.csv'), index=False)
    X_test.to_csv(os.path.join(split_dir, 'X_test.csv'), index=False)
    y_train.to_csv(os.path.join(split_dir, 'y_train.csv'), index=False)
    y_test.to_csv(os.path.join(split_dir, 'y_test.csv'), index=False)
    
    print("\n=== STEP 6: RANDOM FOREST TRAINING ===")
    rf_model = RandomForestClassifier(random_state=42)
    rf_model.fit(X_train, y_train)
    print("RandomForestClassifier trained successfully.")
    
    print("\n=== STEP 8: CROSS VALIDATION (5-Fold StratifiedKFold) ===")
    skf = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)
    cv_scores = cross_val_score(rf_model, X_train, y_train, cv=skf, scoring='accuracy')
    print(f"5-Fold CV Accuracies: {np.round(cv_scores, 4)}")
    print(f"Mean CV Accuracy:    {cv_scores.mean():.4f} ({cv_scores.mean()*100:.2f}%)")
    print(f"CV Standard Dev:     {cv_scores.std():.4f}")
    
    print("\n=== STEP 11: SAVE MODEL & FEATURES ===")
    model_path = os.path.join(model_dir, 'random_forest.pkl')
    features_path = os.path.join(model_dir, 'features.json')
    
    joblib.dump(rf_model, model_path)
    with open(features_path, 'w', encoding='utf-8') as f:
        json.dump(feature_cols, f, indent=2)
        
    print(f"Model saved to:    {model_path}")
    print(f"Features saved to: {features_path}")

if __name__ == '__main__':
    main()
