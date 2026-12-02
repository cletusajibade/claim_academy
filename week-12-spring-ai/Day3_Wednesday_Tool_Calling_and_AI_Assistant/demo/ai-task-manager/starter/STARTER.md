# Starter — Week 12 Wednesday: tools + an assistant with memory

Already done for you (read it, don't type it):
- `spring-ai-starter-model-session-jdbc` in `pom.xml` (conversations stored in H2)
- `TaskTools`: `listTasks`, `completeTask`, `today` (the pattern for TODO A), `TaskInfo`, date parsing
- `AssistantController` (`POST /api/assistant`, `DELETE /api/assistant/{sessionId}`), the system prompt file
- `FakeChatModel.callTool(...)` so tests can play a model that asks for a tool
- The chat UI in `AssistantPanel.tsx` (except the call)

You write (search for `>> TODO`):

| TODO | File | What |
|---|---|---|
| A | `assistant/TaskTools.java` | the `createTask` tool: `@Tool`, `@ToolParam`, argument checks |
| B | `assistant/AssistantService.java` | `mutate()` the shared client: system, tools, PII advisor, session advisors |
| C | `assistant/AssistantService.java` | `.advisors(SessionAdvisors.session(sessionId))` on each request |
| D | `ai/advisor/PiiRedactionAdvisor.java` | `before(...)`: clean the user message |
| E | `web/src/components/AssistantPanel.tsx` | call the API, show the reply, reload the tasks |

Done when `cd api && mvn test` is green (`TaskToolsTest`, `AssistantEndpointTest`) and, in the
app, "Add a task to renew my passport" really creates the task.
