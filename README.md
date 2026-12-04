# MT-Vist AR

Android-first AR / VR / 3D / 4D studio.

## Engineering baseline
- Native Android, Kotlin, Jetpack Compose.
- SceneView 2.3.0 (Google Filament + ARCore integration), pinned to the Kotlin 2.0 / JVM 17 toolchain.
- CameraX for camera lifecycle and capture; Media3 for encoded video.
- DataStore for persistent orientation and quality preferences.
- A deterministic Newtonian interaction core, with mass, impulse, damping and bounded integration.

## Product rules
- Official display name: **MT-Vist AR**.
- Orientation modes: Auto, Landscape, Portrait. No manifest portrait lock.
- No random airborne particles or decorative floating spheres as substitutes for interactions.
- Food/drink actions must resolve a real model mouth/head anchor before claiming mouth interaction.
- No placeholder circle may be saved as a model capture.
- Imported models and generated media must remain distinguishable from built-in sample assets.

## Current delivery status
This repository is being rebuilt from the supplied combined source bundle. That bundle contained source text only; it did not include the original Gradle wrapper, model files, audio assets, or test suite.

The first implementation slice establishes a reproducible Android project layout, app identity, orientation persistence, and a testable physics core. AR rendering, model import, mouth-anchor animation, audio assets, and real capture are separate implementation slices and are not marked complete until built and verified.
