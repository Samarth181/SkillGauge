# SkillGauge – AI Job Readiness Analyzer

SkillGauge is a beginner-friendly full-stack project that compares a resume PDF with a job
description using Google Gemini. It gives you a readiness score out of 100, shows the skills you
already match, the skills you are missing, what to learn next, and AI recommendations.

- **Frontend:** React + Vite (JavaScript)
- **Backend:** Spring Boot (Java 25), Spring Security + JWT
- **Database:** MySQL
- **AI:** Google Gemini API

## Features

### USER
- Register and log in
- Upload a resume PDF
- Paste a job description
- Analyze the resume with Gemini
- See a readiness score out of 100
- See matched skills, missing skills, skills to learn and AI recommendations
- View previous analyses and open any saved result

### ADMIN
- Log in with the seeded admin account
- View all registered users
- View total users and total analyses
- Delete users (their analyses are deleted too)

## Project structure

```text
SkillGauge/
├── backend/    # Spring Boot API (port 8080)
└── frontend/   # React + Vite app (port 5173)
```

Backend packages follow a deliberately simple layout:

```text
com.skillgauge
├── config/       # Security rules and the admin account seeder
├── controller/   # REST endpoints
├── dto/          # Request and response records
├── exception/    # Small error helpers
├── model/        # User and Analysis entities
├── repository/   # Spring Data JPA repositories
├── security/     # JWT creation and JWT filter
└── service/      # Auth, analysis, Gemini and admin logic
```

## Prerequisites (Windows)

Install these before running the project:

1. **Java JDK 25** (configured in `backend/pom.xml` as `<java.version>25</java.version>`)
2. **Maven** (or use Maven support in your IDE)
3. **Node.js** (LTS recommended) and **npm**
4. **MySQL Server** 8 (running locally)
5. A **Google Gemini API key**

Check your tools:

```powershell
java -version
mvn -version
node -v
npm -v
```

## 1. Start MySQL

Make sure your local MySQL server is running.

The backend uses these defaults:

- Host: `localhost`
- Port: `3306`
- Database: `skillgauge` (created automatically if it does not exist)
- Username: `root`
- Password: `root`

The database and tables are created automatically on backend startup:

- `backend/src/main/resources/schema.sql` creates the tables.
- `AdminSeeder` creates the admin account with a BCrypt password.

If your MySQL password is different, set `DB_PASSWORD` before starting the backend (see below).

## 2. Get a Gemini API key

