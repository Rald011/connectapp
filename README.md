# connectapp

Android app. Only Firebase email and password sign-up and log-in work. The home screen is UI only.

## Stack

- Java and Kotlin
- XML views with Material 3
- Firebase Authentication
- minSdk 24, compileSdk 36

## Build

app/google-services.json is not in the repo. Add your own from a Firebase project to build locally.

## CI

.github/workflows/build.yml ("Build APK") builds a debug APK on every push and uploads it as the app-debug artifact. It also runs lint (errors fail the build) and uploads a lint-report artifact. It needs the GOOGLE_SERVICES_JSON repo secret.
