# ChefAI

Android cooking app: AI recipe generation, ingredient scanning from a photo, a cooking assistant,
a subscription and rewarded ads.

Kotlin, Jetpack Compose, Clean Architecture + MVVM, Hilt, Coroutines/Flow, Retrofit, Room, WorkManager,
Firebase, Google Play Billing, AdMob. A small TypeScript backend holds the AI keys and all usage limits.

```
Compose UI → ViewModel → Use case → Repository interface (domain, pure Kotlin)
                                        ↑ implemented by
             Room · DataStore · Firebase · Play Billing · AdMob · Retrofit → backend → Gemini / Claude
```

## Run the demo (no accounts needed)

Needs Node 24+, Android Studio and an emulator or USB device.

```bash
cd backend && npm install && npm run demo     # http://localhost:8080
adb reverse tcp:8080 tcp:8080                 # repeat after the device reconnects or restarts
./gradlew :app:installDebug
```

Without an AI key the backend returns canned samples. For real AI, copy `backend/.env.example` to
`backend/.env`, set `GEMINI_API_KEY` or `ANTHROPIC_API_KEY`, and start it again.

To start over as a new Free user: `adb shell pm clear com.chefai.cooking`.

Debug builds use a **test store** (purchases are simulated) and Google's **test ads**.

## Connect Firebase

The app builds and runs without Firebase. Adding the config file turns on anonymous and Google
sign-in, Firestore sync, Analytics, Crashlytics and Remote Config.

1. [Firebase Console](https://console.firebase.google.com): create a project and add an Android app
   with package `com.chefai.cooking` and your debug SHA-1 (`./gradlew signingReport`).
2. Authentication → Sign-in method: enable **Anonymous** and **Google**. Anonymous is required:
   guests use it to call the backend.
3. Create a Firestore database.
4. Download `google-services.json` **after** steps 1–2 (it must contain the web client id) into `app/`.
5. Publish the rules and Remote Config defaults:
   `npx firebase-tools deploy --only firestore:rules,remoteconfig --project <project-id>`
6. Set `FIREBASE_PROJECT_ID=<project-id>` in `backend/.env` and restart it. Without this the backend
   rejects the app's Firebase tokens and the plan cannot be loaded.

## Real purchases and ads

Optional settings, in `local.properties` or as `-P` Gradle properties:

| Setting | Default | Purpose |
|---|---|---|
| `chefai.backendUrl` | `http://127.0.0.1:8080/` | Backend for debug builds |
| `chefai.testStore` | `true` | `false` uses Google Play Billing in debug builds |
| `chefai.releaseBackendUrl` | invalid placeholder | HTTPS backend for release builds |
| `chefai.adMobAppId`, `chefai.rewardedAdUnitId` | Google test ids | AdMob ids for release builds |

- **Play Billing:** create the subscriptions `chefai_premium_monthly` and `chefai_premium_yearly` in Play
  Console, upload the app to a test track and add license testers. The backend needs a service account with
  access to the Play Developer API.
- **AdMob:** create a rewarded ad unit and set its server-side verification URL to
  `https://<backend>/api/v1/rewards/ssv`.

`google-services.json`, `.env` and service-account files are git-ignored. No AI key is ever in the app.
See [backend/README.md](backend/README.md) for the server.
