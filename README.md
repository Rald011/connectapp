# connectapp

An Android social feed app for campus use, built with Java and Kotlin on Firebase. Academic project.

## Features

- Sign up with a username, email and password, then log in with email
- Feed of the 50 newest posts
- Create posts, and delete your own with a long press
- Like and unlike posts
- Comment on posts, see comment counts, and delete your own comments

Share, Trending, Search, Alerts and Profile are interface placeholders for now.

## Stack

- Java and Kotlin
- XML views with Material 3
- Firebase Authentication and Cloud Firestore
- minSdk 24, compileSdk 36

## Build

`app/google-services.json` is not in the repo. Add your own from a Firebase project to build locally. Firestore security rules are in `firestore.rules` and are published through the Firebase console.

## CI

`.github/workflows/build.yml` ("Build APK") builds a debug APK on every push and uploads it as the `app-debug` artifact. It also runs lint (errors fail the build) and uploads a `lint-report` artifact. It needs the `GOOGLE_SERVICES_JSON` repo secret.
