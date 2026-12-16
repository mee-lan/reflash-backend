# Reflash backend

Spring Boot 3.5.9, Java 21, Maven wrapper 3.9.12. Run `./mvnw verify`.

For a seeded local demo: `SPRING_PROFILES_ACTIVE=demo COOKIE_SECURE=false ./mvnw spring-boot:run`.
The `demo` profile recreates fictional in-memory H2 data on every process start. Student/teacher access is public; administrator access exists only when `DEMO_ADMIN_PASSWORD` (>=12 characters) is set privately.

This repository is the Render deployment entry point. Its Dockerfile builds the frontend from a pinned GitHub commit and serves the result from this application's classpath. Authentication routes are GET `/api/auth/login`, GET `/api/auth/session`, POST `/api/auth/logout`; unsafe requests require a session CSRF token from GET `/api/public/csrf`.

Optional server-only variables: `GEMINI_API_KEY`, `GEMINI_MODEL`, `SUPABASE_URL`, `SUPABASE_SERVICE_KEY`, `SUPABASE_BUCKET`. Missing external keys never prevent startup. Keep `COOKIE_SECURE=true` behind Render HTTPS. Never use real student data or public administrator credentials in this demo.

See [DEPLOYMENT.md](DEPLOYMENT.md) for Docker, Render, free-tier restrictions, image policies and release checks.
