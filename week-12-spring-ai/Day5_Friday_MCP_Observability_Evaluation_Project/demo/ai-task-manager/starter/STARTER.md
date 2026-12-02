# Starter — Week 12 Friday: MCP server, observability, evaluation

Already done for you (read it, don't type it):
- `spring-ai-starter-mcp-server-webmvc` and `spring-boot-starter-actuator` in `pom.xml`
- `.mcp.json` (Claude Code finds the server when you run `claude` in this folder)
- `HelpService.answerWithContext(...)`: the answer plus the chunks it used
- `McpToolsExposedTest` and `HandbookEvaluationIT` (except the judge call)

You write (search for `>> TODO`):

| TODO | File | What |
|---|---|---|
| A | `mcp/McpConfig.java` | publish `TaskTools` as a `ToolCallbackProvider` bean |
| B | `application.properties` | `spring.ai.mcp.server.*` |
| C | `application.properties` | expose `health,metrics` |
| D | `test/.../help/HandbookEvaluationIT.java` | the `RelevancyEvaluator` call |

Done when `mvn test` is green, `claude` → `/mcp` shows `task-manager` connected with 4 tools,
`/actuator/metrics/gen_ai.client.token.usage` has numbers, and
`mvn test -Dtest=HandbookEvaluationIT` passes with your key.
