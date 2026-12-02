# AI Task Manager — Week 12, Tuesday (structured output, templates, advisors)

Monday's Spring AI app, now using what Spring AI adds on top of "send text, get text":

```
SuggestionService ──────────────────────────────┐
ImproveService → CachingAiClient → SpringAiClient ┴→ shared ChatClient
                                                    → AiErrorAdvisor → SimpleLoggerAdvisor → UsageAdvisor → Claude
```

| What changed | Where |
|---|---|
| Structured output: `.entity(SubtaskList.class)` replaces the hand-written JSON parsing | `suggest/SuggestionService.java` |
| Prompts are template files with `{count}`, `{title}`, `{description}` | `src/main/resources/prompts/*.st` |
| One shared `ChatClient` bean with default advisors | `ai/AiConfig.java` |
| SDK errors → `AiException` for every call | `ai/advisor/AiErrorAdvisor.java` (was `SpringAiClient.translateErrors`) |
| Token usage recorded for every call | `ai/advisor/UsageAdvisor.java` (was the `UsageTrackingAiClient` decorator, deleted) |
| Prompt/answer logging | `SimpleLoggerAdvisor` + `logging.level.org.springframework.ai.chat.client.advisor=DEBUG` |
| Tests fake the MODEL, not our interface | `test/.../support/FakeChatModel.java`, `FakeAiConfig.java` |

Note: suggestions now call `ChatClient` directly, so they skip `CachingAiClient`
(homework stretch: cache them with Spring's `@Cacheable`).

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
