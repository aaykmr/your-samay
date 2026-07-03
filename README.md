# Your Samay

Screen-time control app: set daily limits on apps and see a depleting circular timer while using them.

## Monorepo structure

```
your-samay/
├── apps/
│   ├── android/    # Kotlin + Jetpack Compose (offline-first)
│   ├── ios/        # Swift + SwiftUI (Family Controls + Live Activities)
│   ├── api/        # Node + Express + TypeScript + Prisma
│   └── web/        # Next.js + SCSS modules
├── packages/
│   └── contracts/  # OpenAPI spec (shared API contract)
└── docker-compose.yml
```

## Features

- **Offline-first mobile**: pick apps, set limits, track usage — no account required
- **Android**: installed app list, UsageStats monitoring, circular progress notification
- **iOS**: Family Controls picker, DeviceActivity schedules, Dynamic Island Live Activity
- **Optional cloud**: login to sync usage and view analytics on mobile + web

## Platform notes

### Android

Grant **Usage access** and **Notifications** when prompted. Disable battery optimization for reliable background monitoring.

### iOS

Requires the `com.apple.developer.family-controls` entitlement from Apple. Apps are selected via `FamilyActivityPicker` (iOS does not expose a full installed-app list). Dynamic Island timer uses ActivityKit Live Activities.

## Getting started

### API + database

```bash
docker compose up -d
cd apps/api
cp .env.example .env
npm install
npx prisma migrate dev
npm run dev
```

API runs at `http://localhost:3001`.

### Web

```bash
cd apps/web
npm install
npm run dev
```

Web runs at `http://localhost:3000`.

### Android

Open `apps/android` in Android Studio. Requires SDK 34+, JDK 17.

### iOS

Open `apps/ios/YourSamay.xcodeproj` in Xcode 15+. Enable Family Controls capability and request the entitlement before testing on device.

## API contract

See [`packages/contracts/openapi.yaml`](packages/contracts/openapi.yaml). Generate TypeScript types:

```bash
cd packages/contracts && npm run generate
```
