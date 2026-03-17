# School ERP — AI-Powered Backend

A production-ready Spring Boot backend for a complete School ERP system with JWT auth, Razorpay payments, Gemini AI analytics, PDF reports, and Docker support.

---

## Tech Stack

| Layer       | Technology                          |
|-------------|-------------------------------------|
| Framework   | Spring Boot 3.2, Java 21            |
| Security    | Spring Security 6 + JWT + OAuth2    |
| Database    | MySQL 8                             |
| ORM         | Spring Data JPA / Hibernate         |
| Payments    | Razorpay (HMAC-SHA256 verified)     |
| AI          | Google Gemini 1.5 Flash / OpenAI    |
| PDF Reports | iText 5                             |
| API Docs    | Springdoc OpenAPI 3 (Swagger UI)    |
| Async       | Spring @Async + ThreadPoolExecutor  |
| Containers  | Docker + Docker Compose             |

---

## Project Structure

```
src/main/java/com/schoolerp/
├── config/          # SecurityConfig, AsyncConfig, WebClientConfig, OpenApiConfig
├── controller/      # REST controllers for all modules
├── dto/
│   ├── request/     # All incoming request DTOs
│   └── response/    # ApiResponse<T> wrapper
├── entity/          # JPA entities (all 25+ tables)
├── exception/       # GlobalExceptionHandler + custom exceptions
├── repository/      # Spring Data JPA repositories
├── scheduler/       # AttendanceScheduler (auto-absent, fee reminders, late fees)
├── security/        # JWT filter, provider, principal, access checkers
├── service/         # All business logic services
└── util/            # AdmissionNumberGenerator
```

---

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.8+
- MySQL 8.0+

### 1. Clone and configure

```bash
cp .env.example .env
# Edit .env with your actual values
```

### 2. Create the database

```sql
CREATE DATABASE school_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Then run `schema.sql` against your database:

```bash
mysql -u root -p school_erp < src/main/resources/schema.sql
```

### 3. Build and run

```bash
mvn clean package -DskipTests
java -jar target/school-erp-1.0.0.jar
```

Or with environment variables directly:

```bash
DB_PASSWORD=yourpass JWT_SECRET=yoursecret mvn spring-boot:run
```

### 4. Access Swagger UI

```
http://localhost:8080/swagger-ui.html
```

---

## Docker Compose

```bash
cp .env.example .env
# fill in your .env values
docker compose up -d
```

This starts:
- **MySQL 8** on port 3306 (with schema auto-loaded)
- **Spring Boot API** on port 8080

---

## API Overview

| Module         | Base Path              | Roles                      |
|----------------|------------------------|----------------------------|
| Auth           | `/api/auth/**`         | Public                     |
| Students       | `/api/students`        | ADMIN, TEACHER, TRUST      |
| Admissions     | `/api/admissions`      | ADMIN, TRUST               |
| Teachers       | `/api/teachers`        | ADMIN, TRUST               |
| Attendance     | `/api/attendance`      | TEACHER, ADMIN             |
| Fees           | `/api/fees`            | ADMIN, TRUST               |
| Fee Structures | `/api/fee-structures`  | ADMIN                      |
| Payments       | `/api/payment`         | STUDENT, PARENT            |
| Accounts       | `/api/accounts`        | ADMIN, TRUST               |
| Salary         | `/api/salary`          | ADMIN                      |
| Transport      | `/api/transport`       | ADMIN, TRUST               |
| Notifications  | `/api/notifications`   | All roles                  |
| Dashboards     | `/api/dashboard`       | Role-specific              |
| AI Analytics   | `/api/ai`              | ADMIN, TRUST, TEACHER      |
| Reports (PDF)  | `/api/reports`         | ADMIN, TEACHER, TRUST      |

---

## Default Login

After running `schema.sql`:

```
Email:    admin@school.com
Password: Admin@123
Role:     ADMIN
```

---

## Key Features

### JWT Authentication
- Access token: 15 minutes (configurable)
- Refresh token: 7 days, stored in DB, rotated on use
- Google OAuth: auto-creates account on first login

### Razorpay Integration
- `POST /api/payment/create-order` — creates Razorpay order
- `POST /api/payment/verify` — verifies HMAC-SHA256 signature
- `POST /api/payment/webhook` — public endpoint for async confirmation

### AI Analytics (Gemini / OpenAI)
- Admin chat: `POST /api/ai/admin-chat` — asks questions in natural language
- Student analytics: `POST /api/ai/student-analytics/{id}` — risk assessment
- Fee analytics: `POST /api/ai/fee-analytics` — collection predictions

Switch AI provider in `.env`:
```
AI_PROVIDER=gemini   # or openai
```

### Scheduled Jobs
| Job | Schedule | Action |
|-----|----------|--------|
| Auto-absent | 11:59 PM daily | Marks unmarked students absent |
| Fee reminders | 8:00 AM daily | Emails parents for dues in 3 days |
| Late fees | 1st of month | Applies 2% late fee to overdue records |

### PDF Reports
All reports return `application/pdf` for download:
- Student academic report
- Class attendance sheet
- Fee collection summary
- Salary register

---

## Environment Variables Reference

| Variable | Description |
|----------|-------------|
| `DB_HOST` | MySQL host |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | 64-char hex string for JWT signing |
| `GOOGLE_CLIENT_ID` | Google OAuth client ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth client secret |
| `RAZORPAY_KEY` | Razorpay API key |
| `RAZORPAY_SECRET` | Razorpay secret (used for HMAC) |
| `MAIL_USERNAME` | Gmail address for SMTP |
| `MAIL_PASSWORD` | Gmail App Password (16 chars) |
| `GEMINI_API_KEY` | Google Gemini API key |
| `SCHOOL_NAME` | School name shown in emails/PDFs |

---

## Roles

| Role | Access |
|------|--------|
| TRUST | Read-only financials, all dashboards |
| ADMIN | Full access to all modules |
| TEACHER | Attendance marking, student view |
| STAFF | Own profile, attendance |
| STUDENT | Own profile, fees, attendance view |
| PARENT | Child's profile, fee payment |
