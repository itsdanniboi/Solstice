# Solstice — Android Sunrise & Sunset Widget

This archive contains a complete, ready-to-build Android project using Jetpack Glance and offline NOAA solar calculations (no API key required).

## Option 1: Build an installable APK without installing Android Studio (GitHub Actions)
1. Create a new empty repository on GitHub.
2. Upload/extract the contents of this folder into the repository and commit to `main`.
3. Open the **Actions** tab on GitHub and wait ~3 minutes for **Build Android APK** to finish.
4. Download **Solstice-Android-APK** from Artifacts, unzip it on your Android phone, and tap `app-debug.apk` to install.

## Option 2: Open in Android Studio
1. Unzip this folder and open `Solstice-Android` in Android Studio.
2. Let Gradle sync, connect your Android phone via USB (or Wireless Debugging), and press **Run**.
3. Open Solstice once to grant approximate location permission.
4. Long-press your home screen → **Widgets** → **Solstice** and drag it onto your launcher.
