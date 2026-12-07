import os
import pandas as pd
import numpy as np
import joblib
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from sklearn.metrics import accuracy_score, precision_recall_fscore_support, classification_report, confusion_matrix

def main():
    base_dir = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    model_path = os.path.join(base_dir, 'ml', 'model', 'random_forest.pkl')
    split_dir = os.path.join(base_dir, 'ml', 'data_splits')
    
    X_test = pd.read_csv(os.path.join(split_dir, 'X_test.csv'))
    y_test = pd.read_csv(os.path.join(split_dir, 'y_test.csv')).values.ravel()
    
    rf_model = joblib.load(model_path)
    y_pred = rf_model.predict(X_test)
    
    labels = ['LOW', 'MODERATE', 'HIGH']
    
    print("=== STEP 7: EVALUATION ON HELD-OUT TEST SET ===")
    acc = accuracy_score(y_test, y_pred)
    prec_m, rec_m, f1_m, _ = precision_recall_fscore_support(y_test, y_pred, average='macro')
    
    print(f"Test Accuracy:  {acc:.4f} ({acc*100:.2f}%)")
    print(f"Macro Precision: {prec_m:.4f}")
    print(f"Macro Recall:    {rec_m:.4f}")
    print(f"Macro F1-Score:  {f1_m:.4f}\n")
    
    print("--- Per-Class Performance ---")
    prec_p, rec_p, f1_p, supp_p = precision_recall_fscore_support(y_test, y_pred, labels=labels)
    for i, cls in enumerate(labels):
        print(f"  {cls:8s} -> Precision: {prec_p[i]:.4f} | Recall: {rec_p[i]:.4f} | F1-Score: {f1_p[i]:.4f} | Support: {supp_p[i]}")
        
    print("\n--- Full Classification Report ---")
    print(classification_report(y_test, y_pred, target_names=labels))
    
    cm = confusion_matrix(y_test, y_pred, labels=labels)
    print("--- Confusion Matrix ---")
    print(cm)
    
    # STEP 9: Generate Confusion Matrix Plot (Matplotlib)
    fig, ax = plt.subplots(figsize=(6, 5))
    cax = ax.matshow(cm, cmap=plt.cm.Blues)
    fig.colorbar(cax)
    
    ax.set_xticks(range(len(labels)))
    ax.set_yticks(range(len(labels)))
    ax.set_xticklabels(labels)
    ax.set_yticklabels(labels)
    
    plt.xlabel('Predicted Label', fontsize=12)
    plt.ylabel('Actual Label', fontsize=12)
    plt.title('Confusion Matrix - GeneSafeRx Random Forest', fontsize=12, pad=15)
    
    # Annotate counts inside matrix cells
    for i in range(cm.shape[0]):
        for j in range(cm.shape[1]):
            ax.text(j, i, str(cm[i, j]), ha='center', va='center',
                    color='white' if cm[i, j] > cm.max() / 2 else 'black', fontsize=14, fontweight='bold')
                    
    plt.tight_layout()
    cm_path = os.path.join(base_dir, 'ml', 'confusion_matrix.png')
    plt.savefig(cm_path, dpi=300)
    plt.close()
    print(f"\nConfusion matrix plot saved to: {cm_path}")
    
    # STEP 10: Feature Importance
    print("\n=== STEP 10: FEATURE IMPORTANCE ===")
    feature_names = list(X_test.columns)
    importances = rf_model.feature_importances_
    
    fi_df = pd.DataFrame({'Feature': feature_names, 'Importance': importances})
    fi_df = fi_df.sort_values(by='Importance', ascending=False).reset_index(drop=True)
    
    for idx, row in fi_df.iterrows():
        print(f"  {row['Feature']:15s}: {row['Importance']:.4f} ({row['Importance']*100:.2f}%)")
        
    # Generate Feature Importance Bar Plot (Matplotlib)
    fig, ax = plt.subplots(figsize=(8, 4.5))
    sorted_df = fi_df.sort_values(by='Importance', ascending=True)
    ax.barh(sorted_df['Feature'], sorted_df['Importance'], color='#2b5c8f')
    
    plt.xlabel('Feature Importance Score', fontsize=12)
    plt.ylabel('Feature', fontsize=12)
    plt.title('Random Forest Feature Importances', fontsize=13)
    
    for i, (val, name) in enumerate(zip(sorted_df['Importance'], sorted_df['Feature'])):
        ax.text(val + 0.005, i, f"{val:.4f}", va='center', fontsize=10)
        
    plt.tight_layout()
    fi_path = os.path.join(base_dir, 'ml', 'feature_importance.png')
    plt.savefig(fi_path, dpi=300)
    plt.close()
    print(f"Feature importance plot saved to: {fi_path}")

if __name__ == '__main__':
    main()
