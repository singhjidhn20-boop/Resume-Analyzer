# <div align="center">🧠 SYNAPSE <br> <sub>Resume Intelligence for Campus Hiring</sub></div>

<div align="center">

[![Live Demo](https://img.shields.io/badge/🚀_LIVE_DEMO-Explore_Synapse-7C3AED?style=for-the-badge)](https://resume-analyzer-frontend-navy-five.vercel.app/)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](#tech-stack)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?style=for-the-badge&logo=postgresql&logoColor=white)](#tech-stack)

**Upload a resume. Discover the skills. Match the right opportunity.**

</div>

---

<div align="center">

> ### **Synapse turns an ordinary resume into a clear, job-ready scorecard.**

</div>

## 🎯 What It Does

Synapse gives **students, employers, and college placement teams** one shared view of candidate readiness.

| 🧑‍🎓 **STUDENT** | 🏢 **EMPLOYER** | 🎓 **COLLEGE ADMIN** |
|:---:|:---:|:---:|
| Upload a resume | Create or review job roles | Track placement readiness |
| Match against a role | Rank eligible candidates | View live placement metrics |
| Find missing skills | Review skill gaps | Compare student outcomes |

---

## ✨ Key Features

<table>
  <tr>
    <td width="33%" align="center"><h3>📄 Resume Parsing</h3><b>TXT · PDF · DOCX</b><br><br>Extract resume text directly in the browser.</td>
    <td width="33%" align="center"><h3>🎯 Smart Matching</h3><b>Skills · Degree · CGPA · Experience</b><br><br>Compare every candidate against role requirements.</td>
    <td width="33%" align="center"><h3>📊 Live Insights</h3><b>PostgreSQL Dashboards</b><br><br>Store analyses and surface placement analytics.</td>
  </tr>
  <tr>
    <td width="33%" align="center"><h3>🔐 Role-Based Access</h3><b>Student · Employer · Admin</b><br><br>Dedicated workspaces for every perspective.</td>
    <td width="33%" align="center"><h3>⚡ Instant Results</h3><b>Match Score + Eligibility</b><br><br>See detected skills and missing requirements.</td>
    <td width="33%" align="center"><h3>☁️ Cloud Ready</h3><b>Vercel + Railway</b><br><br>Run the static frontend and Java backend separately.</td>
  </tr>
</table>

---

## 🧭 How It Works

```mermaid
flowchart LR
    A[("📄<br/>Resume")] --> B["🔍<br/>Extract Text"]
    B --> C["🧩<br/>Detect Skills"]
    C --> D{"📋 Match<br/>Requirements"}
    D --> E["📈<br/>Match Score"]
    D --> F["✅<br/>Eligibility"]
    E --> G[("🗄️<br/>PostgreSQL")]
    F --> G
    G --> H["📊<br/>Role Dashboards"]

    style A fill:#312e81,stroke:#a78bfa,color:#fff
    style B fill:#1e3a8a,stroke:#60a5fa,color:#fff
    style C fill:#0f766e,stroke:#2dd4bf,color:#fff
    style D fill:#7c2d12,stroke:#fb923c,color:#fff
    style E fill:#6d28d9,stroke:#c4b5fd,color:#fff
    style F fill:#166534,stroke:#4ade80,color:#fff
    style G fill:#1e293b,stroke:#94a3b8,color:#fff
    style H fill:#831843,stroke:#f472b6,color:#fff
```

---

## 🏗️ Architecture

```text
                         ┌─────────────────────────┐
                         │     USER'S BROWSER      │
                         │  HTML · CSS · JavaScript│
                         └────────────┬────────────┘
                                      │
                                      ▼
                    ┌─────────────────────────────────┐
                    │  VERCEL STATIC FRONTEND         │
                    │  Student · Employer · Admin     │
                    └────────────────┬────────────────┘
                                     │ REST API
                                     ▼
                    ┌─────────────────────────────────┐
                    │  RAILWAY JAVA HTTP SERVER       │
                    │  Auth · Jobs · Candidates · API │
                    └────────────────┬────────────────┘
                                     │ JDBC
                                     ▼
                    ┌─────────────────────────────────┐
                    │       POSTGRESQL DATABASE       │
                    │  Users · Jobs · Analyses        │
                    └─────────────────────────────────┘
```

---

## 🚀 Quick Start

### 1️⃣ Clone the repository

```bash
git clone https://github.com/singhjidhn20-boop/Resume-Analyzer.git
cd Resume-Analyzer
```

### 2️⃣ Start PostgreSQL

```bash
docker run --name resume-analyzer-postgres \
  -e POSTGRES_DB=resume_analyzer \
  -e POSTGRES_USER=resume_user \
  -e POSTGRES_PASSWORD=resume_pass \
  -p 5432:5432 -d postgres:16-alpine
```

### 3️⃣ Start the application

```bash
./run.sh
```

Open **http://localhost:8080**.

<details>
<summary><b>🛠️ Manual Java setup</b></summary>

```bash
javac -cp "lib/postgresql-42.7.7.jar" \
  ResumeAnalyzer.java Candidate.java Job.java BasicResumeAnalyzer.java \
  JobEligibilityChecker.java PostgreSQLRepository.java ResumeServer.java

java -cp ".:lib/postgresql-42.7.7.jar" ResumeServer
```

</details>

---

## 🔑 Demo Accounts

| Workspace | Email | Password |
|---|---|---|
| 🧑‍🎓 Student | `student@synapse.demo` | `student123` |
| 🏢 Employer | `employer@synapse.demo` | `employer123` |
| 🎓 College Admin | `admin@synapse.demo` | `admin123` |
| 🔧 Legacy Demo | `demo@synapse.ai` | `demo123` |

> **Demo safety:** credentials are provided for local demonstration and are not intended for production authentication.

---

## 🗂️ Project Structure

```text
Resume-Analyzer/
├── frontend/                 # Vercel static dashboard
│   ├── index.html
│   ├── student.html
│   ├── employer.html
│   ├── admin.html
│   ├── app.css
│   ├── auth.js
│   └── api/
├── backend/                  # Railway Java server
│   ├── ResumeServer.java
│   ├── PostgreSQLRepository.java
│   ├── Dockerfile
│   └── railway.toml
├── web/                      # Legacy/local static frontend copy
├── *.java                    # Core Java resume-analysis classes
├── run.sh                    # Local compile and launch script
└── Dockerfile                # Root backend deployment image
```

---

## 🔌 API Reference

Protected endpoints require:

```http
Authorization: Bearer synapse-demo-token
```

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/health` | Check service and database status |
| `POST` | `/api/auth/demo` | Authenticate a demo account |
| `GET` | `/api/stats` | Read placement and candidate metrics |
| `GET` | `/api/candidates` | List ranked candidates |
| `GET` | `/api/jobs` | Read available roles |
| `POST` | `/api/jobs` | Create a role |
| `POST` | `/api/analyze` | Analyze a resume against a role |

---

## ☁️ Deployment

<table>
  <tr>
    <th width="50%">▲ Vercel — Frontend</th>
    <th width="50%">🚂 Railway — Backend</th>
  </tr>
  <tr>
    <td>
      Set the root directory to <code>frontend</code><br>
      No build command is required<br>
      Set <code>ALLOWED_ORIGIN</code> on the backend
    </td>
    <td>
      Set the root directory to <code>backend</code><br>
      Attach a Railway PostgreSQL database<br>
      Railway provides <code>DATABASE_URL</code>
    </td>
  </tr>
</table>

### Frontend API configuration

Open the deployed app with the backend URL:

```text
https://your-vercel-site.vercel.app/?api=https://your-railway-service.up.railway.app
```

The URL is stored in browser `localStorage` after the first visit.

### Railway environment variables

| Variable | Required | Purpose |
|---|:---:|---|
| `DATABASE_URL` | ✅ | PostgreSQL connection string |
| `ALLOWED_ORIGIN` | ✅ | Exact Vercel origin or comma-separated origins |
| `PORT` | — | Railway supplies this automatically |
| `POSTGRES_URL` | — | Alternate PostgreSQL URL |
| `POSTGRES_USER` | — | Alternate local database user |
| `POSTGRES_PASSWORD` | — | Alternate local database password |

<details>
<summary><b>📦 Alternative Vercel API configuration</b></summary>

Set a meta tag in the frontend HTML:

```html
<meta name="api-base" content="https://your-api.up.railway.app">
```

Or run this once in the browser console:

```javascript
localStorage.setItem("SYNAPSE_API_BASE", "https://your-api.up.railway.app");
```

</details>

---

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Frontend | HTML5 · CSS3 · Vanilla JavaScript |
| Backend | Java 21 · JDK HTTP Server |
| Database | PostgreSQL 16 · JDBC |
| Frontend Hosting | Vercel |
| Backend Hosting | Railway · Docker |
| Resume Formats | TXT · PDF · DOCX |

---

<div align="center">

## 🌐 Live Project

[![Open Synapse](https://img.shields.io/badge/OPEN_SYNAPSE-Resume_Analyzer-2563EB?style=for-the-badge&logo=google-chrome&logoColor=white)](https://resume-analyzer-frontend-navy-five.vercel.app/)

<br>

**Built for smarter campus hiring decisions.**

</div>
