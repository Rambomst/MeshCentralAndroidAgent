# MeshCentral Android Agent

MeshCentral Android Agent connects an Android device to a
[MeshCentral](https://www.meshcentral.com) server for remote monitoring and
support. It is a native Kotlin application and is separate from the MeshCentral
agents used on Windows, Linux, macOS, and FreeBSD.

Pair a device by scanning a MeshCentral QR code, opening an `mc://` pairing
link, or entering the link manually. After enrollment, the app maintains an
authenticated connection to the server and can:

- Report device, network, storage, and battery information.
- Share the device screen, and control it once the bundled accessibility
  service is enabled.
- Browse and transfer media and files available to the app.
- Receive server notifications and a limited set of console commands.
- Approve or reject MeshCentral push-based two-factor authentication requests.

Remote desktop uses Android's screen-capture consent dialog, or accessibility
screenshots on Android 11 and later. Enabling the bundled Accessibility Remote
Control service adds taps, drags, long presses, scrolling, typing and D-pad
navigation. On older Android versions, accessibility input works alongside
MediaProjection capture, which still needs local approval. Android shows a
persistent notification while a session is active, consent prompts follow the server's
policy and the app's Automatic Consent setting, and the user can deny or stop
sharing at any time.

The app also has an Android TV launcher entry. See the [TV controls and
limitations](docs/remote-desktop.md#tv-controls) before testing on Fire TV or
other Android TV devices.

## Install

Install MeshAgent for Android from [Google Play](https://play.google.com/store/apps/details?id=com.meshcentral.agent2).

Or download the APK or AAB from the
[latest release](https://github.com/Ylianst/MeshCentralAndroidAgent/releases/latest).

## Android TV (API 29) modified build

This fork is a modified build of the upstream agent. It was tested on an
Android TV running Android 10 (API 29), where two behaviors of the upstream
app do not work:

- Accessibility screenshots (`takeScreenshot`) need Android 11 (API 30), so
  they cannot capture the screen on API 29. Screen capture falls back to
  MediaProjection, while the accessibility service still provides remote input.
- Some Android TV firmwares do not show the system screen-capture consent
  dialog ("Start now"), and some have no Accessibility settings screen, so
  the in-app shortcut to it does nothing.

### One-time ADB setup

USB or network debugging must be enabled on the TV. Replace `TV_IP` with the
TV's address. The commands below were run against `com.meshcentral.agent2`.

```bash
# Pre-grant screen capture so the consent dialog is not needed
adb -s TV_IP shell appops set com.meshcentral.agent2 PROJECT_MEDIA allow
adb -s TV_IP shell am force-stop com.meshcentral.agent2

# Allow the app to open its capture screen from the background (API < 30)
adb -s TV_IP shell appops set com.meshcentral.agent2 SYSTEM_ALERT_WINDOW allow

# Keep the agent connected while the TV is idle
adb -s TV_IP shell dumpsys deviceidle whitelist +com.meshcentral.agent2

# Enable the accessibility service without the Settings screen.
# This REPLACES the whole list: include every service already enabled.
adb -s TV_IP shell settings get secure enabled_accessibility_services
adb -s TV_IP shell settings put secure enabled_accessibility_services \
  "<existing services>:com.meshcentral.agent2/com.meshcentral.agent.MeshAccessibilityService"
adb -s TV_IP shell settings put secure accessibility_enabled 1
```

To revert the grants:

```bash
adb -s TV_IP shell appops set com.meshcentral.agent2 PROJECT_MEDIA default
adb -s TV_IP shell appops set com.meshcentral.agent2 SYSTEM_ALERT_WINDOW default
adb -s TV_IP shell dumpsys deviceidle whitelist -com.meshcentral.agent2
```

The `PROJECT_MEDIA` grant is an unofficial technique and may not be honored by
every firmware. If the system blocks the install because of Play Protect, turn
it off for ADB installs on the TV first.

### Notes

- On devices below Android 11 the app skips the wait for accessibility capture
  and goes straight to MediaProjection.
- Diagnose a service that is enabled but not bound with
  `adb shell dumpsys accessibility`.
- This is an unofficial build and is not affiliated with the upstream project.
- On devices below Android 11, when a remote desktop session starts while the 
  app is in the background, the agent opens a transparent screen to request
  capture. This needs the `SYSTEM_ALERT_WINDOW` grant above; with
  `PROJECT_MEDIA` also granted, no dialog is shown.
- Many Android TV firmwares do not display notifications on screen, so the agent
  also shows a short on-screen message when a remote session starts.

## Requirements

- Android 6.0 (API 23) or later.
- A MeshCentral server configured to enroll Android agents.
- Android Studio or JDK 17 and an Android SDK for local development.

## Build

Open the repository in Android Studio, or build and test it from the repository
root:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

The debug APK is generated under `app/build/outputs/apk/debug/`. Production
releases require a dedicated signing keystore; see the release guide below.

## Documentation

- [Documentation site](https://ylianst.github.io/MeshCentralAndroidAgent/) -
	published project documentation.
- [Documentation home](docs/index.md) - introduction, installation, key
	capabilities, and links to all project resources.
- [Repository overview](docs/overview.md) - architecture, components, project
	configuration, and development notes.
- [Testing](docs/testing.md) - portable checks, reports, and coverage limits.
- [Remote desktop](docs/remote-desktop.md) - screen-capture flow, consent,
	encoding, and Android platform limitations.
- [Tunnel authentication](docs/tunnel-authentication.md) - control-channel
	authentication, certificate pinning, and relay tunnel trust.
- [Push two-factor authentication](docs/two-factor-authentication.md) - FCM
	request validation, approval flow, and lifecycle behavior.
- [Creating a release](docs/releasing.md) - versioning, signing, GitHub Actions,
	and publishing APK and AAB artifacts.

## Community

- [MeshCentral website](https://www.meshcentral.com)
- [MeshCentral subreddit](https://www.reddit.com/r/MeshCentral/)
