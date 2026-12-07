# embeddings-playground (Week 12, Day 4)

See embeddings with your own eyes before building RAG. **No API key needed**: only a small
embedding model that runs inside the app (downloaded once, about 90 MB).

| Endpoint | Idea |
|---|---|
| `GET /api/embed?text=` | text → a vector of 384 numbers (we show the first 8) |
| `GET /api/similarity?a=&b=` | cosine similarity of two texts (`Similarity.java`, written by hand) |
| `GET /api/search?q=&topK=&threshold=` | `SimpleVectorStore` search over 12 sentences |

Run `mvn spring-boot:run`, then try `requests.http` from top to bottom.
Scores depend on the model: use them to compare, not as absolute truth.
