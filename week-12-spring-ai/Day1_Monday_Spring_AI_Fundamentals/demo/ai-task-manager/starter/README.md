# AI Task Manager — Week 12, Monday (on Spring AI)

Week 11's finished app, moved to **Spring Boot 4.2 + Spring AI 2.1**. Nothing changes for the user.

```
Services → CachingAiClient → UsageTrackingAiClient → SpringAiClient → ChatClient → Claude
           (same request?      (counts calls and       (NEW: replaces    (Spring AI)
            answer from memory)  tokens)                AnthropicAiClient)
```

| What changed | Where |
|---|---|
| Boot 3.3 → 4.2, Spring AI BOM, `spring-ai-starter-model-anthropic` instead of `anthropic-java` | `api/pom.xml` |
| `app.ai.api-key/model/timeout` → `spring.ai.anthropic.*` | `application.properties` |
| `AnthropicAiClient` (SDK code) → `SpringAiClient` (ChatClient) | `ai/SpringAiClient.java`, `ai/AiConfig.java` |
| Count tokens is now the rough estimate (chars / 4): Spring AI has no count call | `AiClient.countInputTokens` |
| Jackson 3: `JsonMapper` from `tools.jackson` | `suggest/SuggestionService.java` |
| Tests: `@MockitoBean`, new `AutoConfigureMockMvc` package, fake `ChatModel` test | `api/src/test/...` |
| H2 console needs its own module in Boot 4 | `spring-boot-h2console` in `pom.xml` |

Untouched: entities, controllers, prompts, validation, safety (PII, rate limit), caching, usage, the whole React app.

`mvn test` needs no key.

## Claude Code setup in this repo

| File | What it does |
|---|---|
| `CLAUDE.md` | Commands and rules Claude can't work out from the code. Loaded in every session. |
| `.claude/settings.json` | Permissions: pre-approves the test/lint commands, asks before `git push`, never reads `.env` files. |
| `.claude/rules/react.md` | Extra rules that load only when Claude works on `web/src` files. |
| `.claude/skills/new-ai-feature/SKILL.md` | The team's procedure for a new AI feature. Run it with `/new-ai-feature <description>`. |
| `.claude/agents/reviewer.md` | A read-only reviewer subagent that checks AI safety rules. |

Personal settings go in `CLAUDE.local.md` and `.claude/settings.local.json` (both git-ignored).
