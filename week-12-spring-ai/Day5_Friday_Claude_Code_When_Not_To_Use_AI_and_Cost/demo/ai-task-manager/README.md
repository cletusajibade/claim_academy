# AI Task Manager — Week 10, Friday (cost)

Thursday's app plus cost control:

```
Services → CachingAiClient → UsageTrackingAiClient → AnthropicAiClient → Claude
           (same request?      (counts calls and       (the only SDK code)
            answer from memory)  tokens)
```

| Feature | Where |
|---|---|
| Layers wired together | `ai/AiConfig` |
| Usage + estimated cost, `GET /api/ai/usage` | `ai/UsageTracker`, `ai/AiUsageController`, `web/src/components/UsageBar.tsx` |
| App-level response cache (LRU, 30-minute TTL) | `ai/CachingAiClient` |
| Count tokens before sending, `POST /api/ai/count-tokens` | `AnthropicAiClient.countInputTokens` (exact), `AiClient.countInputTokens` (rough: chars / 4) |
| Prices per million tokens | `application.properties` → `app.ai.price.*` (check the current pricing page) |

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
