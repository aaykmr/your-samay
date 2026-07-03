# Your Samay Web

Next.js 15 dashboard with SCSS modules (no Tailwind).

## Setup

```bash
cd apps/web
cp .env.example .env.local
npm install
npm run dev
```

Open `http://localhost:3000`.

## Pages

- `/` — landing
- `/login`, `/register` — auth
- `/dashboard` — daily/weekly usage charts (requires login + synced mobile data)
