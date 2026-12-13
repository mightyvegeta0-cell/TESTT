# Route Probe (diagnostic Android project)

This project checks the Motorola phone's Android version, whether the app has the privileged `MODIFY_AUDIO_ROUTING` permission, the available audio output devices, and launchable installed apps.

## Build
1. Open this folder in Android Studio (Hedgehog or newer).
2. Allow Gradle sync and install Android SDK Platform 35 if prompted.
3. Connect the Motorola Edge 70 Fusion with USB debugging enabled.
4. Select Run > Run 'app'.

## What this does / does not do
This is deliberately a diagnostic build. It does **not** claim to route third-party apps. Android's public `setCommunicationDevice()` API is scoped to the calling app's communication audio. System audio strategy routing requires the signature/privileged `MODIFY_AUDIO_ROUTING` permission, which an ordinary sideloaded APK cannot obtain merely through Wireless Debugging.

Run it with Bluetooth headphones/speaker connected, then send a screenshot of the permission result and output-device list.

## Build an APK using GitHub Actions (no Android Studio required)
1. Create a new empty repository on GitHub.
2. Upload the **contents** of this `RouteProbe` folder to the repository's `main` branch (including the hidden `.github` folder).
3. Open the repository's **Actions** tab. The workflow named **Build Android APK** will run automatically after the upload. You can also select it and click **Run workflow**.
4. When the run finishes, open that run and download the `RouteProbe-debug-apk` artifact. Extract it; the APK is `app-debug.apk`.
5. Transfer the APK to your Motorola and install it. Android may ask you to allow installation from that source.

This workflow compiles the diagnostic app only. It does not add privileged system audio-routing permission and cannot independently route arbitrary third-party apps.
