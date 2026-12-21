# connectapp

Android app. Firebase email and password sign-up and log-in, plus a Firestore feed of posts, likes and comments.

## Stack
- Single module :app. Java and Kotlin mixed. XML views with Material 3, no Compose.
- AGP 9.0.1, Gradle wrapper 9.1.0, compileSdk 36, targetSdk 36, minSdk 24, Java 11.
- applicationId and namespace: com.example.connectapp
- Firebase Authentication and Cloud Firestore (firebase-bom 34.8.0, firebase-auth, firebase-firestore).
- The Kotlin version is not declared in the build files.

## Layout
- app/src/main/java/com/example/connectapp/, no subpackages:
  - LoginActivity.java: launcher, activity_login.xml, sign up with username, email and password, and log in.
  - MainActivity.kt: activity_home.xml, not exported, feed, create post, like and unlike, sign out.
  - Post.kt, PostAdapter.kt, PostRepository.kt: posts.
  - Comment.kt, CommentAdapter.kt, CommentRepository.kt, CommentsBottomSheet.kt: comments and comment counts.
- All Firestore access is in PostRepository and CommentRepository. Navigation is explicit Intents and finish().
- res/layout: activity_login, activity_home, item_post, item_comment, dialog_new_post, sheet_comments, and row_post_actions.xml (included by item_post.xml).
- Tests are the two default template tests only.

## Firestore
- Collection posts/{postId}: authorId, authorName, text, createdAt.
- Subcollection posts/{postId}/likes/{userId}: createdAt only.
- Subcollection posts/{postId}/comments/{commentId}: authorId, authorName, text, createdAt.
- firestore.rules is a copy of the rules published in the Firebase console. Deploy by pasting into Firestore, Rules, then Publish.

## Secrets and ignored files
- app/google-services.json is ignored and not in the repo. Never commit it, create it, or edit it unless the task says so. Never open .env or google-services.json contents.
- .idea/ is partly tracked, so edits there are real changes. Do not touch it unless asked.

## Commands
- CI (.github/workflows/build.yml, "Build APK") decodes the GOOGLE_SERVICES_JSON secret and runs gradle assembleDebug, then gradle lintDebug. It uploads the app-debug APK and a lint-report artifact.
- Gradle is not run on Termux. Do not run it. Report "build not verified" instead.
- Lint errors fail CI. There is no other lint config and no test setup beyond Android defaults.

## Rules
- Every list query uses .limit of 50 or less, because firestore.rules rejects list queries above 50.
- authorName is cut to 30 characters before it is written.
- createdAt is always a server timestamp (FieldValue.serverTimestamp()).
- A new collection or subcollection needs its own block in firestore.rules, published in the Firebase console before the app code that uses it lands.
- This is an Android repo. Never load the web UI skills (frontend-design, vercel-react-best-practices, web-design-guidelines, unslop).
- Keep changes small and scoped to the files the prompt names.
- Do not claim a build, lint, or test passed unless it actually ran.
