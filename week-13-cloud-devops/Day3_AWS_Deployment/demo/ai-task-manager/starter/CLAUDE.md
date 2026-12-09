# AI Task Manager

Spring Boot 4.2 + Spring AI 2.1 API in `api/` (Java 17, Maven). React 19 + TypeScript + Vite in `web/`.

## Commands
- API tests: `cd api && mvn test` (no API key needed: AI tests use a fake AiClient or a fake ChatModel)
- Evaluation with the real model (costs tokens, only when asked): `cd api && mvn test -Dtest=HandbookEvaluationIT`
- Run one test class: `cd api && mvn test -Dtest=SuggestionServiceTest`
- Run the API: `cd api && mvn spring-boot:run` (needs ANTHROPIC_API_KEY; the first start downloads the local embedding model)
- Web: `cd web && npm run lint` and `npm run build` must pass; `npm run dev` serves on port 5173
- Whole app in Docker: `docker compose up --build` (http://localhost:3000; reads ANTHROPIC_API_KEY from the shell or `.env`)

## Rules that aren't obvious from the code
- Never call the Anthropic API from `web/`. All AI calls go through the backend.
- Claude is configured with `spring.ai.anthropic.*` properties. Don't add the `anthropic-java` dependency: Spring AI already brings its own SDK version.
- Use the shared `ChatClient` bean from `ai/AiConfig` (it has the error, logging and usage advisors). Don't build a second ChatClient from `ChatClient.Builder` without those advisors.
- Prompts live in `src/main/resources/prompts/*.st`. Put user text in template PARAMETERS, never concatenate it into the template. No literal `{` `}` in a template that has parameters.
- Prefer `.entity(SomeRecord.class)` over parsing JSON by hand, then validate the content.
- Every AI answer is validated in a service before it is returned. AI failures throw `AiException`.
- New request bodies are records with `@Valid`; errors go through `GlobalExceptionHandler` as `ApiError`.
- Tools (`@Tool`) only call services, check every argument themselves, and never delete data. Adding a tool that changes or deletes data needs a human decision first.
- The assistant's memory is per `sessionId`; always pass `SessionAdvisors.session(id)` on the request.
- `/mcp` serves `TaskTools` to MCP clients. Anything added to `TaskTools` becomes available to every connected AI app: same review rule as for the assistant.
- Handbook answers must come from the retrieved chunks (RAG) and return their sources. Don't let the model answer handbook questions from its own knowledge.
- Never call the real API from a test: unit tests use `FakeChatModel`, Spring tests `@Import(FakeAiConfig.class)` (fake chat AND embedding model; `src/test/resources/config/application.properties` turns the real ones off).

## Gotchas
- Production = `deploy/` (EC2 + RDS, Caddy for HTTPS) and the `deploy` job in `pipeline.yml`. Never commit `.env` or `.pem` files; server secrets live only in `/opt/taskmanager/.env`. Never expose `/mcp` or `/actuator/metrics` publicly.
- CI is `.github/workflows/pipeline.yml`: `mvn -B verify` (api) and `npm ci`, `npm run lint`, `npm run build` (web) must pass before anything is built or deployed. Never add a step that needs ANTHROPIC_API_KEY to the test jobs.
- Docker/AWS run the `prod` profile (`application-prod.properties`): PostgreSQL, settings from environment variables. Never put a secret in a properties file, a Dockerfile or `compose.yaml`.
- In the containers the React app calls `/api` on its own address; nginx (`web/nginx.conf`) forwards it to the `api` service.
- Spring Boot 4: Jackson 3 (`tools.jackson.*`, but annotations stay `com.fasterxml.jackson.annotation`), `@MockitoBean` instead of `@MockBean`, test annotations in `org.springframework.boot.webmvc.test.autoconfigure`.
- Claude rejects `temperature`, `top_p` and `top_k`. Don't set them.
- React lint (react-hooks v7) rejects calling setState synchronously inside `useEffect`. Follow the pattern in `web/src/hooks/useTasks.ts`.
