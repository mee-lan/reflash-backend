# Build both repositories into one same-origin service.
FROM node:22-alpine AS frontend
WORKDIR /build/frontend
# Update this immutable revision after releasing frontend changes.
ARG FRONTEND_REF=d31f9149552062f3b1966ceac76824dbfbfa0e2e
# Optional public walkthrough video URL, embedded by Vite at build time.
ARG VITE_DEMO_VIDEO_URL=""
ADD https://github.com/mee-lan/reflash-front/archive/${FRONTEND_REF}.tar.gz /tmp/frontend.tar.gz
RUN tar -xzf /tmp/frontend.tar.gz --strip-components=1 -C /build/frontend \
    && npm ci --no-audit --no-fund \
    && npm run build

FROM maven:3.9.12-eclipse-temurin-21 AS backend
WORKDIR /build/backend
COPY pom.xml ./
COPY .mvn/ .mvn/
COPY mvnw ./
COPY src/ src/
COPY --from=frontend /build/frontend/dist/ src/main/resources/static/
RUN sh ./mvnw -B -ntp verify

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=backend --chown=10001:10001 /build/backend/target/reflash-backend-0.0.1-SNAPSHOT.jar app.jar
USER 10001:10001
ENV SPRING_PROFILES_ACTIVE=demo
ENV JAVA_TOOL_OPTIONS="-Xms64m -Xmx224m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=32m -Xss512k -XX:+UseSerialGC"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
