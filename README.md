# Manyce Takes v2 — public Android app starter

This version adds a public-app account flow and a Free/Premium mode selector.

## Included
- Welcome screen
- Sign in and create-account UI
- Free and Premium mode selection
- Main AI studio dashboard with the eight requested tools
- Prompt workspaces for video, images, voice, music, avatars and captions
- Basic editor and social template workspaces

## Not yet connected
Authentication is a UI prototype only. To make accounts real, configure Firebase Authentication (Email/Password and optionally Google sign-in), add the Android Firebase config file, and connect the app to a backend.
AI generation and subscriptions also require provider API integrations and server-side billing/credit checks. Never put provider API keys in the Android app.

## Build
Open this folder in Android Studio, sync Gradle, then run on an Android device or emulator.
Minimum Android version: Android 7.0 (API 24).
