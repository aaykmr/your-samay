# Your Samay API

Express + TypeScript + Prisma + PostgreSQL.

## Setup

```bash
# From repo root
docker compose up -d

cd apps/api
cp .env.example .env
npm install
npx prisma migrate deploy   # or: npx prisma migrate dev
npm run dev
```

Runs at `http://localhost:3001`.

## Endpoints

| Method | Path | Auth |
|--------|------|------|
| GET | `/health` | No |
| POST | `/auth/register` | No |
| POST | `/auth/login` | No |
| POST | `/auth/refresh` | No |
| GET | `/me` | Yes |
| POST | `/sync/limits` | Yes |
| POST | `/sync/usage` | Yes |
| GET | `/analytics/daily` | Yes |
| GET | `/analytics/weekly` | Yes |

See [`packages/contracts/openapi.yaml`](../../packages/contracts/openapi.yaml) for request/response schemas.
