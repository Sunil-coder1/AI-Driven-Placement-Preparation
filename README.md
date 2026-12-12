# AI-Driven Placement Preparation with Personalized Career Guidance

An AI-powered placement preparation platform designed to help students prepare for job opportunities through resume analysis, job matching, aptitude assessment, skill gap analysis, and personalized career guidance.

## Project Overview

The platform combines web technologies and AI-based services to provide students with a structured placement preparation experience. It analyzes resumes, identifies relevant job opportunities, evaluates aptitude performance, and provides guidance based on individual skills and career goals.

## Key Features

- **Resume Analysis:** Analyze uploaded resumes and evaluate their quality and relevance.
- **Job Matching:** Match student profiles and resumes with relevant job opportunities.
- **Aptitude Assessment:** Practice aptitude questions and track assessment performance.
- **Skill Gap Analysis:** Identify skills that need improvement for targeted career roles.
- **Personalized Career Guidance:** Generate career recommendations and learning roadmaps.
- **Performance Tracking:** Monitor placement preparation progress and assessment results.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, Vite, JavaScript, HTML, CSS |
| Backend | Java, Spring Boot |
| AI Service | Python, FastAPI |
| Database | MySQL |
| AI / NLP | Sentence-BERT, all-MiniLM-L6-v2 |
| Language Model | Ollama, Qwen 2.5 (1.5B) |
| Development Tools | Git, GitHub, VS Code |

## System Architecture

The application uses a three-part architecture:

1. **Frontend:** React-based user interface for student interactions.
2. **Backend:** Spring Boot REST APIs for application logic, authentication, database operations, and module management.
3. **AI Service:** Python FastAPI service for AI-related processing and semantic analysis.

MySQL is used for persistent application data storage.

## Project Structure

```text
AI-Placement-Preparation/
│
├── backend/
│   ├── ai-service/
│   │   ├── main.py
│   │   └── requirements.txt
│   │
│   └── placement-preparation/
│       ├── src/
│       ├── pom.xml
│       └── mvnw
│
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── vite.config.js
│
└── README.md
```

## Getting Started

### Prerequisites

Install the following before running the project:

- Node.js and npm
- Java JDK 21
- Python
- MySQL 8
- Ollama

### 1. Clone the Repository

```bash
git clone https://github.com/Sunil-coder1/AI-Driven-Placement-Preparation.git
cd AI-Driven-Placement-Preparation
```

### 2. Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

### 3. Start the Spring Boot Backend

Open another terminal:

```bash
cd backend/placement-preparation
./mvnw spring-boot:run
```

On Windows PowerShell, use:

```powershell
.\mvnw.cmd spring-boot:run
```

### 4. Start the AI Service

Open another terminal:

```bash
cd backend/ai-service
python -m venv venv
```

Activate the virtual environment on Windows:

```powershell
.\venv\Scripts\Activate.ps1
```

Install dependencies:

```bash
pip install -r requirements.txt
```

Start the FastAPI service:

```bash
uvicorn main:app --reload --port 8000
```

### Configuration

Before running the application, configure your local database credentials, authentication settings, Google OAuth credentials (if using Google login), job API credentials (if using job imports), and AI service connection settings.

Keep all credentials and private configuration files out of GitHub. The local Spring Boot `application.properties` file is excluded from this repository.

## Project Status

Academic final-year project under development.

## Author

**Sunil Singh**

B.E. Computer Science and Engineering  
Government College of Engineering, Bargur

- GitHub: [Sunil-coder1](https://github.com/Sunil-coder1)


## Application Screenshots

### Login Page
![Login Page](docs/screenshots/01-login.png)

### Dashboard
![Dashboard](docs/screenshots/02-dashboard.png)

### Resume Analysis
![Resume Analysis](docs/screenshots/03-resume-analysis.png)

### Job Matching
![Job Matching](docs/screenshots/04-job-matching.png)

### Aptitude Assessment
![Aptitude Assessment](docs/screenshots/05-aptitude.png)

### Career Guidance
![Career Guidance](docs/screenshots/06-career-guidance.png)
---

*Developed as a final-year academic project focused on AI-assisted placement preparation and personalized career guidance.*