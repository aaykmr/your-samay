# Your Samay — iOS

Swift + SwiftUI app using Family Controls, DeviceActivity, and ActivityKit Live Activities.

## Requirements

- Xcode 15+
- iOS 17+
- **Personal Apple ID (free):** run the **YourSamay** scheme — UI, limits, analytics (no real app blocking)
- **Paid Apple Developer Program ($99/yr):** required for Family Controls, app picking, and limit enforcement on device

## Signing

### Personal team (free Apple ID) — recommended to start

Use the **YourSamay** scheme (Debug). It signs **without** the Family Controls entitlement so Xcode can create a provisioning profile.

1. Regenerate the project: `cd apps/ios && xcodegen generate`
2. Open `YourSamay.xcodeproj`
3. Select scheme **YourSamay** (not YourSamayProduction)
4. For targets **YourSamay** and **LiveActivity** → **Signing & Capabilities** → enable **Automatically manage signing** → choose your team

The **DeviceActivityMonitor** extension is **not** embedded in Debug builds (it requires Family Controls).

### Paid Developer Program + Family Controls

For full limit enforcement on a physical iPhone:

1. Enroll in the [Apple Developer Program](https://developer.apple.com/programs/)
2. Request the **Family Controls** entitlement at [developer.apple.com/contact/request/family-controls-distribution](https://developer.apple.com/contact/request/family-controls-distribution)
3. Regenerate: `xcodegen generate`
4. In [`project.yml`](project.yml), add `DeviceActivityMonitor` back under `YourSamay` → `dependencies`:
   ```yaml
   dependencies:
     - target: LiveActivity
     - target: DeviceActivityMonitor
   ```
5. Use scheme **YourSamayProduction** (Release) or set Run configuration to Release
6. Sign all three targets with your paid team

## Generate project

```bash
brew install xcodegen
cd apps/ios
xcodegen generate   # re-run after any project.yml change
open YourSamay.xcodeproj
```

## Schemes

| Scheme | Config | Extensions embedded | Use case |
|--------|--------|---------------------|----------|
| **YourSamay** | Debug | None | Personal team / daily dev on device |
| **YourSamayProduction** | Release | LiveActivity + DeviceActivityMonitor* | Paid account + entitlements |

\* Run `xcodegen generate --spec project.production.yml` before using **YourSamayProduction** to embed extensions.

### Personal team (free Apple ID)

Use scheme **YourSamay** only. The app runs **without** widget/Live Activity extensions so Xcode won’t try to debug `com.yoursamay.app.liveactivity`.

```bash
cd apps/ios
xcodegen generate          # dev — main app only
open YourSamay.xcodeproj
```

Select scheme **YourSamay** → Run on your iPhone.

### Paid Developer Program + Family Controls

```bash
xcodegen generate --spec project.production.yml
```

Then use **YourSamayProduction** with your paid team and Family Controls entitlement.

## Features

- **Apps tab** — Family Controls authorization + `FamilyActivityPicker` (production only)
- **Limits tab** — enable/disable and edit daily limits (offline, SwiftData)
- **Analytics tab** — today's local usage rollups
- **Settings** — optional login + cloud sync
- **Dynamic Island** — circular timer via Live Activity extension
- **DeviceActivityMonitor** — applies shield when limit threshold reached (production only)

## Simulator notes

- UI, limits, and local analytics work on the simulator with the **YourSamay** scheme.
- Family Controls picker and enforcement need a **physical iPhone** and paid developer account.

If install fails after changing extensions, delete the app from the simulator, **Clean Build Folder**, then rebuild.

## API

Default sync URL: `http://localhost:3001` (update `Shared/Services/SyncScheduler.swift` for production).
