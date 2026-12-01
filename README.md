<p align="center">
  <strong style="font-size: 2.2em;">EightOS</strong><br>
  <em>Eight interfaces. One Android phone.</em>
</p>

<p align="center">
  <img alt="EightOS" src="https://img.shields.io/badge/EightOS-Non--root%20UI-536DFE?style=flat-square">
  <img alt="Profiles" src="https://img.shields.io/badge/Profiles-9-64748B?style=flat-square">
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square">
</p>

**EightOS** is an experimental Android UI companion that brings nine visual styles together in one app. Choose a profile, preview its interface, open a matching floating panel, and explore a lock-screen design concept without replacing your phone's installed operating system.

<p align="center"><sub>By Pratham Tech</sub></p>

## Interface profiles

| Profile | Visual direction |
| --- | --- |
| NothingOS | Monochrome, dot-matrix-inspired minimalism |
| HyperOS | Vivid accents and rounded control cards |
| PixelOS | Material-inspired adaptive colour |
| OriginOS | Layered cards and widget-led layouts |
| OxygenOS | Clean spacing and crisp contrast |
| ColorOS | Soft colour and rounded surfaces |
| iOS | Cupertino-inspired glass and widgets |
| One UI | Samsung-inspired spacing and rounded panels |
| Original | Returns the EightOS app to a Galaxy / Samsung-style appearance |

These are original EightOS-created interface concepts inspired by the visual languages of the named products. They are **not** official operating systems, ROMs, firmware ports, or implementations of proprietary vendor components.

## Features

- Nine selectable visual profiles with persistent selection.
- Profile-aware floating control panel.
- Profile-specific lock-screen concept previews with a live clock and date.
- Shortcuts to Android Wi-Fi, Bluetooth, display, sound, and notification settings.
- Optional notification-access integration for an active-notification count.
- Quick Settings tile to open the EightOS dashboard.
- No root access, boot-image modification, or firmware flashing required.

## Important platform limitations

EightOS is an app-level UI companion, not a replacement for Android or Samsung System UI.

A regular non-root app cannot replace:
- Android's privileged SystemUI or native notification shade.
- The secure lock screen or PIN, password, fingerprint, and face authentication.
- Protected system controls that require privileged permissions.

The lock-screen feature is an **in-app design preview only**. Your real device lock screen and authentication remain controlled by Android and the device manufacturer. Floating panels are overlays and require the user to grant display-over-other-apps permission.

## Build

The Android project is in `app-android/`.

From that directory, run:

```bash
./gradlew :nonroot-ui:assembleDebug
```

The debug APK is generated at:

```
nonroot-ui/build/outputs/apk/debug/nonroot-ui-debug.apk
```

GitHub Actions builds the debug APK automatically. The workflow is `.github/workflows/build-nonroot-ui.yml`; its artifact is named `EightOS-debug-apk`.

## Permissions

- **Display over other apps:** needed only for the floating panel. The user grants this permission in Android Settings.
- **Notification access:** optional and user-controlled. The current integration displays a notification count, not notification contents.

## Project structure

```
app-android/
  nonroot-ui/
    src/main/
      java/com/pg/oneosui/
        MainActivity.kt
        FloatingPanelService.kt
        LockScreenPreviewActivity.kt
        OneOsNotificationListener.kt
        OneOsQuickSettingsTile.kt
```

## Credits and origin

EightOS is developed by **Pratham Tech**. This repository began as a fork of [OneOS by fahadalijaved](https://github.com/fahadalijaved/OneOS). The original root-based guest-system project is separate from the EightOS non-root UI companion; its upstream code and requirements should not be confused with EightOS.

## Status

EightOS is experimental software. Expect unfinished visuals, device-specific behaviour, and bugs. The project is intended for development and testing, not as a claim that Android's protected system interfaces have been replaced.

---

<p align="center"><sub>EightOS · By Pratham Tech</sub></p>
