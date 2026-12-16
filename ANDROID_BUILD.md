# EKA GROTOPIA — Android Native

This repository contains a native Kotlin Android Studio project.

## Run the game
1. Install Android Studio and Android SDK Platform 35.
2. Open this repository folder in Android Studio.
3. Wait for Gradle sync.
4. Run the `app` configuration on an Android device or emulator. The game runs in landscape mode.

## Firebase Android configuration
- Firebase project: `grotopia-1`
- Android application ID: `com.id.grotopia` (must match the registered Firebase Android app)
- Kotlin namespace: `com.eka.grotopia`
- Firebase Android config: `app/google-services.json`
- Google Services Gradle plugin is configured.

If Google sign-in rejects the app, register the debug and release SHA-1/SHA-256 fingerprints in Firebase Console and download the updated `google-services.json`. Enable Google provider in Firebase Authentication.

## Current playable foundation
- Native Android app (not a website wrapper).
- Full-screen 2D tile world.
- Touch movement, jump, mine, and place controls.
- Generated terrain and a basic coin counter.

## Still to build
Online multiplayer movement and world synchronization, chat UI, farming, trading, persistent inventory, native Google sign-in flow, game assets, device testing, and a signed release APK are not complete yet. This is the first playable foundation, not a finished online game.
