"""
Collaborative Filtering for Personalized Scholarship Recommendations
Uses item-based similarity to recommend scholarships based on similar student profiles
"""

import numpy as np
from sklearn.metrics.pairwise import cosine_similarity


class RecommendationModel:
    def __init__(self):
        self.category_map = {'General': 0, 'OBC': 1, 'SC': 2, 'ST': 3, 'EWS': 4, 'Minority': 5}
        self.course_map = {'B.Tech': 0, 'B.E.': 1, 'M.Tech': 2, 'M.E.': 3, 'BCA': 4,
                           'MCA': 5, 'B.Sc': 6, 'M.Sc': 7, 'MBA': 8, 'PhD': 9}

        # Synthetic historical student-scholarship interaction matrix
        np.random.seed(42)
        self.n_students = 200
        self.n_scholarships = 20
        self._build_interaction_matrix()
        print("✅ Collaborative Filtering model initialized")

    def _build_interaction_matrix(self):
        """Build synthetic student-scholarship interaction matrix"""
        self.interaction_matrix = np.random.rand(self.n_students, self.n_scholarships)
        # Sparsify - not every student applied to every scholarship
        mask = np.random.random((self.n_students, self.n_scholarships)) > 0.7
        self.interaction_matrix *= mask

        # Student feature matrix for finding similar students
        self.student_features = np.column_stack([
            np.random.uniform(4.0, 10.0, self.n_students),  # GPA
            np.random.randint(50000, 1000000, self.n_students),  # Income
            np.random.randint(0, 6, self.n_students),  # Category
            np.random.randint(0, 10, self.n_students),  # Course
        ])

    def _find_similar_students(self, student_vec, k=20):
        """Find k most similar students using cosine similarity"""
        # Normalize income to same scale as other features
        normalized_features = self.student_features.copy()
        normalized_features[:, 1] = normalized_features[:, 1] / 1000000.0  # Scale income

        student_normalized = student_vec.copy()
        student_normalized[1] = student_normalized[1] / 1000000.0

        similarities = cosine_similarity([student_normalized], normalized_features)[0]
        top_k_indices = np.argsort(similarities)[-k:]
        return top_k_indices, similarities[top_k_indices]

    def recommend(self, student, scholarships):
        """Generate personalized scholarship recommendations"""
        gpa = float(student.get('gpa', 7.0))
        income = int(student.get('income', 300000))
        category = self.category_map.get(student.get('category', 'General'), 0)
        course = self.course_map.get(student.get('course', 'B.Tech'), 0)

        student_vec = np.array([gpa, income, category, course], dtype=float)

        # Find similar students
        similar_indices, similarities = self._find_similar_students(student_vec)

        results = []
        for sch in scholarships:
            sid = int(sch.get('id', 0))
            sch_idx = sid % self.n_scholarships

            # Collaborative filtering score from similar students
            weighted_scores = self.interaction_matrix[similar_indices, sch_idx] * similarities
            cf_score = np.mean(weighted_scores) * 100

            # Content-based score (rule matching)
            cb_score = 50.0
            min_gpa = float(sch.get('minGpa', 0) or 0)
            max_income = int(sch.get('maxIncome', 0) or 0)

            if min_gpa > 0 and gpa >= min_gpa:
                cb_score += 20
            if max_income > 0 and income <= max_income:
                cb_score += 15
            if min_gpa > 0:
                cb_score += min(15, max(0, (gpa - min_gpa) * 5))

            # Hybrid score: 40% CF + 60% content-based
            match_pct = min(99, max(10, cf_score * 0.4 + cb_score * 0.6))
            ranking_score = round(match_pct * 0.8 + np.random.uniform(0, 10), 2)
            selection_prob = round(min(0.95, max(0.05, match_pct / 110)), 4)

            results.append({
                'scholarshipId': sid,
                'name': sch.get('name', ''),
                'matchPercentage': round(match_pct),
                'rankingScore': ranking_score,
                'selectionProbability': selection_prob,
                'method': 'Hybrid (Collaborative Filtering + Content-Based)'
            })

        # Sort by match percentage descending
        results.sort(key=lambda x: x['matchPercentage'], reverse=True)
        return results
