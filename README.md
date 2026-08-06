# AI Chat Web App

A small full-stack chatbot for the coding challenge. The frontend is React/Vite, and the backend is Java 25 with Spring Boot. The Spring Boot app exposes `POST /api/chat`, forwards requests to an OpenAI-compatible chat completions endpoint, and serves the compiled React app from the same container.

## Requirements

- Java 25
- Maven 3.9+
- Node.js 24+
- Docker, for container builds

## Environment Variables

| Name | Required | Default | Description |
| --- | --- | --- | --- |
| `OPENAI_API_KEY` | Yes, unless `CHAT_MOCK=true` | empty | API key sent as a bearer token to the chat provider. |
| `OPENAI_BASE_URL` | No | `https://api.openai.com/v1` | Base URL for an OpenAI-compatible API. Do not include `/chat/completions`. |
| `OPENAI_MODEL` | No | `gpt-4o-mini` | Model name sent in the chat completions request. |
| `OPENAI_TIMEOUT_SECONDS` | No | `30` | Upstream request timeout. |
| `CHAT_MOCK` | No | `false` | When `true`, returns a deterministic mock response without calling a provider. |
| `PORT` | No | `8080` | Spring Boot server port. |

## Local Development

Run the frontend and backend separately:

```bash
cd frontend
npm install
npm run dev
```

In another terminal:

```bash
export OPENAI_API_KEY=your_key_here
mvn spring-boot:run
```

Open `http://localhost:5173`. Vite proxies `/api` requests to `http://localhost:8080`.

To run without an API key:

```bash
CHAT_MOCK=true mvn spring-boot:run
```

## Production Build

Build the React app into Spring Boot static resources, then package the backend:

```bash
cd frontend
npm ci
npm run build
cd ..
mvn package
java -jar target/ai-chat-0.1.0.jar
```

Open `http://localhost:8080`.

## Docker

Build and run the whole app in one container:

```bash
docker build -t ai-chat:latest .
docker run --rm -p 8080:8080 \
  -e OPENAI_API_KEY=your_key_here \
  -e OPENAI_MODEL=gpt-4o-mini \
  ai-chat:latest
```

Mock mode:

```bash
docker run --rm -p 8080:8080 -e CHAT_MOCK=true ai-chat:latest
```

## OpenAI-Compatible Endpoints

Set `OPENAI_BASE_URL` to the provider root that exposes `/chat/completions`.

For LM Studio, start its local server and run:

```bash
OPENAI_BASE_URL=http://localhost:1234/v1 \
OPENAI_API_KEY=lm-studio \
OPENAI_MODEL=local-model \
mvn spring-boot:run
```

## API

`POST /api/chat`

```json
{
  "prompt": "Explain server-sent events in one paragraph.",
  "history": [
    { "role": "user", "content": "Hi" },
    { "role": "assistant", "content": "Hello!" }
  ]
}
```

Response:

```json
{
  "message": "Server-sent events are...",
  "model": "gpt-4o-mini"
}
```

Errors return JSON with `message`, `status`, `details`, and `timestamp`.

## CI/CD

The GitHub Actions workflow builds the React frontend, runs the Maven package step, and builds a Docker image. On pushes to `main` and version tags it publishes to GitHub Container Registry with intentional tags:

- `latest` for the default branch
- `sha-<commit>` for commit builds
- Git tag names for `v*` releases

## Assumptions and Trade-offs

- The app is intentionally single-container for simple review and local execution.
- Chat history is sent from the browser and capped by backend validation rather than persisted.
- Mock mode exists so reviewers can verify the UI and API shape without using paid credentials.
- The OpenAI-compatible integration targets `/chat/completions`, which works for OpenAI and local tools such as LM Studio.
