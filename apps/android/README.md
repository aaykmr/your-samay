# Your Samay — Android

Kotlin + Jetpack Compose app with offline-first app limits.

## Setup

1. Open `apps/android` in Android Studio
2. Sync Gradle
3. Run on emulator or device (API 26+)

## Permissions

- **Usage access** — required for foreground app detection
- **Notifications** — required for timer notification (API 33+)

## Architecture

- `data/local` — Room database
- `core/monitor` — `LimitMonitorService` foreground service
- `core/overlay` — circular progress notification
- `core/sync` — WorkManager sync when logged in

## API

Default base URL for emulator: `http://10.0.2.2:3001/`
