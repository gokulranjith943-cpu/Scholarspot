# 🎓 ScholarSpot — AI-Driven Scholarship Identification System

> **Final Year Engineering Project**
> An intelligent platform that helps students automatically find, verify, and apply for scholarships using Artificial Intelligence and Machine Learning.

---

## 📋 Table of Contents

- [Features](#-features)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Setup Guide](#-setup-guide)
- [API Documentation](#-api-documentation)
- [AI/ML Models](#-aiml-models)
- [Database Schema](#-database-schema)
- [Demo Credentials](#-demo-credentials)
- [Screenshots](#-screenshots)

---

## ✨ Features

| Feature | Description | Technology |
|---------|-------------|------------|
| 🤖 AI Eligibility Check | Decision Tree classifier checks student eligibility | scikit-learn |
| 📊 Match Prediction | Random Forest predicts match %, ranking, probability | scikit-learn |
| 🎯 Smart Recommendations | Collaborative Filtering provides personalized results | cosine similarity |
| 📄 OCR Document Verification | Extracts text, validates content, detects fraud | Tesseract OCR |
| 💬 AI Chatbot | Student assistant for queries and guidance | NLP / Rule-based |
| 🔔 Smart Notifications | Deadlines, approvals, alerts via dashboard & email | Spring Boot Mail |
| 📈 Admin Analytics Dashboard | Charts, stats, trends, fraud detection analysis | Chart.js |
| 🔐 JWT Authentication | Secure login with role-based access control | Spring Security |

---

## 🏗 Architecture

```
┌──────────────────┐     ┌────────────────────────┐     ┌─────────────────┐
│    Frontend       │────▶│   Spring Boot Backend  │────▶│  MySQL Database  │
│ HTML/CSS/JS       │     │   REST APIs (Port 8080)│     │  (Port 3306)     │
│ (Port 80/5500)    │     └────────┬───────────────┘     └─────────────────┘
└──────────────────┘              │
                                  │ REST
                                  ▼
                     ┌────────────────────────┐
                     │  Python ML Service      │
                     │  Flask (Port 5000)       │
                     │  • Decision Tree         │
                     │  • Random Forest         │
                     │  • Collaborative Filter  │
                     │  • Tesseract OCR         │
                     └────────────────────────┘
```

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|-----------|
| **Frontend** | HTML5, CSS3, JavaScript (Vanilla) |
| **Backend** | Java 17, Spring Boot 3.2.3, Spring Security |
| **Database** | MySQL 8.0 (H2 for development) |
| **ML/AI** | Python 3.11, Flask, scikit-learn, NumPy, Pandas |
| **OCR** | Tesseract OCR, Pillow, pytesseract |
| **Authentication** | JWT (jjwt 0.12.5), BCrypt |
| **Charts** | Chart.js 4.4 |
| **Deployment** | Docker, Docker Compose, Nginx |

---

## 📁 Project Structure

```
scholarspot/
├── frontend/                    # Frontend (HTML/CSS/JS)
│   ├── css/style.css           # Global design system
│   ├── js/api.js               # API client with JWT
│   ├── js/auth.js              # Authentication service
│   ├── js/chatbot.js           # AI chatbot widget
│   ├── index.html              # Home page
│   ├── login.html              # Student login
│   ├── register.html           # Student registration
│   ├── dashboard.html          # Student dashboard
│   ├── profile.html            # Profile management
│   ├── scholarships.html       # AI recommendations
│   ├── documents.html          # Document upload + OCR
│   ├── notifications.html      # Notification center
│   ├── admin-login.html        # Admin login
│   ├── admin-dashboard.html    # Admin management
│   └── analytics.html          # Analytics dashboard
│
├── backend/                     # Spring Boot Backend
│   ├── pom.xml                 # Maven dependencies
│   ├── Dockerfile              # Docker build
│   └── src/main/java/com/scholarspot/
│       ├── ScholarSpotApplication.java
│       ├── model/               # JPA Entities (8 entities)
│       ├── repository/          # Spring Data Repositories
│       ├── service/             # Business Logic
│       ├── controller/          # REST Controllers (9 endpoints)
│       ├── security/            # JWT Auth
│       ├── config/              # Security & DataLoader
│       └── dto/                 # Data Transfer Objects
│
├── ml-service/                  # Python ML Service
│   ├── app.py                  # Flask server
│   ├── train.py                # Model training script
│   ├── requirements.txt        # Python dependencies
│   ├── Dockerfile              # Docker build
│   ├── models/
│   │   ├── eligibility.py      # Decision Tree
│   │   ├── prediction.py       # Random Forest
│   │   └── recommendation.py   # Collaborative Filtering
│   ├── ocr/
│   │   └── processor.py        # Tesseract OCR
│   └── data/
│       └── sample_dataset.csv  # 50 training records
│
├── database/                    # Database Scripts
│   ├── schema.sql              # MySQL schema (8 tables)
│   └── seed.sql                # Sample data
│
├── docker-compose.yml           # Multi-container deployment
└── README.md                    # This file
```

---

## 🚀 Setup Guide

### Prerequisites

| Software | Version | Purpose |
|----------|---------|---------|
| Java | 17+ | Backend |
| Maven | 3.6+ | Build tool |
| Python | 3.9+ | ML Service |
| Node.js | (Optional) | Live Server |
| MySQL | 8.0 (Optional) | Production DB |
| Docker | (Optional) | Containerized deployment |

### Option 1: Local Development (Recommended)

#### Step 1: Start ML Service
```bash
cd ml-service
pip install -r requirements.txt
python app.py
# Starts on http://localhost:5000
```

#### Step 2: Start Backend
```bash
cd backend
mvn spring-boot:run
# Starts on http://localhost:8080
# Uses embedded H2 database (no MySQL needed)
# Seeds sample data automatically
```

#### Step 3: Open Frontend
```bash
# Option A: VS Code Live Server (right-click index.html → Open with Live Server)
# Option B: Direct in browser
open frontend/index.html
```

### Option 2: Docker (Production)
```bash
docker-compose up -d
# Frontend: http://localhost
# Backend: http://localhost:8080
# ML Service: http://localhost:5000
# MySQL: localhost:3306
```

### Option 3: MySQL Database (Manual)
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p scholarspot < database/seed.sql
# Then update backend/src/main/resources/application.properties to use MySQL
```

---

## 📡 API Documentation

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new student |
| POST | `/api/auth/login` | Login (returns JWT) |

### Student
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/students/profile` | Get student profile |
| PUT | `/api/students/profile` | Update profile |

### Scholarships
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/scholarships` | List active scholarships |
| GET | `/api/scholarships/{id}` | Get scholarship details |
| POST | `/api/scholarships` | Create (Admin only) |
| PUT | `/api/scholarships/{id}` | Update (Admin only) |

### Applications
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/applications` | Apply for scholarship |
| GET | `/api/applications` | List my applications |
| PUT | `/api/applications/{id}/status` | Update status (Admin) |

### AI/ML
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/eligibility/check` | AI eligibility check |
| GET | `/api/recommendations` | Get AI recommendations |
| POST | `/api/chatbot/ask` | Chatbot query |

### Documents
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/documents/upload` | Upload + OCR |
| GET | `/api/documents` | List my documents |
| GET | `/api/documents/flagged` | Flagged docs (Admin) |

### Notifications
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/notifications` | List notifications |
| GET | `/api/notifications/unread` | Unread count |
| PUT | `/api/notifications/{id}/read` | Mark as read |
| PUT | `/api/notifications/read-all` | Mark all read |

### Analytics (Admin)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/analytics/overview` | Dashboard stats |
| GET | `/api/analytics/category-stats` | Category distribution |
| GET | `/api/analytics/applications` | All applications |

---

## 🧠 AI/ML Models

### 1. Decision Tree — Eligibility Classifier
- **Algorithm:** DecisionTreeClassifier (max_depth=8)
- **Features:** GPA, income, category, course, min_gpa, max_income
- **Output:** Eligible (True/False) + confidence score
- **Training:** 500 synthetic samples

### 2. Random Forest — Prediction Engine
- **Algorithm:** RandomForestClassifier + RandomForestRegressor (100 estimators)
- **Features:** GPA, income, category, course, scholarship criteria
- **Output:** Match %, ranking score, selection probability
- **Training:** 1000 synthetic samples

### 3. Collaborative Filtering — Recommendation System
- **Algorithm:** Cosine similarity + hybrid content-based filtering
- **Method:** Finds similar student profiles and recommends scholarships
- **Output:** Personalized ranked list with match percentages
- **Score:** 40% collaborative + 60% content-based (hybrid)

### 4. Tesseract OCR — Document Verification
- **Engine:** Tesseract OCR (with simulation fallback)
- **Features:** Text extraction, content validation, fraud detection
- **Supported:** PDF, JPG, PNG (max 10MB)
- **Fraud Detection:** Detects tampered documents, data mismatches, suspicious edits

### Training
```bash
cd ml-service
python train.py
```

---

## 🗃 Database Schema

8 tables with proper foreign keys and indexes:
- `users` — Authentication (Student/Admin roles)
- `students` — Academic and personal profiles
- `scholarships` — Scholarship details and criteria
- `eligibility_rules` — Flexible rule definitions
- `applications` — Student-scholarship applications with AI scores
- `documents` — Uploaded files with OCR results
- `notifications` — System alerts and reminders
- `audit_logs` — Activity tracking

---

## 🔐 Demo Credentials

| Role | Email | Password |
|------|-------|----------|
| Student | `john@university.edu` | `student123` |
| Admin | `admin@scholarspot.ai` | `admin123` |

---

## 🎯 Project Uniqueness

1. **AI Ranking Engine** — Random Forest + Collaborative Filtering for personalized matching
2. **OCR Verification** — Tesseract-based automated document validation with fraud detection
3. **Chatbot Assistant** — AI-powered student guidance with context-aware responses
4. **Real-time Analytics** — 6 interactive Chart.js visualizations for admin insights
5. **Fraud Detection** — Automated flagging of suspicious documents and data mismatches

---

## 📄 License

This project was developed as a Final Year Engineering Project.

---

Built with ❤️ by ScholarSpot Team
