#!/usr/bin/env sh
# API routes now require a session and CSRF token for mutations.
# Use the browser demo or the integration tests in DemoSecurityTests.java.
printf '%s\n' 'Run: SPRING_PROFILES_ACTIVE=demo COOKIE_SECURE=false ./mvnw spring-boot:run'
