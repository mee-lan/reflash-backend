# Reflash backend

Reflash connects classroom lessons to spaced-repetition practice. Teachers build flashcard decks, and students reveal answers, rate their recall, and return for scheduled reviews.

**[Open the live app](https://reflash-app.onrender.com/)** · [Watch the 27-second trailer](https://reflash-app.onrender.com/#walkthrough) · [Frontend repository](https://github.com/mee-lan/reflash-front)

[Try the Azure preview](https://reflash.nicecliff-e987959d.japaneast.azurecontainerapps.io/). It scales to zero when idle, so the first request can take longer.

Try the student or teacher demo from the landing page with one click. The first request may take about a minute while the free host starts. Demo edits and progress reset when the app restarts.

## How it runs

- **Spring Boot and Java 21** serve the API and the React frontend in one Docker service on Render. The build pins a frontend commit, so each backend release includes a specific frontend version.
- **Spring Security** provides authenticated sessions, role checks, and CSRF protection for writes. Administrator access is private.
- **H2** holds the seeded data in memory. **Supabase Storage** stores teacher-uploaded images. **Gemini** can draft flashcards from teacher notes, and teachers can also create cards by hand.

Reflash was a seventh-semester team project at IOE Pulchowk Campus. **Milan Gyawali** built most of the frontend with help from teammates and contributed to the backend and frontend–backend integration.

## Run the backend locally

Use Java 21 and the included Maven wrapper.

```sh
./mvnw verify
SPRING_PROFILES_ACTIVE=demo COOKIE_SECURE=false ./mvnw spring-boot:run
```

The demo API starts on port 8080. [Run the frontend](https://github.com/mee-lan/reflash-front#run-the-frontend-locally) for the interface. The `/api/public/health` endpoint checks access to the local H2 database.

The seeded demo runs without external credentials. Set `GEMINI_API_KEY` and `GEMINI_MODEL` for draft generation. Set `SUPABASE_URL`, `SUPABASE_SERVICE_KEY`, and `SUPABASE_BUCKET` for image uploads. Keep these values on the server. See the [original deployment notes](DEPLOYMENT.md) for the Docker setup and smoke tests.
