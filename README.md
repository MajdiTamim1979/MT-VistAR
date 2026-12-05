# MT-Vist AR

Android-first AR / VR / 3D / 4D studio.

## Engineering baseline
- Native Android, Kotlin 2.2, Jetpack Compose, JVM 17 bytecode.
- SceneView 4.18.0 (Filament rendering and ARCore integration).
- ARCore horizontal-plane detection and anchor placement are implemented in the current AR viewport.
- CameraX and Media3 dependencies are present for the planned capture pipeline; their end-to-end photo/video workflow is not yet implemented.
- A deterministic Newtonian interaction core models linear and angular impulse, mass, inertia, damping, and bounded time integration.

## Product rules
- Official display name: **MT-Vist AR**.
- Orientation modes: Auto, Landscape, Portrait, persisted by the orientation store.
- No random airborne particles or decorative floating spheres as substitutes for interactions.
- Food/drink actions must resolve a real model mouth/head anchor before claiming mouth interaction.
- No placeholder circle may be saved as a model capture.
- Imported models and generated media must remain distinguishable from built-in sample assets.

## Verified implementation status
- Android Compose application shell and orientation preference.
- Filament 3D viewport and ARCore viewport with camera permission request, horizontal plane detection, and anchor placement.
- Native Assimp 5.4.3 is wired through Android NDK/CMake/JNI for FBX (including binary FBX), OBJ/MTL, DAE, STL, PLY, 3DS, and glTF scene import with GLB 2.0 export. The app accepts GLB directly or ZIP packages containing one model plus companion MTL/texture assets.
- The Assimp integration is committed to the release branch; successful CI compilation and real sample-file conversion are still pending.
- Local generated WAV effects and SoundPool playback. These are synthesized tones, not recorded natural entity sounds.
- Newtonian impulse integration is connected to the 3D and AR viewports for the Shake action.

## Not yet implemented / not device-verified
- Real model-aware feeding and drinking: mouth/head bone discovery, food/drink trajectory, and synchronized head animation.
- VR stereo presentation and a complete 4D interaction pipeline.
- Complete image/video capture, MediaStore saving, and the MT-Vist AR gallery.
- Background removal, image relief generation, online model retrieval, and model-aware animation/rig controls.
- Internal playback audio capture during screen/AR recording; current SoundPool effects are playback only.
- Touch gesture manipulation and complete production UI/navigation.
- Runtime verification on a physical Samsung device. A successful CI build and unit tests do not establish device-level AR behavior.

## Build verification
GitHub Actions builds `:app:testReleaseUnitTest` and `:app:assembleRelease`, verifies APK signing, and publishes a temporary-signed Release artifact. The temporary CI signing identity changes per run, so a later APK cannot update an earlier one in place. Check the workflow result and artifact for the exact commit before distributing an APK.
