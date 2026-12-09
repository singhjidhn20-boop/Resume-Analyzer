# Resume-Analyzer

## Production

[Open the Resume Analyzer](https://resume-analyzer-frontend-navy-five.vercel.app/)

## Deployment split

- **Vercel frontend:** deploy the `frontend/` directory.
- **Railway backend:** deploy the `backend/` directory.
- **Railway PostgreSQL:** attach a PostgreSQL database to the backend service.

The frontend never contains database credentials. It sends authenticated API requests to the public Railway URL.

### Vercel setup

1. Import this repository.
2. Set the Vercel Root Directory to `frontend`.
3. Deploy as a static site. No build command is required.
4. Set the Railway API URL in the browser, or use a query parameter:

```text
https://your-vercel-site.vercel.app/?api=https://your-railway-service.up.railway.app
```

After opening that URL once, the API URL is stored in `localStorage`.

### Railway setup

1. Import this repository.
2. Set the Railway Root Directory to `backend`.
3. Railway uses `backend/Dockerfile`.
4. Attach the Railway PostgreSQL plugin.
5. Set `ALLOWED_ORIGIN` to the exact Vercel domain, for example:

```text
ALLOWED_ORIGIN=https://your-project.vercel.app
```

Multiple Vercel origins can be comma-separated.

Railway provides `DATABASE_URL` automatically. The backend accepts both `DATABASE_URL` and local `POSTGRES_URL`, `POSTGRES_USER`, and `POSTGRES_PASSWORD`.

Synapse is a complete demo frontend and Java HTTP backend for the resume analyzer.

## Project structure

```text
Resume-Analyzer/
├── ResumeServer.java       # Java HTTP server and demo APIs
├── BasicResumeAnalyzer.java
├── ResumeAnalyzer.java
├── Candidate.java
├── Job.java
├── JobEligibilityChecker.java
├── Main.java
├── web/
│   ├── index.html
│   ├── auth.js
│   ├── role.js
│   ├── login/
│   │   ├── student.html
│   │   ├── employer.html
│   │   └── admin.html
│   ├── student.html
│   ├── employer.html
│   ├── admin.html
│   └── app.css
└── run.sh
```

## Run locally

```bash
./run.sh
```

The app expects PostgreSQL at `localhost:5432`. A Docker database can be started with:

```bash
docker run --name resume-analyzer-postgres \
  -e POSTGRES_DB=resume_analyzer \
  -e POSTGRES_USER=resume_user \
  -e POSTGRES_PASSWORD=resume_pass \
  -p 5432:5432 -d postgres:16-alpine
```

Or use the manual commands:

```bash
javac ResumeAnalyzer.java Candidate.java Job.java BasicResumeAnalyzer.java JobEligibilityChecker.java ResumeServer.java
java ResumeServer
```

Open `http://localhost:8080`.

## Demo login

| Role | Email | Password |
|---|---|---|
| Student | `student@synapse.demo` | `student123` |
| Employer | `employer@synapse.demo` | `employer123` |
| College Admin | `admin@synapse.demo` | `admin123` |
| Legacy demo | `demo@synapse.ai` | `demo123` |

Students can upload TXT, PDF, or DOCX resumes and analyze them against an employer-selected role. Employers can review candidates and run assessments. College admins can view placement and candidate analytics.

## Railway backend deployment

1. Deploy this repository to Railway using `Dockerfile`.
2. Provision a Railway PostgreSQL database.
3. Set `DATABASE_URL` automatically from the Railway PostgreSQL plugin.
4. Set `ALLOWED_ORIGIN` to the Vercel frontend origin, for example `https://resume-analyzer.vercel.app`.
5. `railway.toml` enables `/api/health` as the deployment health check.

Railway also supports:

- `POSTGRES_URL`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `PORT`

## Vercel frontend deployment

Deploy the repository to Vercel and set the project root to `web`, or keep the repository root and use the included rewrite rules.

Set the Railway API URL in `web/api-config.js` behavior by:

1. Setting `<meta name="api-base" content="https://your-api.up.railway.app">` in the HTML files, or
2. Running `localStorage.setItem("SYNAPSE_API_BASE", "https://your-api.up.railway.app")` once in the browser console.

The frontend has no build step and serves the JavaScript, CSS, and dedicated role HTML pages statically.

## API

- `GET /api/health`
- `POST /api/auth/demo`
- `GET /api/stats`
- `GET /api/candidates`
- `GET /api/jobs`
- `POST /api/analyze`

Protected endpoints require `Authorization: Bearer synapse-demo-token`.