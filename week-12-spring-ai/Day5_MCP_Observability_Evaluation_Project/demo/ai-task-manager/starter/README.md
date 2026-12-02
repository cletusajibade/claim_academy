# AI Task Manager — Week 12, Day 5 (MCP, observability, evaluation): the finished week

Everything from the week, plus the app's tools published as an **MCP server**, **metrics** for every
model call, and an **evaluation** test that uses the real model as a judge.

```
                   ┌─ React app: suggest · improve (stream) · assistant (tools + memory) · handbook (RAG)
Spring Boot API ───┼─ /api/...   shared ChatClient: errors · PII · logging · usage advisors → Claude
                   ├─ /mcp       TaskTools for Claude Code, Claude Desktop, IDE agents
                   └─ /actuator  health + gen_ai.* metrics (Micrometer)
```

| What's new on Day 5 | Where |
|---|---|
| `TaskTools` published over MCP (`ToolCallbackProvider` bean) | `mcp/McpConfig.java`, `spring.ai.mcp.server.*` |
| Claude Code in this repo connects automatically | `.mcp.json` |
| Metrics: `gen_ai.client.operation`, `gen_ai.client.token.usage` | `spring-boot-starter-actuator`, `management.*` |
| LLM-as-a-judge evaluation, real model, run on demand | `test/.../help/HandbookEvaluationIT.java` |
| What MCP clients can do, as a test | `test/.../mcp/McpToolsExposedTest.java` |

## Week 12 at a glance

| Day | Spring AI feature | In this app |
|---|---|---|
| Day 1 | ChatClient, Boot 4 + Spring AI setup | `SpringAiClient` replaces the SDK code |
| Day 2 | Structured output, prompt templates, advisors | `.entity(...)`, `prompts/*.st`, `AiErrorAdvisor`, `UsageAdvisor` |
| Day 3 | Tool calling, session memory | `TaskTools`, `AssistantService`, `PiiRedactionAdvisor` |
| Day 4 | Embeddings, vector store, RAG | `HandbookLoader`, `HelpService` |
| Day 5 | MCP server, observability, evaluation | `McpConfig`, Actuator, `HandbookEvaluationIT` |

## Run
```bash
cd api && mvn spring-boot:run          # ANTHROPIC_API_KEY set; first start downloads the embedding model
cd web && npm install && npm run dev   # http://localhost:5173
claude                                 # in this folder: approve the task-manager MCP server, then /mcp
ANTHROPIC_API_KEY=... mvn test -Dtest=HandbookEvaluationIT   # evaluation (costs a few cents)
```

`mvn test` needs no key and downloads nothing.

## Claude Code setup in this repo

| File | What it does |
|---|---|
| `CLAUDE.md` | Commands and rules Claude can't work out from the code. Loaded in every session. |
| `.claude/settings.json` | Permissions: pre-approves the test/lint commands, asks before `git push`, never reads `.env` files. |
| `.claude/rules/react.md` | Extra rules that load only when Claude works on `web/src` files. |
| `.claude/skills/new-ai-feature/SKILL.md` | The team's procedure for a new AI feature. Run it with `/new-ai-feature <description>`. |
| `.claude/agents/reviewer.md` | A read-only reviewer subagent that checks AI safety rules. |
| `.mcp.json` | Project MCP server: Claude Code can use the running app's task tools. |

Personal settings go in `CLAUDE.local.md` and `.claude/settings.local.json` (both git-ignored).
