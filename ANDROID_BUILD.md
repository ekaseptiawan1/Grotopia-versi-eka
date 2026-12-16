# EKA GROTOPIA — Android Native

This repository contains a native Kotlin Android Studio project.

## Run and test the game
1. Install Android Studio and Android SDK Platform 35.
2. Open this repository folder in Android Studio.
3. Wait for Gradle sync to finish. Resolve any SDK or plugin prompt.
4. Connect an Android device with Google Play services, or use a Google Play emulator image.
5. Select the `app` run configuration and press Run.
6. Confirm the Google login screen appears before the game world.
7. Tap **MASUK DENGAN GOOGLE**, choose a Google account, and accept the prompt.
8. After login, confirm the game opens and a profile document appears in Firestore.
9. Force-close and reopen the app. The Firebase session should take the player directly to the game after profile sync.
10. Tap **KELUAR** and confirm the login screen returns.

## Firebase Android configuration
- Firebase project: `grotopia-1`
- Android application ID: `com.id.grotopia` (must match the registered Firebase Android app)
- Kotlin namespace: `com.eka.grotopia`
- Firebase Android config: `app/google-services.json`
- Google Services Gradle plugin is configured.

In Firebase Console:
1. Open Authentication → Sign-in method and enable Google.
2. Add the debug SHA-1 and SHA-256 fingerprints from Android Studio's Gradle signingReport task (and release fingerprints before publishing).
3. Download the updated `google-services.json` and replace `app/google-services.json` if Firebase asks for updated OAuth configuration.
4. Create/enable the Cloud Firestore database.
5. Publish the repository's `firestore.rules` rules to Firestore → Rules.

For a debug signing fingerprint, open the Gradle tool window and run `app → Tasks → android → signingReport`. Find the `debug` variant's SHA-1 and SHA-256 values.

## Player profile storage
After Firebase Google Authentication succeeds, the app writes the profile to:

`ekaProfiles/{Firebase Auth UID}`

Fields:
- `uid`: Firebase Authentication UID (stable player identifier)
- `displayName`: Google display name
- `email`: Google account email
- `photoURL`: Google profile photo URL, or an empty string if unavailable
- `providerId`: Google provider ID
- `createdAt`: server timestamp set only when the profile is first created
- `lastLoginAt`: server timestamp refreshed after login

The game world is shown only after the profile read/write succeeds. A retry screen is shown if Firestore cannot sync the profile. Firestore rules restrict profile reads to the owner and prevent the client from changing the UID, email, provider ID, or creation timestamp.

## Current playable foundation
- Native Android app (not a website wrapper).
- Full-screen 2D tile world.
- Touch movement, jump, mine, and place controls.
- Generated terrain and a basic demo coin counter.
- Google login through Android Credential Manager and Firebase Authentication.
- Per-player profile synchronization to Cloud Firestore before entering the game.

## Not yet complete
Online multiplayer movement and world synchronization, chat UI, farming, trading, persistent inventory, final game assets, device testing, and a signed release APK are not complete. This is still an early playable foundation, not a finished online game.
