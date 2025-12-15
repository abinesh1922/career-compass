# CareerCompass - AI-Powered Job Portal

## Overview
CareerCompass is an intelligent job portal with AI-powered resume analysis and job recommendations.

## Features
- ✅ User authentication (JWT)
- ✅ 3-step profile setup wizard
- ✅ Resume upload with AI skill extraction (Groq AI)
- ✅ AI-powered job recommendations with match scores
- ✅ 20+ diverse job postings
- ✅ Skill gap analysis

## Tech Stack
**Backend:** Spring Boot 3.x, PostgreSQL, Groq AI  
**Frontend:** React 18, Vite, TailwindCSS

## Setup Instructions

### Prerequisites
- Java 17+
- Node.js 16+
- PostgreSQL 12+

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd careercompass/backend
   ```

2. **Create `application.properties`**
   
   Create `backend/src/main/resources/application.properties`:
   ```properties
   spring.application.name=backend
   server.port=8080
   server.servlet.context-path=/api
   
   # Database
   spring.datasource.url=jdbc:postgresql://localhost:5432/careercompass_db
   spring.datasource.username=YOUR_DB_USERNAME
   spring.datasource.password=YOUR_DB_PASSWORD
   spring.datasource.driver-class-name=org.postgresql.Driver
   
   # JPA
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=false
   spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
   spring.jpa.properties.hibernate.jdbc.lob.non_contextual_creation=true
   
   # JWT  
   jwt.secret=YOUR_JWT_SECRET_KEY_MIN_256_BITS
   jwt.expiration=86400000
   
   # File Upload
   spring.servlet.multipart.max-file-size=10MB
   spring.servlet.multipart.max-request-size=10MB
   file.upload-dir=uploads/resumes
   
   # Logging
   logging.level.com.careercompass=DEBUG
   logging.level.org.springframework.security=DEBUG
   
   # CORS
   app.cors.allowed-origins=http://localhost:3000,http://localhost:5173
   
   # Groq AI
   groq.api.key=YOUR_GROQ_API_KEY
   groq.api.url=https://api.groq.com/openai/v1/chat/completions
   groq.model=llama-3.3-70b-versatile
   ```

3. **Create PostgreSQL database**
   ```sql
   CREATE DATABASE careercompass_db;
   ```

4. **Seed job data (optional)**
   ```bash
   psql -U your_username -d careercompass_db -f src/main/resources/seed_jobs.sql
   ```

5. **Run backend**
   ```bash
   mvn spring-boot:run
   ```

### Frontend Setup

1. **Navigate to frontend**
   ```bash
   cd careercompass-frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Run development server**
   ```bash
   npm run dev
   ```

4. **Access the application**
   - Frontend: http://localhost:5173
   - Backend API: http://localhost:8080/api

## Getting Groq API Key

1. Visit https://console.groq.com/
2. Sign up/login
3. Create API key
4. Add to `application.properties`

## Important Notes

⚠️ **`application.properties` is gitignored** - it contains sensitive data and won't be pushed to Git.  
✅ Create your own copy with your credentials after cloning.
