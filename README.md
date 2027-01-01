# NFS MW Android Reimplementation — prototype foundation

This is a clean-room Android prototype foundation, **not a playable port** of Need for Speed Most Wanted (2012). It does not load the PS Vita executable or game assets.

## Included

- Kotlin Android Activity in landscape immersive mode
- OpenGL ES 2.0 placeholder road/car renderer
- Reusable direct vertex buffer (avoids allocating a new native buffer for every rectangle each frame)
- C++17 NDK/CMake sample vehicle physics, called through JNI
- Basic touchscreen steering and throttle input
- ARMv7 (`armeabi-v7a`) and ARM64 (`arm64-v8a`) ABI configuration
- GitHub Actions workflow to build and publish a debug APK artifact

No commercial game code, models, textures, audio, firmware, or copyrighted game files are included.

## Requirements

- Android Studio with Android SDK Platform 35
- JDK 17
- Android NDK (27.2.12479018 recommended)
- CMake 3.22.1
- Gradle 8.9 (Android Gradle Plugin 8.7.3)

## Build in Android Studio

1. Extract the project ZIP.
2. Open the extracted project folder in Android Studio.
3. If prompted, install Android SDK Platform 35, NDK 27.2.12479018, and CMake 3.22.1 using SDK Manager.
4. Ensure the project uses JDK 17 in **Settings > Build, Execution, Deployment > Build Tools > Gradle**.
5. Sync the project.
6. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
7. The debug APK should be at `app/build/outputs/apk/debug/app-debug.apk`.

This archive does not contain the Gradle Wrapper JAR. Android Studio can use a locally installed Gradle 8.9 distribution; alternatively use the GitHub Actions workflow below, which installs Gradle 8.9 on the runner.

## Build APK with GitHub Actions

1. Create a GitHub repository and upload the contents of this project folder.
2. Open the repository's **Actions** tab.
3. Run **Build Android APK** using **Run workflow**, or push to `main` / `master`.
4. Download the artifact named `nfsmw-android-prototype-debug` from the completed workflow run.

## Prototype controls

- Touch left side: steer left.
- Touch right side: steer right.
- Touch lower part of the screen: accelerate.
- Release: return controls to neutral.

## Scope and next steps

The current scene consists of simple colored rectangles and is only a rendering/input smoke-test. The native C++ module contains a small original sample vehicle-state model. It is not the original NFS physics engine.

A real reimplementation still needs asset-format research, legal asset conversion, 3D mesh/texture loading, camera, collision, vehicle handling, traffic, audio, UI, and substantial device profiling. Possession of game files does not provide original engine source code or guarantee that their binary asset formats can be decoded.
