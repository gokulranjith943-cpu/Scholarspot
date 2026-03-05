"""
ScholarSpot - AI/ML Service
Flask REST API with Decision Tree, Random Forest, and Collaborative Filtering models
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import numpy as np
import os

app = Flask(__name__)
CORS(app)

# Import ML modules
from models.eligibility import EligibilityModel
from models.prediction import PredictionModel
from models.recommendation import RecommendationModel
from ocr.processor import OCRProcessor

# Initialize models
eligibility_model = EligibilityModel()
prediction_model = PredictionModel()
recommendation_model = RecommendationModel()
ocr_processor = OCRProcessor()


@app.route('/api/ml/eligibility', methods=['POST'])
def check_eligibility():
    """Decision Tree based eligibility check"""
    data = request.json
    result = eligibility_model.check(data)
    return jsonify(result)


@app.route('/api/ml/predict', methods=['POST'])
def predict():
    """Random Forest based prediction - match %, ranking, selection probability"""
    data = request.json
    result = prediction_model.predict(data)
    return jsonify(result)


@app.route('/api/ml/recommend', methods=['POST'])
def recommend():
    """Collaborative Filtering based recommendations"""
    data = request.json
    student = data.get('student', {})
    scholarships = data.get('scholarships', [])
    results = recommendation_model.recommend(student, scholarships)
    return jsonify(results)


@app.route('/api/ml/ocr', methods=['POST'])
def ocr():
    """Tesseract OCR document processing"""
    if 'file' not in request.files:
        return jsonify({'error': 'No file uploaded'}), 400
    file = request.files['file']
    result = ocr_processor.process(file)
    return jsonify(result)


@app.route('/api/ml/health', methods=['GET'])
def health():
    return jsonify({
        'status': 'healthy',
        'models': {
            'eligibility': 'Decision Tree (loaded)',
            'prediction': 'Random Forest (loaded)',
            'recommendation': 'Collaborative Filtering (loaded)',
            'ocr': 'Tesseract OCR (available)'
        }
    })


if __name__ == '__main__':
    print("🚀 ScholarSpot ML Service starting on port 5000...")
    app.run(host='0.0.0.0', port=5000, debug=True)
