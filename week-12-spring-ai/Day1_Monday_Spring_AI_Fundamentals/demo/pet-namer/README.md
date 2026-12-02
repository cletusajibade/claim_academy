# Pet Namer → Spring AI (Week 12, Monday)

`starter/` is Week 11's Pet Namer exactly as you left it (Spring Boot 3, Anthropic Java SDK).
`solution/` is the same app on Spring Boot 4.2 + Spring AI 2.1. The React app (`web/`) does not change.

| | Week 11 (`starter`) | Week 12 (`solution`) |
|---|---|---|
| Dependency | `com.anthropic:anthropic-java` | `spring-ai-starter-model-anthropic` + Spring AI BOM |
| Client setup | `AnthropicClient` `@Bean` in `AppConfig` | none: auto-configured from `spring.ai.anthropic.*` |
| The call | `MessageCreateParams` + join `TextBlock`s | `chatClient.prompt().user(..).call().content()` |
| JSON | `com.fasterxml...ObjectMapper` | Jackson 3: `tools.jackson...JsonMapper` |
| Tests | validation only | fake `ChatModel` lambda: the whole service runs |

Run: `cd solution/api && mvn spring-boot:run` (ANTHROPIC_API_KEY set), then `cd solution/web && npm install && npm run dev`.
