# connectapp

Android app. Only Firebase email and password sign-up and log-in work. The home screen is UI only.

## Stack
- Single module :app. Java and Kotlin mixed. XML views with Material 3, no Compose.
- AGP 9.0.1, Gradle wrapper 9.1.0, compileSdk 36, targetSdk 36, minSdk 24, Java 11.
- applicationId and namespace: com.example.connectapp
- Firebase Authentication only (firebase-bom 34.8.0, firebase-auth). No Firestore or other Firebase products.
- The Kotlin version is not declared in the build files.

## Layout
- app/src/main/java/com/example/connectapp/ has two files, no subpackages:
  - LoginActivity.java: launcher, activity_login.xml, sign in and register.
  - MainActivity.kt: activity_home.xml, not exported, current user and sign out.
- Auth code lives directly in both activities. Navigation is explicit Intents and finish().
- res/layout also has row_post_actions.xml (included twice in activity_home.xml).
- Tests are the two default template tests only.

## Secrets and ignored files
- app/google-services.json is ignored and not in the repo. Never commit it, create it, or edit it unless the task says so. Never open .env or google-services.json contents.
- .idea/ is partly tracked, so edits there are real changes. Do not touch it unless asked.

## Commands
- CI (.github/workflows/build.yml, "Build APK") decodes the GOOGLE_SERVICES_JSON secret and runs gradle assembleDebug.
- Gradle is not run on Termux. Do not run it. Report "build not verified" instead.
- CI also runs gradle lintDebug and fails on errors. There is no other lint config and no test setup beyond Android defaults.

## Rules
- This is an Android repo. Never load the web UI skills (frontend-design, vercel-react-best-practices, web-design-guidelines, unslop).
- Keep changes small and scoped to the files the prompt names.
- Do not claim a build, lint, or test passed unless it actually ran.
