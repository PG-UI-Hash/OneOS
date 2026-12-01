# EightOS (non-root UI companion)

EightOS provides nine selectable, app-level visual profiles:

- NothingOS-inspired
- HyperOS-inspired
- PixelOS-inspired
- OriginOS-inspired
- OxygenOS-inspired
- ColorOS-inspired
- iOS-inspired
- One UI-inspired
- Original Galaxy / Samsung-style profile for returning EightOS to its stock-inspired appearance

These are original EightOS-created experiences inspired by the visual languages of the named products. They are not official ROMs, ports, firmware packages, or implementations of vendors' proprietary system components.

<p align="right"><sub>By Pratham Tech</sub></p>

## Current features

- Nine-profile selector with profile-specific colours, surfaces, corner treatments and previews.
- Persistent profile selection.
- Profile-aware draggable floating control panel.
- Profile-aware full-screen lock-screen concept preview with a live clock, date and distinct widget/card arrangements.
- Shortcuts to Wi-Fi, Bluetooth, display, sound and Android settings pages.
- Optional notification-access integration that displays the active-notification count.
- Quick Settings tile that opens the EightOS dashboard.
- No root shell, boot-image changes, or firmware modifications.

## Build

From `app-android/`:

```bash
./gradlew :nonroot-ui:assembleDebug
```

APK output:

`nonroot-ui/build/outputs/apk/debug/nonroot-ui-debug.apk`

The GitHub Actions workflow `.github/workflows/build-nonroot-ui.yml` builds this module and uploads an artifact named `EightOS-debug-apk`.

## Permissions

- **Display over other apps:** required only to show the floating panel. The user grants this in Android Settings.
- **Notification access:** optional. The user grants or revokes it in Android Settings. The app currently displays a notification count, not full notification contents.

## Lock-screen limitation

The lock-screen screen in this module is an in-app design preview. A normal non-root Android app cannot replace Android's secure keyguard, control PIN/password/biometric authentication, or safely take over emergency functions and system unlock gestures. The device's real lock screen and authentication remain Android/Samsung-controlled and unchanged. The preview must not be represented as the actual device lock screen.

## Platform limits

A regular non-root Android app cannot replace Samsung's privileged SystemUI, secure lock screen, native notification shade, framework, or hardware-radio controls. The floating panel is an overlay, not a replacement for those protected components. Shortcuts open Android's own settings pages; they do not silently toggle protected system settings.

The original root-based OneOS guest-system module remains separate and unchanged.
