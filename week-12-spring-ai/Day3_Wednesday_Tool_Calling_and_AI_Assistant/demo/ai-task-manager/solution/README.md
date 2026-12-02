# AI Task Manager — Week 12, Wednesday (tools + an assistant with memory)

Tuesday's app plus a chat **assistant** that reads and changes tasks through **tools**,
remembers the conversation in the **database**, and never sees personal data.

```
POST /api/assistant {sessionId, message}
  → AssistantService → shared ChatClient (mutate)
      AiErrorAdvisor → PiiRedactionAdvisor → Session memory (JDBC) → tool loop → UsageAdvisor → Claude
                                                                       ↕
                                                     TaskTools: listTasks, createTask, completeTask, today
```

| What's new | Where |
|---|---|
| `@Tool` methods on top of `TaskService` (no delete, no edit: least privilege) | `assistant/TaskTools.java` |
| The assistant: system prompt file, tools, PII advisor, session memory with compaction | `assistant/AssistantService.java`, `prompts/assistant-system.st` |
| `POST /api/assistant`, `DELETE /api/assistant/{sessionId}` | `assistant/AssistantController.java` |
| Redact personal data before the model AND the memory see it | `ai/advisor/PiiRedactionAdvisor.java` |
| Conversations stored in H2 (tables `AI_SESSION*`) | `spring-ai-starter-model-session-jdbc` in `pom.xml` |
| Chat UI that reloads the task list after each answer | `web/src/components/AssistantPanel.tsx` |
| Tests: tools called directly; the fake model can ASK for a tool | `TaskToolsTest`, `AssistantEndpointTest`, `support/FakeChatModel.callTool` |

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
