
# SONIX — Android Music Player

A modern, offline-first local music player for Android.

## Features
- Browse music stored on your phone.
- Support local music files.
- Play and pause songs.
- Next and previous track controls.
- Search songs by title and artist.
- Display song and artist names.
- Music progress bar.
- Automatic next-track playback.
- Modern black and red interface.
- Offline music playback.

## Build APK
Open this project in Android Studio and allow Gradle sync.

Choose:

Build > Build Bundle(s) / APK(s) > Build APK(s)

APK output:
app/build/outputs/apk/debug/app-debug.apk

Requirements:
- JDK 17+
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3

## GitHub Actions
The included GitHub Actions workflow automatically builds the Android APK.

Open Actions, select Build SONIX APK, and download the SONIX-APK artifact.

## Notes
- No internet connection required.
- Music files remain on the device.
- The app does not upload or delete music files.
- Audio permission is required.
- This is the initial version 1.0 implementation.
- 
