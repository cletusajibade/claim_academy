# Starter — Week 12 Tuesday: structured output, prompt templates, advisors

Already done for you (read it, don't type it):
- Prompt templates in `api/src/main/resources/prompts/` (`suggest-system.st`, `suggest-user.st`)
- `AiErrorAdvisor.translate(...)`, `UsageAdvisor.adviseStream(...)` and `UsageAdvisor.record(...)`
- `UsageTracker.record(in, out)`, the smaller `SpringAiClient`, `SuggestionService.validate(...)`
- Tests: `FakeChatModel` + `FakeAiConfig` (fake the model, run everything else for real)

You write (search for `>> TODO`):

| TODO | File | What |
|---|---|---|
| 1 | `ai/advisor/AiErrorAdvisor.java` | `adviseCall`: try `chain.nextCall`, catch and `translate` |
| 2 | `ai/advisor/UsageAdvisor.java` | `adviseCall`: call, `record`, return |
| 3 | `ai/AiConfig.java` | the shared `ChatClient` with the three default advisors |
| 4 | `suggest/SuggestionService.java` | templates + `.entity(SubtaskList.class)` |

Done when `cd api && mvn test` is green, the "Suggest subtasks" button works, and
`GET /api/ai/usage` counts your calls. Set `logging.level.org.springframework.ai.chat.client.advisor=DEBUG`
to watch the prompt Spring AI really sends (look for the JSON schema it added).
