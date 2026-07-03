# 🤖 AI Job-Aware Resume Analyzer

A full-stack web application that analyzes resumes against job descriptions using AI-powered matching, skill gap detection, and ATS optimization.

## 🏗️ Architecture

```
resume-analyzer/
├── backend/          # Spring Boot REST API (Java 17)
└── frontend/         # React.js SPA (Tailwind CSS)
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+
- Node.js 18+
- npm 9+

---

### 1. Database Setup

```sql
CREATE DATABASE resume_analyzer_db;
```

Or let Spring Boot auto-create it (configured in `application.properties`).

---

### 2. Backend Setup

```bash
cd resume-analyzer/backend

# Update DB credentials in src/main/resources/application.properties
# spring.datasource.username=your_username
# spring.datasource.password=your_password

# Build and run
mvn clean install -DskipTests
mvn spring-boot:run
```

Backend runs at: **http://localhost:8080**  
Swagger UI: **http://localhost:8080/swagger-ui.html**

---

### 3. Frontend Setup

```bash
cd resume-analyzer/frontend

npm install
npm start
```

Frontend runs at: **http://localhost:3000**

---

## 🔐 API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login & get JWT token |

### Resume Management
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/resumes/upload` | Upload PDF/DOCX resume |
| GET | `/api/resumes` | Get all user resumes |
| GET | `/api/resumes/{id}` | Get specific resume |
| DELETE | `/api/resumes/{id}` | Delete resume |

### Job Descriptions
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/job-descriptions` | Save JD (paste text) |
| POST | `/api/job-descriptions/upload` | Upload JD file |
| GET | `/api/job-descriptions` | Get all user JDs |
| DELETE | `/api/job-descriptions/{id}` | Delete JD |

### Analysis
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/analysis/analyze` | Run analysis |
| GET | `/api/analysis` | Get all analyses |
| GET | `/api/analysis/{id}` | Get specific analysis |
| GET | `/api/analysis/dashboard` | Get dashboard stats |

---

## 📊 Scoring System

| Category | Weight | Description |
|----------|--------|-------------|
| Keyword Match | 30% | Resume keywords vs JD keywords |
| Skills Section | 15% | Skills section quality & count |
| Experience/Projects | 20% | Work experience & project quality |
| Resume Structure | 15% | Section completeness |
| ATS Compatibility | 10% | ATS-friendly formatting |
| Grammar/Readability | 10% | Writing quality |

---

## 🎯 Features

- **JWT Authentication** — Secure register/login
- **Resume Upload** — PDF/DOCX parsing via Apache Tika
- **JD Input** — Paste text or upload file
- **Skill Matching** — 80+ tech skills with alias detection (Spring ≈ Spring Boot)
- **ATS Score** — Formatting and keyword analysis
- **Learning Roadmap** — Curated resources for missing skills
- **Dashboard** — Score trends with Chart.js
- **Dark Mode** — Full dark/light theme support
- **Responsive** — Mobile, tablet, desktop

---

## 🛠️ Tech Stack

**Backend:**
- Java 17, Spring Boot 3.2
- Spring Security + JWT
- Spring Data JPA + Hibernate
- MySQL 8
- Apache Tika (PDF/DOCX extraction)
- Springdoc OpenAPI (Swagger)

**Frontend:**
- React 18
- React Router v6
- Tailwind CSS 3
- Chart.js + react-chartjs-2
- React Dropzone
- React Hot Toast
- Axios

---

## 🔧 Configuration

Key settings in `backend/src/main/resources/application.properties`:

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/resume_analyzer_db
spring.datasource.username=root
spring.datasource.password=root

# JWT (change in production!)
app.jwt.secret=YourSuperSecretKey...
app.jwt.expiration=86400000  # 24 hours

# File upload directory
app.upload.dir=uploads
```

---

## 📁 Project Structure

```
backend/src/main/java/com/resumeanalyzer/
├── config/           # Security, Swagger, App config
├── controller/       # REST controllers
├── dto/              # Request/Response DTOs
├── exception/        # Custom exceptions + global handler
├── model/            # JPA entities
├── repository/       # Spring Data repositories
├── security/         # JWT provider, filter, UserDetailsService
└── service/          # Business logic
    ├── AuthService
    ├── ResumeService
    ├── JobDescriptionService
    ├── AnalysisService
    ├── ResumeAnalysisEngine    ← Core matching engine
    ├── SkillExtractionService  ← 80+ skills dictionary
    ├── FileExtractionService   ← Apache Tika
    └── UserService

frontend/src/
├── components/       # Reusable UI components
├── context/          # Auth & Theme context
├── pages/            # Route pages
├── services/         # API service layer
└── utils/            # Helpers
```

---

## 🔒 Security Notes

- Passwords hashed with BCrypt
- JWT tokens expire in 24 hours
- File uploads validated by type and size (10MB max)
- CORS configured for localhost:3000
- All endpoints (except auth) require valid JWT

---

## 📝 Sample Test Data

Register with:
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "preferredJobRole": "Backend Developer",
  "skills": ["Java", "Spring Boot", "MySQL", "React"]
}
```

Then upload a resume PDF and paste a job description to run your first analysis.
