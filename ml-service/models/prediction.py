"""
Random Forest Ensemble for Scholarship Match Prediction
Returns: match percentage, ranking score, selection probability
"""

import numpy as np
from sklearn.ensemble import RandomForestClassifier, RandomForestRegressor
import joblib
import os


class PredictionModel:
    def __init__(self):
        self.classifier = None
        self.regressor = None
        self.category_map = {'General': 0, 'OBC': 1, 'SC': 2, 'ST': 3, 'EWS': 4, 'Minority': 5}
        self.course_map = {'B.Tech': 0, 'B.E.': 1, 'M.Tech': 2, 'M.E.': 3, 'BCA': 4,
                           'MCA': 5, 'B.Sc': 6, 'M.Sc': 7, 'MBA': 8, 'PhD': 9}
        self._train()

    def _train(self):
        """Train Random Forest on synthetic scholarship-matching data"""
        np.random.seed(42)
        n = 1000

        # Student features
        gpa = np.random.uniform(4.0, 10.0, n)
        income = np.random.randint(50000, 1000000, n)
        category = np.random.randint(0, 6, n)
        course = np.random.randint(0, 10, n)

        # Scholarship features
        min_gpa = np.random.uniform(5.0, 9.0, n)
        max_income = np.random.randint(100000, 900000, n)
        amount = np.random.randint(10000, 150000, n)

        X = np.column_stack([gpa, income, category, course, min_gpa, max_income, amount])

        # Match score: weighted combination
        gpa_score = np.clip((gpa - min_gpa) / 3.0, 0, 1) * 40
        income_score = np.clip((max_income - income) / max_income, 0, 1) * 30
        base_score = 30 + gpa_score + income_score + np.random.normal(0, 5, n)
        match_scores = np.clip(base_score, 10, 99)

        # Selection probability
        selection_prob = np.clip(match_scores / 120 + np.random.normal(0, 0.05, n), 0.05, 0.95)

        # Binary: selected or not
        y_class = (match_scores > 60).astype(int)

        self.classifier = RandomForestClassifier(n_estimators=100, max_depth=10, random_state=42)
        self.classifier.fit(X, y_class)

        self.regressor = RandomForestRegressor(n_estimators=100, max_depth=10, random_state=42)
        self.regressor.fit(X, match_scores)

        model_dir = os.path.dirname(__file__)
        joblib.dump(self.classifier, os.path.join(model_dir, 'prediction_rf_clf.pkl'))
        joblib.dump(self.regressor, os.path.join(model_dir, 'prediction_rf_reg.pkl'))
        print(f"✅ Random Forest trained (classifier accuracy: {self.classifier.score(X, y_class):.2%})")

    def predict(self, data):
        """Predict match percentage, ranking score, selection probability"""
        gpa = float(data.get('gpa', 0))
        income = int(data.get('income', 0))
        category = self.category_map.get(data.get('category', 'General'), 0)
        course = self.course_map.get(data.get('course', 'B.Tech'), 0)
        min_gpa = float(data.get('minGpa', 0) or 0)
        max_income = int(data.get('maxIncome', 0) or 0)
        amount = int(data.get('amount', 50000) or 50000)

        features = np.array([[gpa, income, category, course, min_gpa, max_income, amount]])

        match_pct = float(np.clip(self.regressor.predict(features)[0], 10, 99))
        proba = self.classifier.predict_proba(features)[0]
        selection_prob = float(proba[1]) if len(proba) > 1 else 0.5

        ranking_score = round(match_pct * 0.6 + selection_prob * 40, 2)

        return {
            'matchPercentage': round(match_pct),
            'rankingScore': ranking_score,
            'selectionProbability': round(selection_prob, 4),
            'method': 'Random Forest (100 estimators)',
            'featureImportance': {
                'GPA': round(float(self.classifier.feature_importances_[0]), 3),
                'income': round(float(self.classifier.feature_importances_[1]), 3),
                'category': round(float(self.classifier.feature_importances_[2]), 3),
                'course': round(float(self.classifier.feature_importances_[3]), 3)
            }
        }
