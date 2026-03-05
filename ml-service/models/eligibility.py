"""
Decision Tree Classifier for Eligibility Checking
Determines whether a student is eligible for a specific scholarship
"""

import numpy as np
from sklearn.tree import DecisionTreeClassifier
import joblib
import os

class EligibilityModel:
    def __init__(self):
        self.model = None
        self.category_map = {'General': 0, 'OBC': 1, 'SC': 2, 'ST': 3, 'EWS': 4, 'Minority': 5}
        self.course_map = {'B.Tech': 0, 'B.E.': 1, 'M.Tech': 2, 'M.E.': 3, 'BCA': 4,
                           'MCA': 5, 'B.Sc': 6, 'M.Sc': 7, 'MBA': 8, 'PhD': 9}
        self._train()

    def _train(self):
        """Train Decision Tree on synthetic eligibility data"""
        np.random.seed(42)
        n_samples = 500

        # Features: [gpa, income, category_encoded, course_encoded, min_gpa, max_income]
        gpa = np.random.uniform(4.0, 10.0, n_samples)
        income = np.random.randint(50000, 1000000, n_samples)
        category = np.random.randint(0, 6, n_samples)
        course = np.random.randint(0, 10, n_samples)
        min_gpa = np.random.uniform(5.0, 9.0, n_samples)
        max_income = np.random.randint(100000, 900000, n_samples)

        X = np.column_stack([gpa, income, category, course, min_gpa, max_income])

        # Label: eligible if GPA >= minGPA AND income <= maxIncome (with some noise)
        y = ((gpa >= min_gpa) & (income <= max_income)).astype(int)
        noise = np.random.random(n_samples) < 0.05
        y = np.where(noise, 1 - y, y)

        self.model = DecisionTreeClassifier(max_depth=8, min_samples_leaf=5, random_state=42)
        self.model.fit(X, y)

        model_path = os.path.join(os.path.dirname(__file__), 'eligibility_dt.pkl')
        joblib.dump(self.model, model_path)
        print(f"✅ Eligibility Decision Tree trained (accuracy: {self.model.score(X, y):.2%})")

    def check(self, data):
        """Check eligibility for a student-scholarship pair"""
        gpa = float(data.get('gpa', 0))
        income = int(data.get('income', 0))
        category = self.category_map.get(data.get('category', 'General'), 0)
        course = self.course_map.get(data.get('course', 'B.Tech'), 0)
        min_gpa = float(data.get('minGpa', 0) or 0)
        max_income = int(data.get('maxIncome', 0) or 0)

        features = np.array([[gpa, income, category, course, min_gpa, max_income]])

        prediction = self.model.predict(features)[0]
        probabilities = self.model.predict_proba(features)[0]
        confidence = float(max(probabilities))

        return {
            'eligible': bool(prediction == 1),
            'confidence': round(confidence, 4),
            'method': 'Decision Tree',
            'features_used': ['GPA', 'income', 'category', 'course'],
            'details': {
                'gpa_check': gpa >= min_gpa if min_gpa > 0 else True,
                'income_check': income <= max_income if max_income > 0 else True
            }
        }
