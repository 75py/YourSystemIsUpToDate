# Google Play release assets

```text
README.md            This file: release steps and capture setup
listing.md           Current store listing text, screenshot order and alt text
screenshots/
  ja-JP/
    01-android-details.png
    02-play-shortcut.png
    03-system-update.png
    04-widget-picker.png
  en-US/
    ...
feature-graphic/
  ja-JP.png
  en-US.png
```

`listing.md`, `screenshots/` and `feature-graphic/` hold only what the store
shows now. Edit them in place when the listing changes; earlier versions are in
the git history. Release notes are kept per release in
[`metadata/`](../../metadata). Use Play Console locale codes for language
directories and the numeric prefix as the upload order.

## Releasing

1. In the pull request that raises `versionCode`, add the release notes for that
   version to `metadata/ja-JP/changelogs/<versionCode>.txt` and
   `metadata/en-US/changelogs/<versionCode>.txt`. Each is limited to 500 Unicode
   characters. They are sent to Google Play with the release.
2. If `listing.md` or the images changed since the last release, update the
   store listing. Store listing changes are shared across tracks, so publish
   them with the production release.
3. Verify Google Play update navigation on a supported, Google Play-enabled
   device using the [release checks](../../README.md#development-and-verification).
   Emulators don't have the Google Play system update screen.

### 1.4.1 notes

- Use `metadata/<language>/changelogs/8.txt` for the update from 1.3.0 (6) to
  1.4.1 (8).
  Version 1.4.0 (7) was prepared but did not ship to production.
- The minimum Android version moves from 5 to 12. To keep new installs possible
  on Android 5–11, retain the 1.3.0 bundle in the production release.
- Verify the OS update shortcut and the Android widget. When the update screen
  is unavailable, check for device info and an explanation, or an error if
  neither screen opens. The Google Play shortcut should never open device info.

## Store listing notes

- Keep the existing localized app names. The English launcher uses
  “System Update Shortcut”; the store title remains “Shortcut to System Update”.
  The capture device’s Pixel Launcher picker shows the application/store name;
  other launchers may show the activity name. Either header is acceptable.

## Capture setup

The screenshots were captured for 1.3.0 and still match the app.

- App: debug build of version 1.3.0 (version code 6), with the widget resources
  prepared in [PR #6](https://github.com/75py/YourSystemIsUpToDate/pull/6).
  Images 1–3 were captured on 2026-10-12. The widget picker, image 4, was
  recaptured on 2026-10-17 with the final picker previews and descriptions.
- Device: Pixel 2 profile, Android 17 / API 37 Google Play emulator, Pixel Launcher.
  SDK image: `system-images;android-37.1;google_apis_playstore_ps16k;arm64-v8a`
  revision 9, build `CP31.260623.012`.
- Actual device values: security patch `2026-07-05`; Google Play module metadata
  version `2026-05`. The picker's sample previews show fixed examples, Android 17
  and Play level `2026-05`, which match this device.
- In Home settings → Suggestions, turn off suggestions on the Home screen, so the
  dock shows no suggested app.
- All images: 1080×1920, default 420 dpi and font scale 1.0. Image 1 uses a
  4×2 Android widget so API level is visible, beside a 2×1 Google Play widget.
- Switch the system language between Japanese and English (United States).
- Clear notifications, then use System UI demo mode to show a consistent 10:00 clock
  with Wi-Fi and battery icons only.
  The update screen's last-check time is the device's actual time.
- Capture with `adb exec-out screencap -p`. Export as 24-bit RGB PNG without
  changing the captured screen content. Image 3 shows the system update screen
  reached by tapping the app icon. The Japanese app title is abbreviated by the
  launcher's fixed-width picker header; widget names and descriptions fit at
  the default settings.

## References

- [Current Japanese listing](https://play.google.com/store/apps/details?id=com.nagopy.android.yoursystemisuptodate&hl=ja)
- [Current English listing](https://play.google.com/store/apps/details?id=com.nagopy.android.yoursystemisuptodate&hl=en)
- [Store listing fields and localization](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en)
- [Release notes format and limits](https://support.google.com/googleplay/android-developer/answer/9859348?hl=en)
- [Screenshot requirements](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
