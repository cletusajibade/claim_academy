# AI Task Manager

Spring Boot 3.3 API in `api/` (Java 17, Maven). React 19 + TypeScript + Vite in `web/`.

## Commands
- API tests: `cd api && mvn test` (no API key needed: AI tests use a fake AiClient)
- Run one test class: `cd api && mvn test -Dtest=SuggestionServiceTest`
- Run the API: `cd api && mvn spring-boot:run` (needs ANTHROPIC_API_KEY in the environment)
- Web: `cd web && npm run lint` and `npm run build` must pass; `npm run dev` serves on port 5173

## Rules that aren't obvious from the code
- Never call the Anthropic API from `web/`. All AI calls go through `api/.../ai/AiClient`.
- Only `ai/AnthropicAiClient` may import `com.anthropic.*`.
- Every AI answer is validated in a service before it is returned (see `SuggestionService.validate`). AI failures throw `AiException`.
- New request bodies are records with `@Valid`; errors go through `GlobalExceptionHandler` as `ApiError`.
- Tests fake the model with a lambda `AiClient`. Never call the real API from a test.

## Gotchas
- Claude API version 2026-10-21 rejects `temperature`, `top_p` and `top_k` (HTTP 400). Don't add them.
- React lint (react-hooks v7) rejects calling setState synchronously inside `useEffect`. Follow the pattern in `web/src/hooks/useTasks.ts`.
