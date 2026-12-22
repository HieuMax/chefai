# ChefAI backend

Calls the AI provider and decides everything that costs money: daily credits, Premium and ad rewards.
Node 24+ runs the TypeScript directly, so there is no build step.

```bash
npm install
npm run demo     # demo mode
npm start        # production rules: needs an AI key and Firebase
npm run check    # type check
```

## API (`/api/v1`, `Authorization: Bearer <Firebase ID token>`)

| Endpoint | Purpose |
|---|---|
| `GET /usage` | Plan, remaining credits, reset time |
| `POST /recipes/generate` | Recipe from ingredients (1 credit) |
| `POST /ingredients/recognize` | Ingredients in a JPEG/PNG body (1 credit) |
| `POST /cooking-assistant/messages` | Assistant answer (1 credit) |
| `POST /subscriptions/verify` | Verify a Play purchase token |
| `POST /rewards/claims`, `GET /rewards/claims/:id` | Create and follow an ad reward |
| `GET /rewards/ssv` | AdMob's signed callback (no bearer token) |

Errors are `{ "error": { "code", "message" } }`.

## Rules

- A credit is reserved in a transaction before the AI call and refunded if the call fails, so parallel
  requests cannot exceed the limit.
- Free: 5 credits a day. Premium: 100 (fair use). An ad adds 2, at most 3 ads a day. Reset at 00:00 UTC.
- A purchase token belongs to one account. A reward is granted once per claim.
- AI output is requested as JSON for a schema and validated before it reaches the app.

## Configuration

See [.env.example](.env.example).

- **AI:** `GEMINI_API_KEY` or `ANTHROPIC_API_KEY`; optional `AI_PROVIDER` and `AI_MODEL`.
- **Firebase:** `FIREBASE_PROJECT_ID` verifies ID tokens.
- **Storage:** `GOOGLE_APPLICATION_CREDENTIALS` (service account) stores usage in Firestore. Without it usage is
  in memory and resets when the server restarts.
- **`DEMO_MODE=true`** also accepts dev identities, test-store purchases and unsigned ad rewards. The server
  refuses to start with it when `NODE_ENV=production`.

The `Dockerfile` works on any container host, such as Cloud Run.
