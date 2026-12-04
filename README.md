# Android Camera Editor

An Android camera and photo editing application developed as university coursework using Kotlin, Jetpack Compose and CameraX, with AI-assisted coding and debugging.

## Features
- Camera preview and photo capture with CameraX; import an image from the gallery.
- Freehand drawing with adjustable color and stroke width, undo and redo.
- Text, decorative image and frame overlays with interactive positioning and sizing.
- Original, grayscale and sepia image filters.
- Save edited images to the device using MediaStore and share images through Android intents.
- Photo history with a favorites filter and locally persisted favorite selections.

## Running
1. Extract the archive or clone the repository.
2. Open the root project directory in Android Studio.
3. Install Android SDK 37 and use a JDK compatible with the project's Gradle 9.6.0 and Android Gradle Plugin 9.4.1 configuration.
4. Sync Gradle and run on an Android device or emulator (minimum API 29). Grant camera permission when requested.

## Structure
- `MainActivity.kt`: screen navigation and photo state.
- `CameraScreen.kt`: camera capture and preview.
- `PhotoPreviewScreen.kt`: captured photo preview.
- `EditorScreen.kt`: editing, saving and sharing.
- `HistoryScreen.kt`: saved images and favorites.

## Review status and attribution
Original source and build configuration retained. This review archive has not been built or run by the reviewer. The decorative glasses and bunny ears PNG assets are retained for private testing; their provenance and redistribution permissions must be confirmed before public release. The Android Gradle wrapper and AndroidX dependencies are third-party tools and libraries under their respective terms. No project-wide open-source license is asserted.
