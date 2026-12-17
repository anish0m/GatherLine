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

The default mode is `demo`, which will be implemented with coherent fictional data in a later task. Use `VITE_APP_MODE=connected` only after the live API adapter is configured.

## Commands

```bash
npm run dev
npm run typecheck
npm run build
npm run test:unit
npm run test:e2e
```
