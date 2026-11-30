# AI Task Manager — Week 10, Wednesday (guided lab solution)

The Week 9 Task Manager plus one AI feature: **Get AI Suggestions** → three subtasks.

```
React (5173)  ──POST /api/tasks/suggest──▶  Spring Boot (8080)  ──Claude API──▶  Anthropic
   no key here                                key from ANTHROPIC_API_KEY
```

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
