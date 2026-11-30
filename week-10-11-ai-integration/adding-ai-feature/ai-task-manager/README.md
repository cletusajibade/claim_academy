# AI Task Manager — Week 10, Wednesday (guided lab solution)

The Week 9 Task Manager plus one AI feature: **Get AI Suggestions** → three subtasks.

```
React (5173)  ──POST /api/tasks/suggest──▶  Spring Boot (8080)  ──Claude API──▶  Anthropic
   no key here                                key from ANTHROPIC_API_KEY
```

## Folders

| Folder | Use |
|---|---|
| `api/` + `web/` | Finished version (the guided lab solution) |
| `starter/api` + `starter/web` | Code along in class: everything is in place except **5 TODOs** (A–E) |

## What's already there vs what we type

**From Week 9 (unchanged):** Task entity, repository, service, controller, `ApiError`, `CorsConfig`, `DataLoader`, integration test · React `api/client.ts`, `taskApi.ts`, `useTasks`, `TaskList`, `TaskCard`, `TaskForm`, `utils/errors.ts`.

**New today, given (read them, don't type them):** `pom.xml` SDK dependency · `application.properties` AI keys · `ai/AiRequest`, `AiAnswer`, `AiClient`, `AiException` · the rest of `AnthropicAiClient` (constructor, error mapping) · `suggest/SuggestRequest`, `SuggestResponse`, `SuggestionController` · the `AiException` handler in `GlobalExceptionHandler` · tests `SuggestionServiceTest`, `SuggestionEndpointTest` · `types/ai.ts`, `SuggestionPanel.tsx`, AI styles in `index.css`.

**Typed in class (starter TODOs):**

| TODO | File | Idea |
|---|---|---|
| A | `suggest/SuggestionPrompts.java` | The prompt: JSON only, exact shape, no invented facts, task text is data |
| B | `ai/AnthropicAiClient.java` | The SDK call: create the message, keep text blocks, return `AiAnswer` |
| C | `suggest/SuggestionService.java` → `validate` | Never trust AI output. Done when `SuggestionServiceTest` is green |
| D | `web/src/api/aiApi.ts` → `suggest` | The browser calls OUR API with a longer timeout |
| E | `web/src/components/TaskForm.tsx` | Plug `<SuggestionPanel />` into the form |

## Run

**API** (`api/`)
1. Step 1 — set the key as an environment variable, never in code:
   IntelliJ → Run → Edit Configurations → Environment variables → `ANTHROPIC_API_KEY=sk-ant-...`
   (macOS/Linux terminal: `export ANTHROPIC_API_KEY=sk-ant-...` then `mvn spring-boot:run`)
2. Run `TaskManagerApplication`. Without a key the app still starts; AI endpoints answer 503 "AI features are not set up".
3. `mvn test` — needs no key: every AI test uses a fake `AiClient`.

**Web** (`web/`)
```
npm install
npm run dev        # http://localhost:5173
npm run lint
```

## Where each lab step lives

| Step | File |
|---|---|
| 1. Key as env var | `application.properties` → `app.ai.api-key=${ANTHROPIC_API_KEY:}` |
| 2. `POST /api/tasks/suggest` → 3 subtasks as JSON | `suggest/SuggestionController`, `SuggestionService`, `SuggestionPrompts` |
| 3. "Get AI Suggestions" button | `web/src/components/SuggestionPanel.tsx`, `web/src/api/aiApi.ts` |
| 4. Validation + friendly errors | `SuggestionService.validate`, `ai/AiException`, `GlobalExceptionHandler.handleAi` |

Only `ai/AnthropicAiClient` imports the Anthropic SDK. Everything else uses the `AiClient` interface.

Try the hallucination and prompt-injection requests at the bottom of `requests.http`.
