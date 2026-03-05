"""
ScholarSpot ML Model Training Script
Trains all models using sample dataset and saves to disk
"""

import pandas as pd
import numpy as np
from sklearn.tree import DecisionTreeClassifier
from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, classification_report
import joblib
import os

def train_all():
    print("=" * 60)
    print("ScholarSpot ML Model Training")
    print("=" * 60)

    # Load dataset
    data_path = os.path.join(os.path.dirname(__file__), 'data', 'sample_dataset.csv')
    df = pd.read_csv(data_path)
    print(f"\n📊 Dataset loaded: {len(df)} records")

    # Encode categoricals
    cat_map = {'General': 0, 'OBC': 1, 'SC': 2, 'ST': 3, 'EWS': 4, 'Minority': 5}
    course_map = {'B.Tech': 0, 'B.E.': 1, 'M.Tech': 2, 'M.E.': 3, 'BCA': 4,
                  'MCA': 5, 'B.Sc': 6, 'M.Sc': 7, 'MBA': 8, 'PhD': 9}

    df['category_enc'] = df['category'].map(cat_map).fillna(0)
    df['course_enc'] = df['course'].map(course_map).fillna(0)

    features = ['gpa', 'income', 'category_enc', 'course_enc']
    X = df[features].values

    # ---- 1. Decision Tree (Eligibility) ----
    print("\n🌲 Training Decision Tree (Eligibility)...")
    y_elig = df['eligible'].values
    X_train, X_test, y_train, y_test = train_test_split(X, y_elig, test_size=0.2, random_state=42)

    dt = DecisionTreeClassifier(max_depth=8, min_samples_leaf=3, random_state=42)
    dt.fit(X_train, y_train)
    dt_acc = accuracy_score(y_test, dt.predict(X_test))
    print(f"   Accuracy: {dt_acc:.2%}")
    print(f"   Feature Importance: {dict(zip(features, dt.feature_importances_.round(3)))}")

    joblib.dump(dt, os.path.join(os.path.dirname(__file__), 'models', 'eligibility_dt.pkl'))

    # ---- 2. Random Forest (Prediction) ----
    print("\n🌳 Training Random Forest (Prediction)...")
    y_selected = df['selected'].values
    y_match = df['match_score'].values

    rf_clf = RandomForestClassifier(n_estimators=100, max_depth=10, random_state=42)
    rf_clf.fit(X_train, y_train)
    rf_acc = accuracy_score(y_test, rf_clf.predict(X_test))
    print(f"   Classifier Accuracy: {rf_acc:.2%}")

    rf_reg = RandomForestRegressor(n_estimators=100, max_depth=10, random_state=42)
    X_train_r, X_test_r, y_train_r, y_test_r = train_test_split(X, y_match, test_size=0.2, random_state=42)
    rf_reg.fit(X_train_r, y_train_r)
    r2 = rf_reg.score(X_test_r, y_test_r)
    print(f"   Regressor R²: {r2:.4f}")

    joblib.dump(rf_clf, os.path.join(os.path.dirname(__file__), 'models', 'prediction_rf_clf.pkl'))
    joblib.dump(rf_reg, os.path.join(os.path.dirname(__file__), 'models', 'prediction_rf_reg.pkl'))

    # ---- Summary ----
    print("\n" + "=" * 60)
    print("✅ All models trained successfully!")
    print(f"   Decision Tree Accuracy:  {dt_acc:.2%}")
    print(f"   Random Forest Accuracy:  {rf_acc:.2%}")
    print(f"   Regression R² Score:     {r2:.4f}")
    print("   Collaborative Filtering: Initialized at runtime")
    print("=" * 60)


if __name__ == '__main__':
    train_all()
