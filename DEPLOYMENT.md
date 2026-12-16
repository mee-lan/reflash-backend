# Reflash: free, resettable portfolio demo

Prepared December 16, 2026. This backend repository is the deployment entry point for one Render Free web service. Its Dockerfile downloads the public frontend source at the immutable commit pinned in `FRONTEND_REF`, builds it and includes it in Spring Boot. Both original repositories remain separate. No cross-repository credentials or third deployment repository are needed. No Render service has been created or deployed.

## What changed

- Recruiter landing page at `/`: project explanation, interactive sample flashcard, student/teacher/admin walkthroughs, contribution statement, source links and one-click public demo entry.
- One origin for the frontend and API, explicit SPA routing, Java 21 build/runtime, health endpoint and Render Free Blueprint.
- Session authentication lives at `/api/auth/login`, `/api/auth/session`, POST `/api/auth/logout`. CSRF is enabled; frontend requests fetch a session token before mutations.
- Default Spring Security headers restored, credentialed CORS restricted, teacher creation endpoints verify course/deck ownership, authentication state is request-local.
- Safe fictional seed data, encoded public demo passwords, optional private administrator, H2 identity counters corrected and per-student flashcard uniqueness/locking.
- Student profile read endpoint works. Shared demo profile/password changes are intentionally disabled. Incomplete registration and teacher analytics are not promoted.
- Gemini is optional with timeout, bounded input/card count, sanitized errors and a shared process-local request budget. It does not retry failed requests automatically.
- Optional Supabase image uploads go through the backend, which enforces teacher ownership, CSRF, a 2 MB limit, PNG/JPEG/WebP signatures, random paths and a shared upload budget. The Markdown preview is sanitized with DOMPurify.
- App screens are lazy-loaded. An error boundary offers a reload when a screen cannot load, including after an asset-changing deployment. Progress state clears when switching accounts.

## Run locally

Prerequisites: Docker, or Node >=22.12 and Java 21. Do not put real student data in this demo.

```sh
# From the backend repository root:
docker build -t reflash-demo .
docker run --rm --name reflash-demo --memory=512m --memory-swap=512m \
  -p 127.0.0.1:8080:8080 -e COOKIE_SECURE=false reflash-demo
```

Open http://localhost:8080. The image uses the `demo` Spring profile. Its non-root JVM has a 224 MB max heap, Serial GC and bounded metaspace/code cache. The backend listens on Render's `PORT` (8080 by default). H2 is in memory and is deliberately reset on every process restart. You can stop this disposable local container with `docker stop reflash-demo`.

For separate development:

```sh
# From the backend repository root
SPRING_PROFILES_ACTIVE=demo COOKIE_SECURE=false ./mvnw spring-boot:run
# In another terminal:
cd ../reflash-front
npm ci
npm run dev
```

Vite proxies `/api` to localhost:8080. Leave `VITE_API_URL` empty. Build-time frontend variables must never contain backend secrets.

## Demo access

These are intentionally public, disposable credentials, encoded in the database at startup:

| Role | Identifier | Password |
| --- | --- | --- |
| Student | `2026_12_A_01` | `ReflashDemo2026!` |
| Teacher | `demo.teacher` | `ReflashDemo2026!` |

The student belongs to Computer Networks and Database Systems; the public teacher is assigned only to Computer Networks. A second fictional teacher/student supports access-boundary tests. No administrator is created unless `DEMO_ADMIN_PASSWORD` is set to a private value of at least 12 characters. Its username is `demo.admin`; sign in at `/admin`. Keep that password only in local environment/Render secrets. Never add it to the landing page or Git. New accounts/courses created by the administrator also reset on restart.

## Render setup (not executed)

