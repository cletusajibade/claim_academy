# pet-shelter-mcp (Week 12, Day 5: MCP server + observability)

Wednesday's pet shelter, plus:

| File | Idea |
|---|---|
| `ShelterMcpTools.java` | `@McpTool` / `@McpToolParam`: read-only tools for OTHER AI apps |
| `application.properties` | `spring.ai.mcp.server.*` (endpoint `/mcp`), Actuator metrics |
| `pom.xml` | `spring-ai-starter-mcp-server-webmvc`, `spring-boot-starter-actuator` |

## Try it with Claude Code
```bash
mvn spring-boot:run                                   # terminal 1
claude mcp add --transport http pet-shelter http://localhost:8080/mcp   # terminal 2
claude
> /mcp                                                # pet-shelter: connected, 3 tools
> which dogs can I adopt at the pet shelter, and when are you open?
```
Claude Code asks before it runs each tool the first time. Remove it later with `claude mcp remove pet-shelter`.

## Metrics
After a few calls to `/api/shelter/chat`, open `/actuator/metrics/gen_ai.client.token.usage`.
