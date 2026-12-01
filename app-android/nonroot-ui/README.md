# OneOS UI Studio (non-root companion)

OneOS UI Studio provides six selectable, app-level visual profiles:

- NothingOS-inspired
- HyperOS-inspired
- PixelOS-inspired
- OriginOS-inspired
- OxygenOS-inspired
- ColorOS-inspired

These are original OneOS-created experiences inspired by the visual languages of the named products. They are not official ROMs, ports, firmware packages, or implementations of the vendors' proprietary system components.

## Current features

- Six-profile selector with a profile-specific colour palette, surface treatment, corner radius and preview.
- Persistent profile selection.
- Draggable floating control panel that follows the selected profile.
- Shortcuts to Wi-Fi, Bluetooth, display, sound and Android settings pages.
- Optional notification-access integration that displays the current active-notification count.
- Quick Settings tile that opens the OneOS UI Studio dashboard.
- No root shell, boot-image changes, or firmware modifications.

## Build

From `app-android/`:

```bash
./gradlew :nonroot-ui:assembleDebug
```

APK output:

`nonroot-ui/build/outputs/apk/debug/nonroot-ui-debug.apk`

The GitHub Actions workflow `.github/workflows/build-nonroot-ui.yml` builds this module on pushes to `nonroot-ui-companion`, pull requests, or manual dispatch. It uploads an artifact named `OneOS-UI-debug-apk`.

## Permissions

- **Display over other apps:** required only to show the floating panel. The user grants this in Android Settings.
- **Notification access:** optional. The user grants or revokes it in Android Settings. The app currently displays a notification count, not the full contents of notifications.

## Platform limits

A regular non-root Android app cannot replace Samsung's privileged SystemUI, secure lock screen, native notification shade, framework, or hardware-radio controls. The floating panel is an overlay, not a replacement for those protected components. Shortcuts open Android's own settings pages; they do not silently toggle protected system settings.

The original root-based OneOS guest-system module remains separate and unchanged.