1. Review this repository's `Dockerfile`, `.dockerignore` and `render.yaml`. The frontend commit is pinned in the Dockerfile; after future frontend changes, update that pin in a backend commit.
2. Select `mee-lan/reflash-backend`, branch `main`, as the Git repository in Render. Publishing to Render is a separate step and has not been performed.
3. Create a Blueprint from `render.yaml`, or create a Docker Web Service manually with Dockerfile `./Dockerfile`, context `.`, plan **Free**, region **Singapore**, health path `/api/public/health`. Blueprint creation itself starts a deployment even though automatic deploys are disabled.
4. The Blueprint sets `SPRING_PROFILES_ACTIVE=demo`, `COOKIE_SECURE=true`, and the configurable Gemini model. It declares no database, disk, or paid service. Use the free `onrender.com` domain with managed HTTPS. A credit card/paid upgrade is unnecessary for the intended setup; if the account flow requires one, stop and review before proceeding.
5. Optional secrets can be added in Render's environment settings after the core demo works. They are not required to boot. Do not paste keys into chat, source files or screenshots.
6. Check `/api/public/health`, landing/deep links, login, CSRF, role boundaries and study/edit workflows on the actual HTTPS domain before sharing it. Use manual deployments; the Blueprint disables automatic deploys.

Render Free sleeps after 15 minutes without inbound traffic and may take about a minute to wake. Startup on Render's shared CPU has not been measured locally. All application changes and sessions disappear after a restart. The UI explains this. No uptime pings are configured to evade idle sleeping. The free workspace has 750 instance hours/month and separate bandwidth/build limits; keep the plan free and avoid a payment method where possible because supplemental usage can otherwise be billed.

## Optional Supabase Free image storage

Yes, the Free plan is suitable for a few public demo images. Current published allowance includes 1 GB file storage; low-activity projects can pause after seven days. The core app remains usable without it.

1. Create a Free Supabase project and a dedicated **public** bucket named `reflash-demo-images`.
2. Set bucket restrictions to 2 MB/file and MIME types `image/png`, `image/jpeg`, `image/webp`.
3. Do not create anonymous INSERT, UPDATE or DELETE policies. Public reading is deliberate: demo images must contain no private information. Upload authorization is enforced by Spring, not Supabase Auth.
4. Set server-only `SUPABASE_URL=https://<project-ref>.supabase.co`, `SUPABASE_SERVICE_KEY=<legacy service_role key>`, `SUPABASE_BUCKET=reflash-demo-images` in Render. The implementation uses the legacy service-role JWT with both `apikey` and Bearer headers; do not substitute a new key type without testing its authorization behavior. This is a privileged backend credential; use a dedicated demo project and never expose it as `VITE_*`.
5. Test a small image upload while signed in as the assigned teacher, saving the card and reloading it as a student. Confirm an unassigned teacher cannot upload to that deck.

Uploads are at most 10 attempts per running process, at most 2 MB each. This is an abuse guard, **not** a durable provider quota: it resets on restart. Uploaded objects persist in Supabase even when H2 resets; periodically delete abandoned demo images from the dedicated bucket. Keep the Supabase account on its Free plan and monitor storage/egress. No Supabase project or bucket was created during preparation; live credential/permission checks remain required.

## Optional Gemini free API

Yes, selected models have free input/output usage within account quotas. Current default is configurable `gemini-3.5-flash-lite`; choose a model your own AI Studio project actually permits. The previous `gemini-2.5-flash` identifier is deprecated/rerouted. The implementation uses the HTTPS API directly, avoiding the old SDK/model compatibility assumption.

1. Create an API key in a Gemini Developer API project with free-tier eligibility. Keep paid billing disabled for the $0 demo and check the actual project/model quotas in AI Studio.
2. Add server-only `GEMINI_API_KEY` and, if needed, `GEMINI_MODEL` in Render. No key is required for local builds or startup.
3. Test a short public educational paragraph, review the draft, save selected cards and reload them. Also verify disabled AI and quota-exhausted behavior. Manual card creation must always remain available.

