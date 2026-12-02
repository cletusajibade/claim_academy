# Week 12 — Spring AI (Java track)

Each day folder has: Teaching Notes (.docx, instructor only), Slides, Lab and Homework (PDF), and `demo/` with the demo projects.
Every `ai-task-manager` demo has `starter/` (with `>> TODO` markers and a `STARTER.md` listing what is already there vs what the class types) and `solution/`.

| Day | Topic | Concept demo | Task Manager (builds on Week 11) |
|---|---|---|---|
| Day 1 | Spring AI fundamentals: setup, ChatClient, templates, streaming, metadata | `hello-spring-ai`, `pet-namer` (Week 11 app → Spring AI) | moves to Spring AI (`SpringAiClient`) |
| Day 2 | Structured output, prompt templates, advisors, session memory | `pet-namer` part 2 | `.entity()`, prompt files, error/usage advisors |
| Day 3 | Tool calling, an assistant with memory | `pet-shelter` | `TaskTools` + assistant (JDBC memory, PII advisor) + chat UI |
| Day 4 | Embeddings, vector stores, RAG | `pet-shelter` + documents | "Ask the team handbook" with sources |
| Day 5 | MCP server, observability, evaluation, weekly project + quiz | `pet-shelter-mcp` | MCP server for Claude Code, Actuator metrics, evaluation test |

Running the demos
- Set `ANTHROPIC_API_KEY` as an environment variable (IntelliJ run configuration). `mvn test` never needs a key.
- Days 4 and 5: the first start downloads a small local embedding model (about 90 MB) into `~/.spring-ai/onnx-cache`. Tests never download it.
- React: `npm install`, `npm run dev`, `npm run lint`.
- Versions: Java 17, Spring Boot 4.2.0, Spring AI 2.1.0 (BOM), model `claude-haiku-5-5`, React 19 + TypeScript + Vite.

The weekly quiz answer key is only in the Day 5 Teaching Notes.