1. Open [Google AI Studio](https://aistudio.google.com/app/apikey).
2. Create an API key.
3. Keep it on the **backend only**. Never put it in React or commit it to a file.

The default model is `gemini-3.5-flash-lite`. You can change it with `GEMINI_MODEL`.

## 3. Run the backend

Open a terminal (PowerShell) in the project folder:

```powershell
cd backend
$env:GEMINI_API_KEY="your-gemini-api-key"
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

On the first run you will see `Admin account created: admin` in the logs.

### Backend environment variables

All values have sensible defaults for local development. Override them in PowerShell before
starting the backend:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/skillgauge?createDatabaseIfNotExist=true"
$env:DB_USER="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="change-this-to-a-long-random-string-of-32-plus-chars"
$env:JWT_EXPIRY_MINUTES="120"
$env:ADMIN_USERNAME="admin"
$env:ADMIN_PASSWORD="admin12345"
$env:GEMINI_API_KEY="your-gemini-api-key"
$env:GEMINI_MODEL="gemini-3.5-flash-lite"
$env:FRONTEND_ORIGIN="http://localhost:5173"
mvn spring-boot:run
```

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/skillgauge?createDatabaseIfNotExist=true` | MySQL connection URL |
| `DB_USER` | `root` | MySQL username |
| `DB_PASSWORD` | `root` | MySQL password |
| `JWT_SECRET` | development-only string | Signs JWT tokens (use 32+ random characters) |
| `JWT_EXPIRY_MINUTES` | `120` | How long a login token lasts |
| `ADMIN_USERNAME` | `admin` | Seeded admin username |
| `ADMIN_PASSWORD` | `admin12345` | Seeded admin password |
| `GEMINI_API_KEY` | empty | Gemini API key (required for analysis) |
| `GEMINI_MODEL` | `gemini-3.5-flash-lite` | Gemini model name |
| `GEMINI_BASE_URL` | Google's Gemini API URL | Advanced: only change for a proxy or test |
| `FRONTEND_ORIGIN` | `http://localhost:5173` | Allowed CORS origin |

> The admin is created only if the username does not exist. If you change `ADMIN_PASSWORD` after
> the first run, delete the existing admin row (or the database) and start again.

## 4. Run the frontend

Open a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

The app starts at `http://localhost:5173`.

The frontend API base URL is set to `http://localhost:8080` in `frontend/src/api.js`. If you change
the backend port, update that value too.

## 5. Use the app

### As a USER
1. Open `http://localhost:5173`.
2. Register a new account. Public registration always creates a `USER` account.
3. On the dashboard, choose a text-based PDF resume (maximum 5 MB).
4. Paste the job description.
5. Click **Analyze resume** and wait for Gemini.
6. Review the score, matched skills, missing skills, learning plan and recommendations.
7. Open **History** to revisit earlier analyses.

### As an ADMIN
1. Sign in with the seeded account:
   - Username: `admin`
   - Password: `admin12345`
2. The admin dashboard shows total users, total analyses and the full user list.
3. Delete any `USER` account. Their saved analyses are deleted automatically.
4. Admin accounts are protected and cannot be deleted from the UI.

## How the application works

1. React sends the PDF and job description to `POST /api/analyses` as multipart form data.
2. Spring Boot validates the upload (PDF extension, `%PDF` header, 5 MB limit).
3. Apache PDFBox extracts the resume text.
4. `GeminiService` sends the resume text and job description to Gemini and asks for structured JSON.
5. Gemini returns a score, matched skills, missing skills, skills to learn and recommendations.
6. Spring Boot saves the analysis in MySQL under the logged-in user.
7. React opens the results page, and the history page lists saved analyses.

## API endpoints

| Method | Path | Role | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Public | Create a USER account |
| POST | `/api/auth/login` | Public | Get a JWT token |
| POST | `/api/analyses` | USER | Upload a PDF and analyze it |
| GET | `/api/analyses` | USER | List your analyses |
| GET | `/api/analyses/{id}` | USER | Get one of your analyses |
| GET | `/api/admin/stats` | ADMIN | Total users and analyses |
| GET | `/api/admin/users` | ADMIN | List all users |
| DELETE | `/api/admin/users/{id}` | ADMIN | Delete a USER account |

## Security notes

- Passwords are hashed with **BCrypt**.
- Authentication uses **JWT** in the `Authorization: Bearer <token>` header.
- Public registration always creates a `USER`; the request cannot choose a role.
- `USER` endpoints and `ADMIN` endpoints are separated with role checks in `SecurityConfig`.
- A user can only read analyses that belong to them (`findByIdAndOwnerId`).
- The Gemini API key comes from a backend environment variable only.
- Uploads must be PDFs, start with `%PDF-`, be at most 5 MB and contain readable text.
- Gemini failures return a friendly JSON error instead of exposing internal details.

## Troubleshooting

- **"Gemini API key is not configured"**: set `GEMINI_API_KEY` in the same terminal that runs
  `mvn spring-boot:run`, then restart the backend.
- **Gemini error / 502**: check the key, your internet connection and your Gemini quota. The error
  message from Gemini is shown in the app.
- **MySQL connection error**: confirm MySQL is running and that `DB_USER` / `DB_PASSWORD` match
  your local MySQL setup.
- **Java version error**: the project needs Java 25. Check `java -version` and `mvn -version`.
- **Port already in use**: stop the process using port `8080` or `5173`, or change the port.
- **PDF is rejected**: upload a text-based PDF. Scanned image-only PDFs and password-protected PDFs
  cannot be read. The maximum size is 5 MB.
- **CORS error**: make sure the backend runs on `http://localhost:8080` and the frontend on
  `http://localhost:5173`, or set `FRONTEND_ORIGIN` to your frontend URL.
- **Login/session issues**: clear the browser's local storage for the site and sign in again.
- **Admin password did not change**: the seeder only creates the admin once. Remove the existing
  admin row or drop the database and restart the backend.

## Build (optional)

### Backend jar

```powershell
cd backend
mvn clean package
java -jar target/skillgauge-1.0.0.jar
```

### Frontend production build

```powershell
cd frontend
npm run build
npm run preview
```

> `npm run preview` serves the built app on `http://localhost:4173` by default. If you use it,
> start the backend with `FRONTEND_ORIGIN=http://localhost:4173` so CORS allows the request.

## Testing

The project was tested locally with Java 25, Spring Boot 3.5.7, MySQL 8 and the React production
build. The tested flows include registration/login, JWT role protection, PDF validation and text
extraction, Gemini success and failure handling, analysis persistence and ownership, admin stats,
user deletion with analysis cascade, and rendering of every frontend page. Gemini responses were
tested with a local mock; add your real `GEMINI_API_KEY` to get real AI results.
