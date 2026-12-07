# GeneSafeRx Machine Learning Module

> [!IMPORTANT]
> **Educational & Prototype Disclaimer**: This Random Forest model is trained on synthetic/dummy data for educational demonstration purposes only. The model's performance on synthetic data MUST NOT be interpreted as clinical predictive accuracy or real-world medical validation. It does NOT provide autonomous Warfarin dosing recommendations.

---

## Module Overview & Purpose

The **GeneSafeRx Machine Learning Module** implements an end-to-end multi-class classification pipeline using `sklearn.ensemble.RandomForestClassifier`. The module models patient risk levels (`LOW`, `MODERATE`, `HIGH`) for Warfarin response based on genetic and demographic feature inputs.

---

## Pipeline Architecture & Directory Structure

```text
ml/
├── data_splits/
│   ├── X_train.csv
│   ├── X_test.csv
│   ├── y_train.csv
│   └── y_test.csv
├── model/
│   ├── random_forest.pkl       # Serialized trained RandomForestClassifier (joblib)
│   └── features.json           # Ordered feature list specification
├── train_model.py              # Data loading, split, 5-fold CV, and model training
├── evaluate_model.py           # Evaluation metrics & Matplotlib plot generator
├── predict.py                  # Inference script returning predicted risk & class probabilities
├── confusion_matrix.png        # Matplotlib visualization of test set confusion matrix
├── feature_importance.png      # Matplotlib visualization of feature importance scores
└── README.md                   # Module documentation and disclaimers
```

---

## Dataset & Features

- **Source Dataset**: `data/ml_dataset.csv` (4,002 total patient records).
- **Target Variable ($y$)**: `risk_label` (`LOW`, `MODERATE`, `HIGH`).

### Selected Features ($X$)
1. `cyp2c9_encoded`: Numeric encoding of CYP2C9 metabolism tier (`0` = Normal, `1` = Moderate, `2` = Slow, `3` = Very slow).
2. `vkorc1_encoded`: Numeric encoding of VKORC1 sensitivity tier (`0` = Normal, `1` = High, `2` = Very high).
3. `age`: Patient age in years (continuous numeric: 25–80).
4. `gender_encoded`: Binary gender encoding (`0` = Male, `1` = Female).
5. `weight`: Patient weight in kg (continuous numeric: 45.0–120.0).
6. `f1`: Count of non-normal genetic factors (`0`, `1`, or `2`).

### Excluded Features
- `patient_id`: Unique primary key string (non-predictive identifier).
- `f2`: Combined weighted risk score.
- `f3`: High-risk flag indicator.

---

## Target Leakage Warning & Justification

> [!WARNING]
> **Why `f2` and `f3` are Excluded**: Features `f2` and `f3` are directly computed using the exact rule-based formulas (`genotype_rules.csv` and `risk_weights.csv`) that define `risk_label`. Including `f2` and `f3` in $X$ would cause severe **target leakage** and yield artificially perfect metrics ($100\%$ accuracy). Excluding them forces the Random Forest model to learn non-trivial decision boundaries directly from genetic variants and demographic attributes.

---

## Methodology & Training Setup

1. **Train/Test Split**: 80% Training (`3,201` records), 20% Testing (`801` records). Stratified by `risk_label` with reproducible `random_state = 42`.
2. **Cross-Validation**: 5-Fold Stratified K-Fold CV on training data (`shuffle=True`, `random_state=42`).
3. **Classifier**: `sklearn.ensemble.RandomForestClassifier(random_state=42)`.

---

## Prediction & Inference Process

The inference engine `ml/predict.py` exposes a `predict(feature_dict)` method:
1. Validates that all 6 required feature keys exist.
2. Orders features strictly according to `ml/model/features.json`.
3. Runs `model.predict()` to return predicted risk label (`LOW`, `MODERATE`, `HIGH`).
4. Runs `model.predict_proba()` to extract exact class confidence probabilities.
