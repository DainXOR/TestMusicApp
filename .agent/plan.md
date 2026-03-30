# Project Plan

TestAIMusicApp: A simple local music player application with folder selection and custom gallery backgrounds.

## Project Brief

# Project Brief: TestAIMusicApp

TestAIMusicApp is a streamlined, local-first music player designed to demonstrate a clean implementation of modern Android development standards. It focuses on a high-quality, immersive user experience without the need for an internet connection, putting the user in full control of their local media library and visual aesthetic.

### Features
*   **Local Media Scanner**: Efficiently retrieves and lists audio files from the device's internal storage, providing a responsive browsing experience.
*   **Targeted Folder Selection**: Includes a directory picker that allows users to restrict the music library to specific folders, ensuring a clutter-free experience.
*   **Gallery-Based Customization**: Enables users to select any image from their device's gallery to be used as a high-fidelity, full-screen application background.
*   **Immersive M3 Player**: A "Now Playing" interface designed with Material 3 principles, featuring edge-to-edge rendering and fluid playback controls.

### High-Level Tech Stack
*   **Language**: Kotlin
*   **UI Framework**: Jetpack Compose with Material Design 3 (Edge-to-Edge support)
*   **Media Engine**: Jetpack Media3 (ExoPlayer) for robust local audio handling
*   **Asynchronous Programming**: Kotlin Coroutines & Flow
*   **Image Loading**: Coil for high-performance rendering of custom backgrounds and album art
*   **Persistence**: Jetpack DataStore (for saving folder paths and background preferences) using **KSP (Kotlin Symbol Processing)**
*   **Architecture**: MVVM (Model-View-ViewModel) with clean state management via Compose states.

## Implementation Steps

### Task_1_Infrastructure_DataStore_Media3: Setup DataStore for storing folder preferences and background image URIs. Add Media3 dependencies to build.gradle.kts and implement the base MediaSessionService for audio playback.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - DataStore successfully saves and retrieves folder paths
  - Media3 dependencies are added and project builds
  - Basic MediaSessionService is initialized
  - Permissions for media access are handled
- **StartTime:** 2026-03-17 15:58:42 COT

### Task_2_MediaScanner_LibraryUI: Implement the Media Scanner using ContentResolver to fetch local audio files. Create the main Library screen listing songs and a Folder Picker interface using the Storage Access Framework (SAF).
- **Status:** PENDING
- **Acceptance Criteria:**
  - Audio files are correctly scanned and displayed in a list
  - Folder picker allows user to restrict music scan to specific directories
  - UI uses Material 3 components
  - Media playback can be initiated from the list

### Task_3_PlayerUI_CustomBackground: Build the 'Now Playing' immersive player screen with playback controls. Implement the gallery image picker and Coil integration to apply a custom image as the full-screen application background.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Now Playing screen features play/pause, seek, and track info
  - Full-screen background image is loaded from gallery via Coil
  - Edge-to-Edge display is implemented and functional
  - Background preference persists across app restarts

### Task_4_Polish_FinalVerify: Refine the Material 3 theme with a vibrant, energetic color scheme. Create an adaptive app icon matching the music player theme. Conduct a final run to ensure stability and requirement alignment.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Adaptive app icon is implemented
  - Theme uses a vibrant M3 color palette
  - App is stable with no crashes during playback or background changes
  - Build passes and app follows edge-to-edge guidelines

