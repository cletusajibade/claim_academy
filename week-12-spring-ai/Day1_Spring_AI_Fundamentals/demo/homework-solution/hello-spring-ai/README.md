# hello-spring-ai (Week 12, Day 1)

The smallest Spring AI app: Spring Boot 4.2 + Spring AI 2.1 + Claude.

## Run
1. Set the key in your environment (never in a file you commit):
   - macOS/Linux: `export ANTHROPIC_API_KEY=sk-ant-...`
   - Windows PowerShell: `$env:ANTHROPIC_API_KEY="sk-ant-..."`
   - IntelliJ: Run > Edit Configurations > Environment variables
2. `mvn spring-boot:run` (or run `HelloSpringAiApplication` in IntelliJ)
3. Open `requests.http` and run the requests one by one.

## What each endpoint shows
| Endpoint | Idea |
|---|---|
| `/hello` | `prompt().user(..).call().content()` |
| `/joke` | system message + prompt template `{topic}` |
| `/stream` | `.stream().content()` returns `Flux<String>` |
| `/details` | `.chatResponse()`: model, tokens, finish reason; `.options(..)` per call |
| `/low-level` | `ChatModel` + `Prompt`: the layer under ChatClient |

How this was created: https://start.spring.io → Spring Boot 4.2, Java 17,
dependencies "Spring Web" and "Anthropic Claude".
