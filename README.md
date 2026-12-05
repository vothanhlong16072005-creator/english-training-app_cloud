# EnglishMaster — AI Speaking & Cloud Vocabulary Studio

[![CI/CD Pipeline](https://github.com/vothanhlong16072005-creator/english-training-app_cloud/actions/workflows/deploy.yml/badge.svg)](https://github.com/vothanhlong16072005-creator/english-training-app_cloud/actions/workflows/deploy.yml)
[![Keep-Alive](https://github.com/vothanhlong16072005-creator/english-training-app_cloud/actions/workflows/keep_alive.yml/badge.svg)](https://github.com/vothanhlong16072005-creator/english-training-app_cloud/actions/workflows/keep_alive.yml)
![Java](https://img.shields.io/badge/Java-17%20%7C%20Spring%20Boot%204-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-18%20%7C%20Vite%207-61DAFB?logo=react&logoColor=black)
![FastAPI](https://img.shields.io/badge/FastAPI-Faster--Whisper-009688?logo=fastapi&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16%20JSONB-4169E1?logo=postgresql&logoColor=white)
![Cloudinary](https://img.shields.io/badge/Cloudinary-Media%20CDN-3448C5?logo=cloudinary&logoColor=white)

Cloud-native English shadowing, AI pronunciation evaluation, and spaced-repetition vocabulary platform built for **Cloud Computing (IS2023 — Group 10, VKU)** and deployed on **Render Blueprints (IaC)** with automated **GitHub Actions CI/CD**.

- **Course:** Cloud Computing (IS2023) — Faculty of Computer Engineering and Electronics, VKU
- **Advisor:** Dr. Hoang Huu Duc
- **Live Web App:** [https://english-frontend-1gwz.onrender.com](https://english-frontend-1gwz.onrender.com)
- **Live Backend API:** [https://english-backend-bgos.onrender.com](https://english-backend-bgos.onrender.com)

---

## 1. Live Production Infrastructure

| Service / Layer | Cloud Provider | Endpoint / Identifier | Role |
| :--- | :--- | :--- | :--- |
| **Frontend Web Client** | Render Web Service (Nginx) | [https://english-frontend-1gwz.onrender.com](https://english-frontend-1gwz.onrender.com) | React 18 SPA, bilingual EN/VI UI, SVG analytics |
| **Backend Core API** | Render Web Service (Docker, Java 17) | [https://english-backend-bgos.onrender.com](https://english-backend-bgos.onrender.com) | Spring Boot 4 REST API, JWT/OAuth2, Circuit Breaker, Async Worker |
| **AI Microservice** | Render Web Service (Docker, Python 3.11) | [https://english-ai-xg5b.onrender.com](https://english-ai-xg5b.onrender.com) | FastAPI, Faster-Whisper STT, YouTube Transcript + Groq LLM |
| **Managed Database** | Render PostgreSQL DBaaS | `english-db` (SSL Private Network) | Relational storage + native `JSONB` lateral analytics |
| **Media & Audio CDN** | Cloudinary (`dstpzjcom`) | `res.cloudinary.com/dstpzjcom` | Avatars (`300x300`), profile covers (`1440x420`), voice recordings |
| **CI/CD & Keep-Alive** | GitHub Actions & UptimeRobot | `.github/workflows/deploy.yml`, `keep_alive.yml` | Automated tests, lint/build, deploy hooks, anti-sleep pings |

---

## 2. Cloud Architecture

```mermaid
flowchart LR
    Client["Browser Client (HTTPS)"] -->|"Static SPA"| FE["english-frontend (React + Nginx)"]
    Client -->|"REST API + JWT"| BE["english-backend (Spring Boot 4)"]

    BE -->|"Circuit Breaker: Primary"| AI["english-ai (FastAPI + Faster-Whisper)"]
    BE -->|"Failover < 1s (whisper-large-v3-turbo)"| GROQ["Groq Cloud AIaaS"]

    BE -->|"JDBC SSL + JSONB Queries"| DB[("PostgreSQL DBaaS")]
    BE -->|"Upload Avatars / Covers / Audio"| CLD["Cloudinary Media CDN"]
    Client -->|"Stream Media (HTTP Range)"| CLD

    GH["GitHub Actions CI/CD"] -->|"Test + Build + Deploy Hooks"| BE
    GH -->|"Keep-Alive Cron"| AI
```

---

## 3. Core Cloud & Product Capabilities

### High-Availability Hybrid AI Evaluation
- **Circuit Breaker & Cloud Failover:** Evaluates spoken audio via the self-hosted `english-ai` Faster-Whisper container (`CLOSED` -> `OPEN` -> `HALF_OPEN`) and automatically fails over to **Groq Cloud Whisper (`whisper-large-v3-turbo`)** using a pure-Java Levenshtein scorer (`PronunciationScorer`) when the primary node is unreachable.
- **Mode Selection & Telemetry:** Users can switch between `Auto Failover (Render <-> Groq)` and `Groq Cloud Turbo`, with real-time provider and latency badges (`ms`).

### AI Personal Cloud Studio (Async Media Pipeline)
- **Async Request-Reply (`HTTP 202 Accepted`):** Long YouTube videos are processed off the request thread by a bounded `@Async` worker (`cloudStudioExecutor`) with live progress polling (`QUEUED` -> `FETCHING_TRANSCRIPT` -> `SAVING` -> `COMPLETED`).
- **Cloud Content Deduplication Cache:** Importing an already-processed `videoId` clones the cached transcript, IPA, and translations in under 50ms without consuming AI tokens or daily quota.
- **Multi-Tenant Governance:** Lessons support `PUBLIC` and `PRIVATE` visibility with IDOR ownership enforcement and a 5-job/day AI import quota per user.

### PostgreSQL `JSONB` Analytics & Smart Review
- **Native `JSONB` Aggregation:** `EvaluationRepository` runs `CROSS JOIN LATERAL jsonb_array_elements(...)` directly inside PostgreSQL to rank each learner's recurring mispronounced words (`GET /api/evaluate/weak-words`).
- **One-Click Smart Review:** Enriches weak words with IPA and Vietnamese translations and syncs them straight to the learner's cloud personal deck (`POST /api/evaluate/smart-review/save-all`).

### Cloudinary Media Offloading & Editorial Studio UI
- **Cloud Voice Journal & Profile Media:** Offloads `.webm` speaking recordings (`pronunciations/`), avatars (`avatars/`), and profile cover banners (`covers/`) to Cloudinary CDN with graceful fallback.
- **Curated Dataset & Demo Mode:** Pre-seeded with **14 CEFR-leveled lessons (`A1`–`B2`)**, **9 vocabulary tracks (156 entries)**, and a one-click **`demo_student`** account (`Demo@2026`) featuring 14 historical evaluations, 3 SVG analytics charts, and the `JSONB` error heatmap.

---

## 4. Quick Verification on Live Production

1. Open **[https://english-frontend-1gwz.onrender.com](https://english-frontend-1gwz.onrender.com)** and filter lessons by CEFR level (`A1`–`B2`) or click **Import YouTube (Cloud Studio)**.
2. Go to `/login` and click **Try Instant Demo Account (`demo_student`)** to inspect the **Overview**, **Analytics** (3 SVG charts + PostgreSQL `JSONB` heatmap), **Speaking History** (with Cloudinary audio playback), and **Saved Words** tabs.
3. Open `/lesson/7`, record any sentence, and inspect word-level scoring, provider latency telemetry, and Cloudinary audio playback.

---

## 5. CI/CD Pipeline & Infrastructure as Code

- **Infrastructure as Code ([`render.yaml`](./render.yaml)):** Declares all 4 cloud resources (`english-backend`, `english-ai`, `english-frontend`, `english-db`) for single-click Render Blueprint provisioning.
- **Automated CI/CD ([`.github/workflows/deploy.yml`](./.github/workflows/deploy.yml)):**
  - `backend-ci`: JDK 17 + `./mvnw -B test` (`CoreLogicUnitTest` offline unit suite) + package JAR.
  - `frontend-ci`: Node 20 + `npm run lint` + `npm run build`.
  - `ai-engine-ci`: Python 3.11 + `py_compile main.py`.
  - `deploy-render`: Triggers Render Deploy Hooks when configured via GitHub Secrets.
- **Anti-Sleep Scheduler ([`.github/workflows/keep_alive.yml`](./.github/workflows/keep_alive.yml)):** Runs every 10 minutes alongside UptimeRobot monitors to minimize Render Free Tier cold starts.

---

## 6. Documentation Index (`docs/`)

| Document | Description | Link |
| :--- | :--- | :--- |
| **3-Chapter Technical Report** | Complete VKU 3-chapter project report with architecture, configs, screenshot guide, and cloud comparison | [`docs/BAO_CAO_3_CHUONG.md`](./docs/BAO_CAO_3_CHUONG.md) |
| **System Overview & Changelog (Plan 0–6)** | Full system architecture & detailed changelog from Plan 0 through Plan 6 for report & slide handoff | [`docs/TONG_QUAN_HE_THONG_VA_THAY_DOI_PLAN_0_6.md`](./docs/TONG_QUAN_HE_THAY_DOI_PLAN_0_6.md) |
| **Presentation Outline** | 14-slide defense script and demo walkthrough | [`docs/DAN_Y_SLIDE_THUYET_TRINH.md`](./docs/DAN_Y_SLIDE_THUYET_TRINH.md) |
| **Team Handoff Guide** | Role-based checklist and 3-minute live demo script | [`docs/HUONG_DAN_BAN_GIAO_NHOM_10.md`](./docs/HUONG_DAN_BAN_GIAO_NHOM_10.md) |
| **Execution Plans** | Phase-by-phase engineering and UI/Cloud plans | [`docs/plan/00_MASTER_PLAN_AND_ISSUES.md`](./docs/plan/00_MASTER_PLAN_AND_ISSUES.md) |

---

## 7. Local Development

```bash
git clone https://github.com/vothanhlong16072005-creator/english-training-app_cloud.git
cd english-training-app_cloud
cp .env.example .env
docker compose up --build -d
```

Local service endpoints:
- **Frontend:** `http://localhost`
- **Backend API:** `http://localhost:8080/api/lessons`
- **AI Engine:** `http://localhost:8000/`

---

## 8. Contributors — Group 10 (VKU)

- **Vo Thanh Long** — Lead Cloud DevOps, CI/CD & Full-Stack Architecture
- **Huynh Duc Nhan** — Cloud Quality Assurance & Documentation Lead
- **Group 10 Members** — Cloud Computing (IS2023)
