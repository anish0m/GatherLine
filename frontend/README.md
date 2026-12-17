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

## Final verification and handoff

The final review was run from `frontend/` with the selected mode `VITE_APP_MODE=demo` and the configured backend URL `http://127.0.0.1:8080`.

| Command | Actual result |
| --- | --- |
| `npm run typecheck` | Passed: `vue-tsc --noEmit` |
| `npm run test:unit` | Passed: 12 files, 28 tests |
| `npm run test:e2e` | Passed: 18 tests across Chromium at approximately 390px, 768px, and 1440px |
| `npm run build` | Passed: Vite production build |
| `mvn test` from the repository root | Passed: 14 tests, 0 failures, 0 errors; `BUILD SUCCESS` |

The supplied Task 1–12 implementation screenshots were reviewed during the handoff, including the final Task 12 checklist and the responsive/Swagger evidence supplied in the project conversation. No screenshot exposed a frontend defect requiring a code change.

The backend remains stateless HTTP Basic authentication, so connected mode has no browser login/session creation flow. The backend also does not expose verified endpoints for post detail, discovery/search, suggestions, member post history, connection lists, password changes, or profile editing; connected mode labels those capabilities unavailable. Backend CORS remains disabled, so a same-origin reverse proxy or deployment rewrite is required when the frontend is served separately. These limitations are documented and are not silently mocked in connected mode.

The backend regression suite remains separately runnable with `mvn test` from the repository root. No Git operations were performed.
