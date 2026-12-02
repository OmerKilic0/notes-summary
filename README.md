# Notes Summary

A REST API for saving text notes and generating AI summaries for them. Users sign up, get a JWT, and post notes; each note is sent to a small Python service that summarizes it with the Hugging Face `t5-small` model.

## Features

- Sign up and log in with email and password; every request after that uses a JWT bearer token
- Two roles: `AGENT` users see only their own notes, `ADMIN` users see every note
- Each note moves through the statuses `QUEUED` → `PROCESSING` → `DONE` / `FAILED` as it is summarized
- Paginated note listing
- Optional `Idempotency-Key` header, so sending the same note twice does not create a duplicate

## Tech stack

| Part | Technology |
| --- | --- |
| API | Java 17, Spring Boot 3.5, Spring Security, Spring WebFlux `WebClient` |
| Auth | JWT (`jjwt` 0.11.5) |
| Database | MongoDB 6 |
| Summarizer | Python 3.10, Flask, Hugging Face Transformers (`t5-small`), PyTorch |
| Deployment | Docker, Docker Compose |

## Architecture

```
client ──► Spring Boot app (:8081) ──► MongoDB (:27018)
                     │
                     └──► summary-api (Flask, :5000)  POST /summarize
```

The summary service only reads the first 1,000 characters of a note.

## Running with Docker Compose

`docker-compose.yml` expects a local image named `summary-api`, so build that first:

```bash
docker build -t summary-api ./summary-api
docker compose up --build
```

The API is then at `http://localhost:8081`. The first summary request takes longer because the `t5-small` model is downloaded when the service starts.

> **Note:** The app's `Dockerfile` copies a `.mvn` folder that isn't in the repository, so the build fails at that step. Add the Maven wrapper folder (for example with `mvn wrapper:wrapper`) before building.

### Environment variables

| Variable | Purpose |
| --- | --- |
| `MONGO_URI` | MongoDB connection string |
| `JWT_SECRET` | Key used to sign tokens (at least 32 characters) |
| `SUMMARY_API_URL` | Summary service URL (the client currently uses `http://summary-api:5000` directly) |

## API

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/signup` | – | Create an account, returns `{ "token": "..." }` |
| `POST` | `/auth/login` | – | Log in, returns `{ "token": "..." }` |
| `POST` | `/notes` | Bearer | Create a note: `{ "rawText": "..." }` |
| `GET` | `/notes/{id}` | Bearer | Get one note and its summary |
| `GET` | `/notes?page=0&size=5` | Bearer | List notes (paginated) |

### Example

```bash
TOKEN=$(curl -s -X POST localhost:8081/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"secret"}' | jq -r .token)

curl -X POST localhost:8081/notes \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"rawText":"Long meeting notes go here..."}'
```

## Project structure

```
src/main/java/com/omer/notes/
├── config/        # Security config and JWT filter
├── controller/    # AuthController, NoteController
├── dto/           # Request and response objects
├── model/         # Note, User, Role, NoteStatus
├── repository/    # MongoDB repositories
└── service/       # JwtService, SummarizerService, UserService
summary-api/       # Flask summarization service
```
