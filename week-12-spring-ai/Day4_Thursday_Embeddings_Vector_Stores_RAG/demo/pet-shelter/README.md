# pet-shelter (Week 12, Days 3 and 4)

Day 3: a shelter chat assistant with **tools** (`ShelterTools`, `ShelterController`).
Day 4: questions answered from the shelter's **documents** with RAG.

| File | Idea |
|---|---|
| `ShelterTools.java` | `@Tool` + `@ToolParam`, a read tool, an action tool, `ToolContext`, `returnDirect` |
| `src/main/resources/docs/*.md` | the knowledge the model does NOT have: our policies |
| `RagConfig.java` | ingestion: `TextReader` → `TokenTextSplitter` → local embeddings → `SimpleVectorStore` (saved to a file) |
| `AskController.java` | `GET /api/shelter/search` (retrieval only) and `POST /api/shelter/ask` (`QuestionAnswerAdvisor` + sources) |

Run with `ANTHROPIC_API_KEY` set, then use `requests.http`.
The first start downloads the local embedding model (about 90 MB) into `~/.spring-ai/onnx-cache`.
Changed a document? Delete `target/shelter-vectors.json` so it is embedded again.
