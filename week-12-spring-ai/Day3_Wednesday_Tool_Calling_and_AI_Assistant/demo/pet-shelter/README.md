# pet-shelter (Week 12, Day 3: tool calling)

A shelter chat assistant that can **look up** pets and **reserve** one, through `@Tool` methods.

| File | Idea |
|---|---|
| `ShelterTools.java` | `@Tool` + `@ToolParam`, a read tool, an action tool, `ToolContext`, `returnDirect` |
| `PlainTextResultConverter.java` | how a tool result is sent back (JSON by default) |
| `ShelterController.java` | `.defaultTools(tools)` and `.toolContext(Map.of("visitor", ...))` |
| `ShelterToolsTest.java` | tools are plain methods: unit-test them without a model |

Run with `ANTHROPIC_API_KEY` set, then use `requests.http`. The DEBUG log shows each tool call.

Thursday adds RAG to this project, Friday turns the read tools into an MCP server.
