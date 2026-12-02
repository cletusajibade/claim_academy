# Starter — Week 12 Thursday: RAG over the team handbook

Already done for you (read it, don't type it):
- The handbook pages in `api/src/main/resources/handbook/` and the `app.help.*` properties
- `spring-ai-starter-model-transformers` (local embeddings) and `spring-ai-rag` in `pom.xml`
- `HandbookConfig` (the `SimpleVectorStore` bean), `HelpController`, the `HelpPanel` UI
- Tests: `FakeEmbeddingModel`, `HelpServiceTest`, `HelpEndpointTest`

You write (search for `>> TODO`):

| TODO | File | What |
|---|---|---|
| A | `help/HandbookLoader.java` | ingestion: read → split → `store.add` |
| B | `help/HelpService.java` | the `RetrievalAugmentationAdvisor` (retriever + augmenter) |
| C | `help/HelpService.java` | `sourcesOf`: which files did the answer come from? |

Done when `cd api && mvn test` is green, and in the app "How many vacation days do I get?"
answers with the `vacation-policy.md` badge while "What is the wifi password?" says it can't answer.
