# AI Task Manager — Week 12, Thursday (RAG: ask the team handbook)

Wednesday's app plus questions answered from **our own documents** (the team handbook),
with the sources shown so the user can check.

```
startup:  handbook/*.md → TextReader → TokenTextSplitter → EmbeddingModel (local) → VectorStore
question: POST /api/help → PII advisor → RetrievalAugmentationAdvisor (find chunks, add to prompt) → Claude
          ← {answer, sources: ["vacation-policy.md"]}
```

| What's new | Where |
|---|---|
| The knowledge: 4 short handbook pages | `src/main/resources/handbook/*.md` |
| Vector store bean (`SimpleVectorStore`, in memory) | `help/HandbookConfig.java` |
| Ingestion at startup: read → split → embed → store | `help/HandbookLoader.java` |
| RAG: retriever + "say you can't answer" when nothing matches + sources | `help/HelpService.java` |
| `POST /api/help` | `help/HelpController.java` |
| Local embedding model (no key, no cost) and `spring-ai-rag` | `pom.xml`, `application.properties` (`app.help.*`) |
| "Ask the team handbook" panel with source badges | `web/src/components/HelpPanel.tsx` |
| Tests: `FakeEmbeddingModel`; test-only properties turn the real models off | `test/.../support/`, `src/test/resources/config/application.properties` |

The first start downloads the embedding model (about 90 MB) once, into `~/.spring-ai/onnx-cache`.
`mvn test` needs no key and downloads nothing.

## Claude Code setup in this repo

| File | What it does |
|---|---|
| `CLAUDE.md` | Commands and rules Claude can't work out from the code. Loaded in every session. |
| `.claude/settings.json` | Permissions: pre-approves the test/lint commands, asks before `git push`, never reads `.env` files. |
| `.claude/rules/react.md` | Extra rules that load only when Claude works on `web/src` files. |
| `.claude/skills/new-ai-feature/SKILL.md` | The team's procedure for a new AI feature. Run it with `/new-ai-feature <description>`. |
| `.claude/agents/reviewer.md` | A read-only reviewer subagent that checks AI safety rules. |

Personal settings go in `CLAUDE.local.md` and `.claude/settings.local.json` (both git-ignored).
