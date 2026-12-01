# OneOS UI (non-root companion)

This is the first non-root UI companion module in the PG-UI-Hash fork. It is deliberately separate from the original OneOS guest-system engine.

## Build

From `app-android/`:

```bash
./gradlew :nonroot-ui:assembleDebug
```

APK output: `nonroot-ui/build/outputs/apk/debug/nonroot-ui-debug.apk`

## Current features

- Native dark dashboard with OneOS-style accent treatment.
- Optional notification-listener integration. The user explicitly enables it in Android Settings.
- Quick Settings tile that opens the dashboard.
- No root shell, guest Android, boot image changes, or firmware modifications.

## Platform limits

This app does not replace Samsung's privileged SystemUI on stock, non-rooted firmware. It cannot own the real status bar, lock screen, or notification shade. The dashboard and tile are ordinary Android app surfaces; notification access is user-granted and revocable.

## Next stages

1. Build a home-screen launcher with configurable app shortcuts and widgets.
2. Add a full-screen notification centre using notifications exposed through NotificationListenerService.
3. Add a custom control dashboard using public Android intents and Quick Settings tiles where available.
4. Add theme, wallpaper, icon and layout settings.

The original OneOS module remains intact. This is a clean, independently buildable direction rather than deleting the original root-based project.