The request is limited to 6,000 characters and 1–10 cards; outbound generation has a 25-second timeout, no automatic retries, a 20-attempt budget per process and one concurrent request. These are best-effort shared demo guards, not durable daily limits. Provider quotas are the final boundary. A 429 returns a friendly error; a missing key returns 503. The frontend hides generation behind a disabled button when no key is configured. No automatic paid fallback exists.

Google says free-tier content may be used to improve its products. The generation dialog explains this; submit only public/synthetic learning text. No live Gemini calls were made, so account eligibility, model response shape and real provider failures need a final live check with your key.

## Verification and release checklist

- Frontend: `npm ci`, `npm run build`, `npm run lint`.
- Backend: `./mvnw verify`. Integration checks cover public health/config, unauthenticated access, missing role, session persistence, CSRF token issuance/use, logout protection, teacher ownership, student profile secrecy/read-only demo behavior, optional AI/validation, persisted study updates and real 404s.
- Container: build all stages and run with a 512 MB cap; check health, memory/OOM state, static files, frontend deep links and API errors.
- Browser: landing sample, student entry, assigned course/deck, reveal/rate/end study, refresh progress; teacher entry/create/edit/quiz; responsive landing; session expiry/restart login.
- Administrator: set a private admin password and verify create accounts/course/membership; admin credentials must never become public demo buttons.
- Optional external services: test with your own free-tier keys. No live tests are implied by a successful build.
- Before sharing: review attribution/content, confirm all data is fictional, verify Singapore/free plan and HTTPS, and check provider quotas. The app remains an intentionally shared sandbox, not a production multi-tenant school system.

## Monitor and remove

Use Render logs, its health check and usage dashboard. Do not log API keys, upstream request bodies, passwords or student text. A cold start/login reset is expected. Supabase storage and Gemini project usage have separate dashboards.

To retire the demo, delete the Render web service, delete the dedicated Supabase bucket/project if no longer needed, revoke the Gemini key, and remove unused deployments/secrets. The Blueprint declares no paid resources.

## Inspected source baseline

- Frontend `mee-lan/reflash-front`, main, `89f7d7ade300e7d8ebcdfef8e0e044b90708638c`.
- Backend `mee-lan/reflash-backend`, main, `8274c57c684d9d52232b9093a4d9e7690bde2d62`.

The hashes above record the original inspection baseline. Subsequent changes are recorded in the repositories' Git history. The Dockerfile pins the frontend release commit. No Render deployment has been performed.

## Official references checked December 16, 2026

- Render free limits: https://render.com/docs/free
- Docker deploys: https://render.com/docs/docker
- Blueprint fields: https://render.com/docs/blueprint-spec
- Supabase pricing: https://supabase.com/pricing
- Supabase pausing: https://supabase.com/docs/guides/platform/free-project-pausing
- Supabase storage access: https://supabase.com/docs/guides/storage/security/access-control
- Gemini pricing/data use: https://ai.google.dev/gemini-api/docs/pricing
- Gemini model lifecycle: https://ai.google.dev/gemini-api/docs/deprecations

## Preparation results

- Frontend production build: passed.
- Frontend ESLint: passed, zero errors and warnings.
- Final Docker multi-stage build: passed; all 13 backend tests passed inside the build.
- Real HTTP smoke script: passed against the final image (health, SPA routing, cookies, CSRF, teacher creates/ownership, student progress persistence, logout).
- Final container after smoke traffic: approximately 334 MiB of 512 MiB, running, no OOM, zero restarts. This is a local memory-cap check, not a Render CPU/cold-start benchmark.
- Browser: sample reveal; student demo/course/study/rating/end/progress; teacher demo/create deck/add card/reload; quiz preview; mobile workflow layout checked at 390px with no horizontal overflow. Actual PDF printing was not exercised.
- Supabase/Gemini live calls and Render deployment: not performed.

The `scripts/smoke.py` script mutates fictional demo data and should be run only against a disposable demo, never a real school deployment.
