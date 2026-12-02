# Starter — Week 12 Monday: move the Task Manager to Spring AI

Already done for you (read it, don't type it):
- `api/pom.xml` is on Spring Boot 4.2 with the Spring AI BOM and `spring-ai-starter-model-anthropic`
- Boot 4 test changes (`@MockitoBean`, new `AutoConfigureMockMvc` package), Jackson 3 in `SuggestionService`
- `SpringAiClient`: error translation, streaming and the `toAnswer` mapping

You write (search for `>> TODO`):

| TODO | File | What |
|---|---|---|
| 1 | `application.properties` | the `spring.ai.anthropic.*` properties |
| 2 | `ai/SpringAiClient.java` | `prompt()`: system + user + maxTokens |
| 3 | `ai/SpringAiClient.java` | `complete()`: `.call().chatResponse()` |
| 4 | `ai/AiConfig.java` | create the `SpringAiClient` from the `ChatClient.Builder` |

Done when `cd api && mvn test` is green (start with `SpringAiClientTest`) and the
React app's "Suggest subtasks" and "Improve" buttons work with your key.
