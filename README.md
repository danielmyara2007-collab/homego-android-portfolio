# HomeGo

HomeGo is my personal 2025 Android graduation project, a Java-based vacation-rental marketplace app. The original project includes property discovery, listing management, favorites, authentication, messaging and booking-related flows.

## Original work and portfolio preparation

I developed the original Android application, XML screens, HomeGo branding and service integrations in 2025. Codex assisted with this later portfolio version: credential cleanup, an isolated offline demo using my original layouts and data models, targeted fixes, local testing, replacement visual assets and documentation. This version contains AI-assisted demo code and generated property illustrations.

## Technologies

- Java 8, Android XML layouts, AndroidX, Material Components and RecyclerView
- Gradle 8.9, Android Gradle Plugin 8.7.0, SDK 34 (minimum Android 11 / API 30)
- Original integrations: Firebase Authentication and Realtime Database, Google Play Services Location, Stripe Checkout, Volley, JavaMail, Firebase Cloud Messaging and Lottie

## Offline demo

- Search fictional properties by title or location and filter by amenities.
- Open property details and view pricing, description and amenities.
- Publish a local demo listing through a three-step form.
- Add and remove favorites.
- Exchange messages with a simulated host.

All data is fictional and session-only. Each screen identifies the offline demo. The generated property images are illustrative. Booking, payments, email and live services are disabled. The original service-backed code remains available for source review.

[View six screenshots](review/screenshots/) · [Watch the 51-second demo (MP4)](https://github.com/danielmyara2007-collab/homego-android-portfolio/releases/download/portfolio-demo/HomeGo-demo.mp4)

## Build and run

Use Android Studio with its bundled JDK 21, Android SDK Platform 34, build tools and the Gradle 8.9 distribution. With dependencies already cached, run on macOS:

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew assembleDebug --offline
```

The output is `app/build/outputs/apk/debug/app-debug.apk`. Install it on an Android 11 or newer emulator or test device and launch **HomeGo Demo**. No Firebase configuration or service credentials are required. An offline build needs the wrapper and dependencies available locally.

## Verification and limitations

The debug build and the offline flows were verified on a local Android 15 emulator, including search, publishing, wishlist, simulated chat, navigation, empty states and input validation. The original online authentication, messaging, photo upload, booking and payment services were not exercised. The demo has no Internet permission; data resets with a new app session.

See [Portfolio preparation report](docs/PORTFOLIO_PREPARATION.md) for the detailed test record, a documented Codex-assisted bug fix and asset provenance.
