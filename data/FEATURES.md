# GeneSafeRx Feature Documentation

> [!IMPORTANT]
> **Educational & Demonstration Disclaimer**: This dataset contains synthetic/dummy data for educational demonstration purposes only. The risk weights, rule interpretations, and risk labels are project-defined demonstration logic and are NOT clinically validated medical standards or dosing recommendations.

---

## Dataset Overview

- **Source File**: `data/patients_project.csv`
- **Output File**: `data/ml_dataset.csv`
- **Total Records**: `4,002`
- **Primary Key**: `patient_id`

---

## Target Leakage Warning

> [!WARNING]
> **Potential Target Leakage**: Features `f2` (combined risk score) and `f3` (high-risk indicator) are directly derived from the rule-based interpretation logic (`genotype_rules.csv` and `risk_weights.csv`) that also produces `risk_label`. 
> Including `f2` and `f3` as training features for machine learning models (e.g., Random Forest) to predict `risk_label` will result in target leakage and artificially inflated performance. This dataset demonstrates the end-to-end Machine Learning pipeline mechanics for educational prototyping, but does NOT represent an independent clinical predictive model.

---

## Feature Definitions & Schema

### 1. `patient_id`
- **Meaning**: Unique synthetic patient identifier.
- **Source**: `patients_project.csv` (column `patient_id`).
- **Encoding / Calculation**: String primary key preserved as-is.
- **Example**: `PA135312261`

### 2. `cyp2c9_encoded`
- **Meaning**: Categorical encoding of the CYP2C9 genotype metabolism tier.
- **Source**: `patients_project.csv` (column `cyp2c9`) mapped via `genotype_rules.csv`.
- **Encoding / Calculation**:
  - `0` = Normal metabolism (`*1/*1`)
  - `1` = Moderate metabolism (`*1/*2`)
  - `2` = Slow metabolism (`*1/*3`, `*1/*5`, `*1/*6`, `*1/*11`, `*1/*13`, `*1/*14`)
  - `3` = Very slow metabolism (`*2/*2`, `*2/*3`, `*3/*3`)
- **Example**: `0` (for `*1/*1`) or `2` (for `*1/*3`)

### 3. `vkorc1_encoded`
- **Meaning**: Categorical encoding of the VKORC1 genotype sensitivity tier.
- **Source**: `patients_project.csv` (column `vkorc1`) mapped via `genotype_rules.csv`.
- **Encoding / Calculation**:
  - `0` = Normal sensitivity (`G/G`)
  - `1` = High sensitivity (`A/G`)
  - `2` = Very high sensitivity (`A/A`)
- **Example**: `1` (for `A/G`)

### 4. `age`
- **Meaning**: Synthetic patient age in years.
- **Source**: `patients_project.csv` (column `age`).
- **Encoding / Calculation**: Continuous integer feature (range: 25 to 80).
- **Example**: `26`

### 5. `gender_encoded`
- **Meaning**: Binary encoding of patient gender.
- **Source**: `patients_project.csv` (column `gender`).
- **Encoding / Calculation**:
  - `0` = Male
  - `1` = Female
- **Example**: `1` (Female)

### 6. `weight`
- **Meaning**: Synthetic patient weight in kilograms (kg).
- **Source**: `patients_project.csv` (column `weight`).
- **Encoding / Calculation**: Continuous numeric feature (range: 45.0 to 120.0 kg).
- **Example**: `63.4`

### 7. `f1`
- **Meaning**: Count of non-normal genetic risk factors across CYP2C9 and VKORC1.
- **Source**: Derived from `cyp2c9` and `vkorc1` genotype interpretations.
- **Encoding / Calculation**:
  - `+1` if CYP2C9 is not "Normal metabolism"
  - `+1` if VKORC1 is not "Normal sensitivity"
  - Total range: `0`, `1`, or `2`
- **Example**: `1`

### 8. `f2`
- **Meaning**: Combined weighted genetic risk score.
- **Source**: Sum of points from `data/risk_weights.csv`.
- **Encoding / Calculation**: `weightMap[CYP2C9_metabolism] + weightMap[VKORC1_sensitivity]` (range: 20 to 90).
- **Example**: `40` (10 for Normal metabolism + 30 for High sensitivity)

### 9. `f3`
- **Meaning**: Binary high-risk indicator flag.
- **Source**: Derived from RuleEngine high-risk conditions.
- **Encoding / Calculation**:
  - `1` if CYP2C9 contains "Slow" (Slow / Very slow) OR VKORC1 contains "High" (High / Very high sensitivity).
  - `0` otherwise.
- **Example**: `1`

### 10. `risk_label`
- **Meaning**: Synthetic target risk classification label.
- **Source**: Output of project rule engine classification (`RiskCalculator`).
- **Encoding / Calculation**:
  - `HIGH`: if `f2 >= 60` or `f3 == 1`
  - `MODERATE`: if `f2 >= 30` (and `f3 == 0`)
  - `LOW`: if `f2 < 30` (mapped from project's `SAFE` tier)
- **Example**: `HIGH`
