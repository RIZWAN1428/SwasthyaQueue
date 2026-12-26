# SwasthyaQueue
![CI](https://github.com/RIZWAN1428/SwasthyaQueue/actions/workflows/ci.yml/badge.svg)
A queue and triage system for busy hospitals, the kind of government or public hospital where hundreds of people turn up and nobody really knows how long they'll wait.

I built this to learn backend engineering properly. Instead of a to-do app, I picked a problem with real design questions: who should be seen first, what happens when two staff click the same button at once, and how one system can serve many hospitals without mixing their data up.

It is a learning project. The priority formula is my own reasoning, not clinical advice, and it should not be used for real patients.

## What it does

**Priority queue.** A patient's priority is not just first come, first served. A critical patient should not wait behind twenty minor cases, but a minor case should not wait forever either. So the score is:

```
priority = severity x 10 + minutes waited x 0.3
```

Severity decides most of it, and waiting time slowly pushes a patient up (this is called "aging"). I picked the weights by testing numbers against an edge case. My first guess (3 and 2) let a mild patient who waited 10 minutes overtake a critical one who had just arrived, so I changed it.

**AI triage assistant.** Staff type in a patient's symptoms, and an LLM suggests which department to send them to and how severe the case is (1 to 5). The suggestion auto-fills the form, but staff can always override it. I used this because in a real hospital, a receptionist is not a doctor — they might send chest pain to General Medicine when it should go to Cardiology. The LLM acts as a second opinion.

The triage flow: Angular sends symptoms + department list to Spring Boot, Spring Boot forwards to a Python FastAPI service, that service calls Groq's API (Qwen model), and the JSON response (`{department, severity, reason}`) travels back up. I kept the prompt strict — `temperature: 0.2` and a forced JSON format — so it doesn't get creative with medical advice.

**Patient chatbot (LangGraph + tool calling).** A conversational chatbot on the public landing page helps patients before they even reach the receptionist. It can check live queue lengths in any department and list all available departments — using real data, not guesses.

Built with LangGraph, the chatbot runs as a graph: `user message → LLM decides → (optionally calls tools) → response`. The LLM doesn't call APIs directly — it outputs which function to call and with what arguments, the `ToolNode` executes it, and the result goes back to the LLM for a human-readable answer. Tools are decorated with `@tool` and bound to the LLM via `bind_tools()`. The graph loops between the chatbot node and the tools node until the LLM has enough information to reply.

For example, if a patient types "I have chest pain, how long will I wait?", the LLM calls `check_queue("Cardiology")`, which hits the Spring Boot API, gets the live count, and responds with the actual number of patients waiting.

**Document OCR and RAG.** The same Python service handles prescription scanning. Upload a photo, it OCRs the text, and staff can ask questions about it ("what medications are listed?"). It uses Groq for both OCR extraction and the Q&A.

**Pre-checkup router.** Some departments need another one done first, for example a blood test before consultation. Each rule is a row in a `DepartmentPrerequisite` table, and a token cannot be created until the patient has a completed token in every prerequisite department.

**Wait time and alerts (Kafka).** Estimated wait is the number of people ahead times the department's average time per patient. If a department has no average set, it falls back to 10 minutes. When the wait is 15 minutes or less, an alert fires.

Alerts originally used `@Async` — a background thread that pretended to send an SMS. It worked, but if the app crashed mid-alert, that alert was lost. And if 1000 alerts came at once, 1000 threads would spawn and kill the server. So I moved alerts to Kafka: the backend publishes an `AlertEvent` to a `wait-time-alerts` topic, and a consumer picks it up independently. Messages survive restarts, backpressure is handled by the queue, and tomorrow I could add an SMS consumer or an email consumer without touching the producer.

**Dashboard.** The dashboard shows three metric cards (departments, patients waiting, wait-time alerts) plus two charts: tokens per department (horizontal bar chart) and severity distribution (color-coded green-to-red for levels 1–5). Charts are pure CSS, no charting library.

**Live queue board (public).** A TV-screen-style board that shows all departments with their waiting patients, token numbers, and severity labels — color-coded by urgency. Auto-refreshes every 15 seconds. No login needed, designed for waiting-room displays.

**Public landing page.** The default page at `/` is for patients: a chatbot to ask questions, a link to the live queue board, and a staff login button tucked in the top right. Staff and admin features are behind authentication.

**Many hospitals, one app.** Every table has a `hospital_id`. The hospital comes from the signed login token, never from the request body, so staff can only see and change their own hospital's data.

**Roles.** `ADMIN` sets up departments, average times, prerequisites and staff accounts. `STAFF` registers patients, checks them in and completes tokens. The live queue page and chatbot are public, so a waiting-room screen needs no login. A seed admin is created on startup via `DataSeeder` (configurable through environment variables), so there's no chicken-and-egg problem.

**Observability.** Spring Actuator exposes health, info, and Prometheus metrics at `/actuator/prometheus`. Prometheus scrapes every 15 seconds. Grafana shows four panels: JVM heap memory, HTTP request rate, HTTP response time, and Kafka alerts sent (a custom Micrometer counter). If response time spikes or memory keeps climbing, I can see it before users complain.

## Tech stack

| Part | What I used |
|------|-------------|
| Backend | Java 17, Spring Boot 4, Spring Data JPA (Hibernate), Spring Security |
| Auth | JWT (jjwt), BCrypt password hashing |
| Database | PostgreSQL (pgvector) |
| Cache | Redis |
| Messaging | Apache Kafka (KRaft mode, no Zookeeper) |
| AI / LLM | Python, FastAPI, Groq API (Qwen model), LangGraph, LangChain |
| Chatbot | LangGraph (tool calling, StateGraph), LangChain Core |
| Observability | Spring Actuator, Micrometer, Prometheus, Grafana |
| Frontend | Angular (standalone components, signals, reactive forms), SCSS |
| Tests | JUnit 5, Mockito |
| CI/CD | GitHub Actions, Jenkins (Jenkinsfile) |
| Infra | Docker Compose (Postgres, Redis, Kafka, Prometheus, Grafana) |
| Deployment | AWS EC2 (backend + nginx), Kubernetes manifests (Deployment, Service, ConfigMap, Secret) |

## How it fits together

```
                                    ┌─────────────────┐
                                    │   Groq API       │
                                    │  (Qwen LLM)      │
                                    └────────▲─────────┘
                                             │
┌──────────┐    ┌────────────┐    ┌──────────┴─────────┐
│  Angular  │───▶  Spring     │───▶  Python FastAPI     │
│ Frontend  │◀──│  Boot API   │◀──│  (triage, OCR, RAG, │
└──────────┘    └─────┬──────┘    │   chatbot)          │
                      │           └────────────────────┘
         ┌────────────┼────────────────┐
         │            │                │
         ▼            ▼                ▼
   ┌──────────┐ ┌──────────┐    ┌──────────┐
   │PostgreSQL │ │  Redis   │    │  Kafka   │
   │ (pgvector)│ │ (cache)  │    │ (alerts) │
   └──────────┘ └──────────┘    └────┬─────┘
                                     │
                                     ▼
                              ┌─────────────┐
                              │  Consumer    │
                              │ (processes   │
                              │  alerts)     │
                              └─────────────┘

   ┌────────────┐      ┌──────────┐
   │ Prometheus  │─────▶│ Grafana  │
   │ (scrapes    │      │(dashboards│
   │  /actuator) │      │ & charts) │
   └────────────┘      └──────────┘
```

- Controllers only translate HTTP to a Service call. No business logic.
- Services hold the rules (duplicate checks, prerequisites, priority, wait times).
- Responses are DTOs, never entities. I found out why the hard way (see below).
- Live priority scores sit in Redis. Writing a score to Postgres for every waiting patient each time someone looked at the queue was wasteful, so a background job copies them to Postgres every 30 seconds instead.
- Kafka decouples alert sending from the request thread. The producer fires and forgets, the consumer handles delivery.
- Prometheus scrapes Spring Actuator metrics. Grafana visualises them. A custom `swasthya_alerts_sent_total` counter tracks Kafka alerts independently of Kafka's own metrics.
- The chatbot (LangGraph) calls Spring Boot APIs via tool functions to get real-time queue data, keeping the LLM grounded in actual numbers.

```
backend/src/main/java/com/swasthyaqueue/backend/
  client/  config/  controller/  dto/  entity/  exception/
  kafka/  repository/  security/  service/
ocr-service/
  main.py  chatbot.py  tools.py  generate.py  requirements.txt
frontend/src/app/
  pages/  services/  guards/  interceptors/  layout/
monitoring/
  prometheus.yml
docs/
```

## API

| Method | Endpoint | Who |
|--------|----------|-----|
| POST | `/api/staff/login` | public |
| POST | `/api/staff` | ADMIN |
| GET | `/api/departments` | public (all depts) / STAFF, ADMIN (hospital-filtered) |
| POST | `/api/departments` | ADMIN |
| PUT | `/api/departments/{id}/avg-time` | ADMIN |
| POST | `/api/departments/{id}/prerequisites/{prerequisiteId}` | ADMIN |
| POST | `/api/patients` | STAFF |
| GET | `/api/patients`, `/api/patients/{id}` | STAFF |
| POST | `/api/queue-tokens` | STAFF |
| PUT | `/api/queue-tokens/token/{id}` | STAFF |
| GET | `/api/queue-tokens/department/{id}` | public |
| GET | `/api/queue-tokens/department/{id}/all` | public |
| GET | `/api/dashboard` | STAFF, ADMIN |
| POST | `/api/triage` | STAFF |
| POST | `/api/chat` | public (forwarded to the Python service) |
| GET | `/actuator/prometheus` | public |
| GET | `/actuator/health` | public |

## Running it locally

You need Java 17, Node 20+, and Docker.

**1. Start all services with Docker Compose**

```bash
docker compose up -d
```

This starts Postgres (pgvector), Redis, Kafka, Prometheus and Grafana in one command.

**2. Create the database and the token-number sequence**

```bash
docker exec -it swasthya-postgres psql -U postgres -c "CREATE DATABASE swasthyaqueue;"
docker exec -it swasthya-postgres psql -U postgres -d swasthyaqueue -c "CREATE SEQUENCE token_number_seq START 1;"
```

**3. Add `.env` files** (both are git-ignored)

In `backend/.env`:
```
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=put-a-long-random-string-here-at-least-32-characters
GROQ_API_KEY=your-groq-api-key
ADMIN_USERNAME=admin
ADMIN_PASSWORD=admin123
ADMIN_HOSPITAL_ID=1
```

In `ocr-service/.env`:
```
GROQ_API_KEY=your-groq-api-key
BACKEND_URL=http://localhost:8080
```

In the project root `.env` (for Docker Compose):
```
DB_NAME=swasthyaqueue
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

**4. Run the backend**

```bash
cd backend
./mvnw spring-boot:run        # mvnw.cmd on Windows
```

The `DataSeeder` creates a seed admin automatically on first startup (configurable via the `ADMIN_*` env vars). No manual SQL needed.

**5. Run the Python AI service**

```bash
cd ocr-service
pip install -r requirements.txt
uvicorn main:app --port 5000
```

This powers the triage assistant, OCR, RAG, and the patient chatbot. The browser never calls it directly: Spring Boot forwards requests to it. If it runs somewhere else, set `OCR_SERVICE_URL` for the backend.

**6. Run the frontend**

```bash
cd frontend
npm install
ng serve
```

Open http://localhost:4200 — the public landing page loads with the chatbot. Click "Staff Login" to access the dashboard.

**7. Add the first hospital** (one-time SQL, until the UI is built)

```bash
docker exec -it swasthya-postgres psql -U postgres -d swasthyaqueue -c "INSERT INTO hospitals (name, city) VALUES ('Demo Hospital', 'Delhi');"
```

**Monitoring.** Prometheus is at http://localhost:9090 and Grafana at http://localhost:3000 (login: admin/admin). The Grafana dashboard "SwasthyaQueue Monitoring" shows JVM memory, HTTP request rate, response time, and Kafka alerts.

**Timezone gotcha.** On a Windows machine set to India time, Java reports the zone as `Asia/Calcutta`, which the Postgres container rejects. The app sets `Asia/Kolkata` itself on startup, but tests don't go through that code. If tests fail with "Unable to determine Dialect", set `JAVA_TOOL_OPTIONS=-Duser.timezone=Asia/Kolkata`.

## Tests

```bash
cd backend
./mvnw test
```

Most tests are unit tests with fake repositories (Mockito), so they need no database:

- `PatientServiceTest`: a duplicate phone number in the same hospital is rejected.
- `QueueTokenServiceTest`: a token can't be completed twice, a staff member can't complete another hospital's token, wait times use the department average (or the 10 minute default), and an alert fires at exactly 15 minutes.

To run only these (no Docker needed): `./mvnw test -Dtest="*ServiceTest"`. The generated `contextLoads` test starts the whole app, so it needs Postgres and Redis running.

CI runs on every push via GitHub Actions.

## Things that went wrong, and what I took from them

- **Infinite JSON.** Returning a `Patient` entity made the API loop forever (patient, its tokens, each token's patient, and so on). It happened again with departments and prerequisites. I now return flat response DTOs only.
- **`Role_ADMIN` vs `ROLE_ADMIN`.** One letter case in the JWT filter made every role check fail while the token itself was perfectly valid.
- **The same typo in two places.** A missing colon in a Redis key meant the sync job never found any scores. I fixed one copy, then had to fix the other. Now there's one `buildRedisKey()` method.
- **Angular didn't refresh the screen.** New Angular runs without zone.js, so a plain property updated inside `.subscribe()` doesn't re-render. Signals fixed it.
- **A misspelled setter parameter** (`estimateWaitMinutes`) quietly did nothing. No error, just a null that I traced for a while.
- **Race conditions.** Two staff completing the same token at once, and two requests registering the same phone number at once. I forced both with a 3 second pause to prove them, then fixed them: optimistic locking (`@Version`) for the first, a database unique rule plus a clear error message for the second. Token numbers come from a Postgres sequence for the same reason.
- **`@Async` to Kafka.** Alerts started as `@Async` background threads. It worked until I thought about what happens if the app crashes mid-alert (lost forever) or 1000 alerts fire at once (out of memory). Kafka solved both: messages are persisted, backpressure is handled, and consumers process at their own speed.
- **N+1 queries.** Showing patient names on the queue fired one database query per patient. Hibernate's SQL log made it obvious (3 patients, 3 queries). `@BatchSize` on `Patient` loads them together, so it's one query now.
- **Groq model deprecations.** The LLM model I started with (`qwen/qwen3-8b`) got removed by Groq a few weeks later. I had different models in different functions, so when one broke, I had to hunt through files. Fixed it with a single global `MODEL` variable — change it once, works everywhere.
- **Chicken-and-egg admin.** Staff registration requires ADMIN role. But to get an ADMIN, you need to register one. I was manually inserting SQL. `DataSeeder` with `CommandLineRunner` now creates a seed admin on startup from env vars.
- **403 on triage endpoint.** Spring Security's `anyRequest().hasRole("STAFF")` was blocking the new `/api/triage` endpoint. The triage controller existed but had no security rule. I had to add it explicitly to the security config.
- **Public API calling authenticated service.** Making `GET /api/departments` public broke it — the service called `CurrentUser.getHospitalId()` which crashes without a JWT. Fixed by adding a separate `getAllDepartmentsPublic()` method and checking authentication status in the controller.
- **Angular change detection with nested subscriptions.** The queue board loaded data (confirmed in Network tab) but rendered nothing. `Map.set()` doesn't trigger re-render because Angular detects reference changes, not mutations. Fixed by switching to plain objects with spread operator (`{ ...obj }`) and using `ChangeDetectorRef.detectChanges()` to force re-render after nested HTTP responses.
- **CSS class binding overriding all classes.** Chat bubbles disappeared because `[class]="msg.role"` replaced every CSS class on the element. Changed to `[class.user]="msg.role === 'user'"` which adds the class without removing others.

My rough build diary is in [docs/every_step.md](docs/every_step.md). It's messy, written as I went.

## Live demo

The app is deployed on AWS and accessible at:

**http://65.0.99.240** — the public landing page loads first (chatbot + queue board). Click "Staff Login" and use `admin` / `admin123`.

Backend (Spring Boot) and frontend (Angular) both run on a single EC2 `t3.micro` instance in Mumbai (`ap-south-1`). Nginx serves the Angular build and reverse-proxies `/api/` requests to the Spring Boot backend. Redis, Kafka, Prometheus and Grafana are not on the live instance (too heavy for 1 GB RAM), but the backend gracefully handles their absence — APIs work fine, alerts fall back to `@Async`, and the health endpoint reports UP with those checks disabled.

HTTPS is available via Cloudflare Quick Tunnel (`cloudflared tunnel --url http://localhost:80`), which provides a temporary `trycloudflare.com` URL. The URL changes on each tunnel restart.

## Deployment

**AWS EC2 (live).** Amazon Linux 2023, Java (Corretto), PostgreSQL 16, nginx. The backend jar runs as a background process with a custom `application-ec2.properties` that disables Kafka and Redis health checks. Nginx handles routing: static files for Angular, reverse proxy for the API.

**Kubernetes (manifests ready).** The `k8s/` folder has production-ready manifests for the full stack:
- `deployment.yaml` — 2 replicas, readiness/liveness probes on `/actuator/health`, resource limits (256Mi–512Mi RAM, 250m–500m CPU)
- `service.yaml` — NodePort on 30080
- `configmap.yaml` — service hostnames (Postgres, Kafka, Redis) as environment variables
- `secret.example.yaml` — template for the database credentials and JWT secret. Copy it to `secret.yaml` (git-ignored) and fill in your own values

These run on minikube locally or any managed Kubernetes cluster (EKS, GKE).

**Jenkins (pipeline ready).** `Jenkinsfile` defines a 5-stage declarative pipeline: Checkout → Build → Test → Docker Image → Deploy to Staging. The Docker image is tagged with Jenkins `BUILD_NUMBER` for rollback support. A `backend/Dockerfile` builds a minimal Alpine-based JRE image.

## What it doesn't do yet

- The JWT is kept in `localStorage`, which is simple but open to XSS. An httpOnly cookie would be safer.
- `ADMIN` can't use the `STAFF` endpoints, because roles are not hierarchical here.
- Hospitals are created with SQL. There's no UI for that.
- Tables come from Hibernate's `ddl-auto=update`. A real project would use migrations (Flyway).
- Alerts are processed by a Kafka consumer but only printed to the console, not sent as real SMS or email.
- The chatbot doesn't maintain conversation history across page refreshes — each visit starts fresh.
