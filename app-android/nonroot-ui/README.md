# OneOS UI (non-root companion)

A non-root companion UI module, separate from the original OneOS guest-system engine.

## Build

From `app-android/`:

```bash
./gradlew :nonroot-ui:assembleDebug
```

APK output: `nonroot-ui/build/outputs/apk/debug/nonroot-ui-debug.apk`.

## Six selectable visual profiles

- NothingOS-inspired: monochrome surfaces and minimal typography.
- HyperOS-inspired: vivid blue accents and rounded surfaces.
- PixelOS-inspired: Material-style colour treatment.
- OriginOS-inspired: layered cards and widget-like surfaces.
- OxygenOS-inspired: restrained contrast and clean layout.
- ColorOS-inspired: soft purple surfaces and rounded controls.

The selected profile is saved locally. The floating panel uses the active profile and can be moved by dragging its header.

## Features

- Six-profile selector and live profile preview.
- Draggable floating panel with shortcuts to Android Settings pages.
- Optional notification-listener service; access is enabled and revoked by the user in Android Settings.
- Quick Settings tile that opens the dashboard.
- No root shell, boot image changes, or firmware modifications.

## Permissions

- **Display over other apps:** required only to show the floating panel. The user grants this in Android Settings.
- **Notification access:** optional. It is not required for profile selection or the floating panel.

## Platform limits

These are OneOS-created visual experiences inspired by the named interfaces, not official ROMs or ports. A regular non-root app cannot replace Samsung's privileged SystemUI, secure lock screen, native notification shade, or framework. The floating panel is an overlay, not a replacement for those protected components. Android Settings shortcuts open the real settings pages; they do not silently toggle protected system settings.

The original root-based OneOS guest module remains intact.
