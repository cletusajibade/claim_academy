---
name: new-ai-feature
description: Add a new AI-powered endpoint to the Task Manager the team's way (prompt, AiClient call, validation, error handling, tests, React button). Use when the user asks to add an AI feature.
argument-hint: "[what the feature should do]"
---
Add this AI feature: $ARGUMENTS

Follow the existing "suggest" feature as the pattern (`api/.../suggest/` and `web/src/components/SuggestionPanel.tsx`):

1. Write the prompt as a text block in its own `*Prompts.java` class: JSON only, exact shape, no invented facts, user text inside tags and treated as data.
2. Add request/response records with `@Valid` limits, so blank or too-long input never reaches Claude.
3. Call the model only through `AiClient`. Validate the answer in the service (cut off, empty, not JSON, wrong shape, too long) and throw `AiException.badOutput(...)` on failure.
4. Add unit tests with a lambda `AiClient`: one valid answer and at least three bad ones.
5. Add the React piece with loading, error and result states. The user must choose before anything is saved.
6. Run `cd api && mvn test` and `cd web && npm run lint && npm run build`. Show me the output before you say you're done.
