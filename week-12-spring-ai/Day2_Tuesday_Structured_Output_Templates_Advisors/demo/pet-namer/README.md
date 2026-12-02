# Pet Namer, part 2 (Week 12, Tuesday)

Monday's Spring AI Pet Namer (`day1/pet-namer/solution`) plus:

| File | Idea |
|---|---|
| `NameService.java` | `.entity(NameResponse.class)`: structured output, the hand-written JSON parsing is gone |
| `prompts/pet-namer-system.st`, `prompts/pet-names.st` | prompts in files, `{count}` and `{description}` parameters |
| `TokenLoggerAdvisor.java` | our own advisor: time and tokens of every call |
| `ChatController.java`, `MemoryConfig.java` | session memory: follow-up questions ("make them start with B") |

Run: `cd api && mvn spring-boot:run`, then `requests.http` (the last three requests show memory).
The React app from Monday still works unchanged.
