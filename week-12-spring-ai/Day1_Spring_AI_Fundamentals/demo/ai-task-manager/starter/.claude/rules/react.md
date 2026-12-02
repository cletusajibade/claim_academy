---
paths:
  - "web/src/**/*.tsx"
  - "web/src/**/*.ts"
---
- Call the backend only through the functions in `web/src/api/`. Never use `fetch` to an AI provider.
- Show AI output as plain text. Never use `dangerouslySetInnerHTML` with AI output.
- Every AI button needs loading, error and result states, like `SuggestionPanel.tsx`.
