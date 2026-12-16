# EKA GROTOPIA — Android Native

This repository contains a native Kotlin Android Studio project.

## Run the game
1. Install Android Studio and Android SDK Platform 35.
2. Open this repository folder in Android Studio.
3. Wait for Gradle sync.
4. Run the `app` configuration on an Android device or emulator. The game runs in landscape mode.

## Current playable foundation
- Native Android app (not a website wrapper).
- Full-screen 2D tile world.
- Touch movement, jump, mine, and place controls.
- Generated terrain and a basic coin counter.

## Firebase Android setup
The Firebase Web App config is not used by a native Android app. Register a separate Android app in Firebase Console using package name `com.eka.grotopia`, download `google-services.json`, and place it in `app/`. Then configure the Google Services Gradle plugin and native Google sign-in.

## Still to build
Online multiplayer movement and world synchronization, chat UI, farming, trading, persistent inventory, Google sign-in, game assets, and a signed release APK are not complete yet. This is the first playable foundation, not a finished game.
