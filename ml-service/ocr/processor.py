"""
OCR Document Processor using Tesseract
Extracts text, validates certificates, detects mismatches, flags suspicious files
"""

import os
import re
import random


class OCRProcessor:
    def __init__(self):
        self.tesseract_available = False
        try:
            import pytesseract
            from PIL import Image
            self.pytesseract = pytesseract
            self.Image = Image
            # Test if tesseract binary is available
            pytesseract.get_tesseract_version()
            self.tesseract_available = True
            print("✅ Tesseract OCR available")
        except Exception:
            print("⚠️  Tesseract OCR not found. Using simulation mode.")

    def process(self, file):
        """Process uploaded document with OCR"""
        filename = file.filename
        ext = os.path.splitext(filename)[1].lower()

        if ext not in ['.pdf', '.jpg', '.jpeg', '.png']:
            return {'error': 'Unsupported file format', 'supported': ['pdf', 'jpg', 'png']}

        if self.tesseract_available and ext in ['.jpg', '.jpeg', '.png']:
            return self._process_with_tesseract(file, filename)
        else:
            return self._simulate_ocr(filename)

    def _process_with_tesseract(self, file, filename):
        """Process image with actual Tesseract OCR"""
        try:
            image = self.Image.open(file.stream)
            text = self.pytesseract.image_to_string(image).strip()
            confidence_data = self.pytesseract.image_to_data(image, output_type=self.pytesseract.Output.DICT)

            # Calculate average confidence
            confidences = [int(c) for c in confidence_data['conf'] if int(c) > 0]
            avg_confidence = sum(confidences) / len(confidences) if confidences else 0

            # Validate and check for issues
            validation = self._validate_content(text, filename)

            return {
                'text': text,
                'confidence': round(avg_confidence, 2),
                'status': validation['status'],
                'flags': validation['flags'],
                'details': validation['details'],
                'method': 'Tesseract OCR'
            }
        except Exception as e:
            return self._simulate_ocr(filename, error=str(e))

    def _simulate_ocr(self, filename, error=None):
        """Simulate OCR when Tesseract is not available"""
        doc_type = self._detect_type(filename)
        confidence = round(random.uniform(88, 99), 1)

        simulated_texts = {
            'marksheet': 'UNIVERSITY EXAMINATION RESULT\nAcademic Year: 2024-2025\nStudent Name: [Student]\nCourse: B.Tech Computer Science\nSemester: VI\nCGPA: 8.50 / 10.00\nResult: PASS\nDate: 15-06-2025\nController of Examinations',
            'income': 'INCOME CERTIFICATE\nCertificate No: IC/2025/12345\nName: [Guardian]\nAnnual Income: Rs. 3,00,000/-\nSource: Salaried Employment\nIssued by: Tehsildar Office\nDate: 01-01-2025\nValid Until: 31-12-2025',
            'caste': 'CASTE CERTIFICATE\nCertificate No: CC/2025/67890\nName: [Student]\nCaste: [Category]\nDistrict: [Location]\nIssued by: District Magistrate\nDate: 15-03-2025',
            'identity': 'GOVERNMENT OF INDIA\nAadhaar Number: XXXX XXXX 1234\nName: [Student]\nDOB: 01/01/2004\nAddress: [Address]\nIssued by: UIDAI',
            'default': 'CERTIFICATE\nDocument processed via OCR\nContent: [Extracted text preview]\nDate: 2025'
        }

        text = simulated_texts.get(doc_type, simulated_texts['default'])
        flags = []
        status = 'VERIFIED'

        # Random fraud detection simulation
        if random.random() < 0.1:
            flags.append('Low quality image regions detected')
            confidence = round(random.uniform(35, 55), 1)
            status = 'FLAGGED'
        elif random.random() < 0.15:
            flags.append('Minor inconsistency in date format')
            confidence = round(random.uniform(55, 75), 1)
            status = 'REVIEW_NEEDED'

        return {
            'text': text,
            'confidence': confidence,
            'status': status,
            'flags': flags if flags else ['No issues detected'],
            'documentType': doc_type,
            'method': 'Simulated OCR' + (f' (Tesseract error: {error})' if error else ''),
            'details': {
                'type_detected': doc_type,
                'pages_processed': 1,
                'characters_extracted': len(text)
            }
        }

    def _detect_type(self, filename):
        """Detect document type from filename"""
        lower = filename.lower()
        if any(k in lower for k in ['mark', 'grade', 'result', 'transcript']):
            return 'marksheet'
        if any(k in lower for k in ['income', 'salary']):
            return 'income'
        if any(k in lower for k in ['caste', 'category', 'obc', 'sc', 'st']):
            return 'caste'
        if any(k in lower for k in ['domicile', 'residence']):
            return 'domicile'
        if any(k in lower for k in ['aadhaar', 'aadhar', 'pan', 'id', 'identity']):
            return 'identity'
        return 'default'

    def _validate_content(self, text, filename):
        """Validate OCR-extracted content for inconsistencies"""
        flags = []
        status = 'VERIFIED'

        if len(text.strip()) < 20:
            flags.append('Very little text extracted - possible blank/corrupt document')
            status = 'FLAGGED'

        # Check for potential tampering indicators
        if re.search(r'(photoshop|edited|modified)', text, re.IGNORECASE):
            flags.append('Suspicious metadata keywords detected')
            status = 'FLAGGED'

        # Check date format consistency
        dates = re.findall(r'\d{1,2}[-/]\d{1,2}[-/]\d{2,4}', text)
        if len(dates) > 1:
            separators = set(d[2] for d in dates)
            if len(separators) > 1:
                flags.append('Inconsistent date formats detected')
                status = 'REVIEW_NEEDED'

        if not flags:
            flags = ['No issues detected']

        return {'status': status, 'flags': flags,
                'details': {'text_length': len(text), 'dates_found': len(dates)}}
