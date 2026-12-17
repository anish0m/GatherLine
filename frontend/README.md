# Gatherline frontend

Vue 3 + TypeScript + Vite frontend for the Gatherline social networking application.

## Requirements

- Node.js 20 or newer
- npm 10 or newer

## Setup

```bash
npm install
cp .env.example .env
```

The default mode is `demo`, which uses coherent in-memory fictional data. To call the Spring Boot backend, set:

```dotenv
VITE_APP_MODE=connected
VITE_API_BASE_URL=http://127.0.0.1:8080
```

The backend uses stateless HTTP Basic authentication. Registration is supported from the browser, but it does not create a browser session; connected-mode sign-in remains unavailable until a verified session endpoint exists. The frontend keeps Basic credentials only in memory for the current adapter and clears them on sign-out; it never writes credentials to storage.

Every connected mutation sends `X-Requested-With: REST-Client`, which is required by the backend mutation guard. If the frontend is served from another origin, configure a same-origin reverse proxy or deployment rewrite to the backend; the backend currently disables CORS.

The live adapter enables only routes verified in the backend OpenAPI contract. Unsupported portfolio capabilities are labeled unavailable rather than being silently replaced with demo data. See `src/services/api/contractNotes.ts` for the verified route and status boundary.

The HTTP client maps backend responses into user-safe `ApiError` states: `201` created, `204` completed, `400` invalid/rejected input, `401` invalid credentials, `403` forbidden ownership action, `404` missing/deleted resource, and `409` duplicate conflict.

## Commands

```bash
npm run dev
npm run typecheck
npm run build
npm run test:unit
npm run test:e2e
```
