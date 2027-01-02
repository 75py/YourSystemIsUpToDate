# Shortcut to System Update

## Description

The **Shortcut to System Update** app does exactly what its name suggests: it provides a quick and easy way to access your system update settings. This saves you time and effort by eliminating the need to navigate through various menus to find the system update option.

### Original Name

This app was originally named **YourSystemIsUpToDate**. We decided to rename it to **Shortcut to System Update** to better reflect its primary function of providing quick access to system update settings.

## Features

- **Simple and Intuitive**: One-tap access to system update settings.
- **Google Play System Updates**: Long-press the app icon and choose **Play update** to open Google Play system update settings. Drag the shortcut to the home screen to keep it there.
- **Widgets**: Choose **Android version** or **Google Play update** in the widget picker. Each widget opens its own update screen.
- **Humorous Twist**: Most of the time, you'll be greeted with the message, "Your system is up to date!" 😉

Requires Android 12 or later.

If the app icon or Android version widget cannot open system update settings,
the app tries to open device info and explains why. If neither screen is
available, it shows an error. Google Play update shortcuts are unaffected.

## Google Play system update

The app keeps its single launcher icon, which opens OS update settings as before.
Google Play system update is opt-in, so updating the app adds nothing to the app list
or the home screen.

Long-press the app icon and choose **Play update** to open the Play update screen
directly. On supported launchers, drag that shortcut to the home
screen to place it as its own icon.

Or add **Google Play update** from the launcher’s widget picker to display the
installed update level. It can coexist with the existing Android version widget;
each widget always opens its respective update screen.
A Google Play system update takes effect when the device restarts, so the widget
refreshes after a restart and whenever the app is opened. Tap it to check for updates.

The update level is read from `com.google.android.modulemetadata`’s `versionName`, following
[Google’s documented Mainline version lookup](https://developers.google.com/android/work/security-posture-signals#retrieve_mainline_version).
Devices that declare AOSP’s `com.android.modulemetadata` as the provider are read from
that package instead.
It identifies the installed update level, not the installation time or whether an
update is available. The version name is shown as it is; missing metadata is shown as
“Unavailable”.

The shortcut tries `MODULE_UPDATE_VERSIONS`, then `MODULE_UPDATE_SETTINGS`, limited
to the Google Play Store package. These are not guaranteed public SDK actions, so
support depends on the device and Google Play version. An unavailable/restricted
screen shows an error message without crashing. No root, device administrator,
network permission, or broad package-query permission is needed.

## Acceptance tests

`acceptance/` drives the release build on an emulator with Google Play, the way a person
does: the launcher icon, its long-press menu, the app info screen and both widgets with their values and sizes,
also after folding the device and changing its language.
[GitHub Actions](.github/workflows/acceptance.yml) runs all of them for every pull request
and for `main`. The latest results, with a screenshot of each step, are in the
[acceptance-results](https://github.com/75py/YourSystemIsUpToDate/tree/acceptance-results) branch.

The main tests, marked with `@OldestAndroid`, also run on Android 12, for `main` and when the tests
change ([workflow](.github/workflows/acceptance-oldest.yml),
[results](https://github.com/75py/YourSystemIsUpToDate/tree/acceptance-results-oldest)).

[CHECKLIST.md](acceptance/CHECKLIST.md) (in Japanese) lists what the app should do and which test
checks it. The results page shows it with the results, and which screens changed since the last
passing run on `main`. A change on a screen does not fail the run.

If you change a screen or a feature, change its test and CHECKLIST.md in the same pull request. Not covered:
real devices, launchers other than the Pixel one, a real age signal response, and the Google Play
system update screen itself. The Play Store in the emulator image does not offer that screen, so
the test checks that the app says so.

## Guardrails

[Guardrails](.github/workflows/guardrails.yml) checks every pull request for things that a review can miss.
It runs once a week as well, because vulnerabilities are also found in libraries that did not change.

| It fails when | What to do |
| --- | --- |
| The permissions, or the screens and services of the release build, differ from [release-manifest.xml](app/release-manifest.xml) | If that is intended, build with `./gradlew :app:assembleRelease`, then run `scripts/check-release-manifest.sh --update` |
| The app contains a library or a version that is not in [gradle.lockfile](app/gradle.lockfile) | If that is intended, run `./gradlew :app:dependencies --configuration releaseRuntimeClasspath --write-locks` |
| A library of the app has a [known vulnerability](https://osv.dev) | Update the library |
| Android lint finds a security problem in the code | Fix the code |
| Gradle itself, or the file that starts it, is not the one that Gradle published | Update Gradle with `./gradlew wrapper --gradle-version <version> --gradle-distribution-sha256-sum <checksum>`, and take the checksum from [the list by Gradle](https://gradle.org/release-checksums/) |
| [zizmor](https://docs.zizmor.sh/audits/) finds a risky setting in GitHub Actions or Dependabot | Fix the setting |
| The name of the branch starts with `claude/break-check-` | Do not merge it. The app is broken on purpose there, to see whether the tests notice |

Commit the updated file with the change that needs it, and say in the pull request why it changed.
The checks do not look at the tools that build the app, such as Gradle plugins.

## Tests of an update

`update/` checks what a fresh install cannot show: that nothing is lost when someone who uses the
published version updates the app. It installs the published version, sets it up the way a person does,
installs the new version over it, and looks at the two widgets on the home screen, which have to show the
same values and still open their screens. [GitHub Actions](.github/workflows/update.yml) runs it for
every pull request and for `main`. The results are in the
[acceptance-results-update](https://github.com/75py/YourSystemIsUpToDate/tree/acceptance-results-update)
branch, and [CHECKLIST.md](update/CHECKLIST.md) (in Japanese) lists what should stay.

Both versions are built from source and signed with **the same test key**. The files that Google Play
delivers, and an update with the real key, are not tested here.

After a new version is published, raise `update-from` in the workflow to its tag. If you save something
new, add it to these tests and to CHECKLIST.md in the same pull request.

## Development and verification

Store listing copy and screenshots are maintained in
[Google Play release assets](docs/google-play/README.md), and release notes in
`metadata/<language>/changelogs/<versionCode>.txt`.

Use JDK 17 and Android SDK 36:

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

Before release, check on a Google Play-enabled device:

- Upgrade with an existing Android widget: it still opens OS update settings.
- Check that the app list still shows a single icon, and that it opens OS update.
- Long-press the icon and choose **Play update**: it opens Play update, with no chooser.
  Drag the shortcut to the home screen and check the pinned icon as well.
- Tap the icon and the pinned shortcut alternately, pressing Home in between: each
  must still open its own screen.
- Place both widget types; each opens its own destination.
- Compare the Play widget update level with Settings, including after applying an update
  and restarting the device. Reopening this app should refresh the displayed value.
- Check the Play widget at 2×1 and resized down to 1×1, at large font sizes, in
  light/dark mode, and with TalkBack.
- On an unsupported device, verify the unavailable value and launch error message.

## Download

https://play.google.com/store/apps/details?id=com.nagopy.android.yoursystemisuptodate

## No network access

Shortcut to System Update must not have the `INTERNET` permission, so it cannot connect to the network by itself.
Libraries can add the permission without anyone noticing, so the acceptance tests look at the permissions
of the release build and fail when it is there (`apk` in `.github/workflows/acceptance.yml`, done by
[android-acceptance](https://github.com/75py/android-acceptance)).
Only the separate test apps in `acceptance/` and `update/` have it, to fold the emulator. They are never published.

## Age signal (California)

This app asks Google Play for the user's age range at launch, because California's
[Digital Age Assurance Act](https://california.public.law/codes/civil_code_section_1798.501)
requires every app developer to do so from January 1, 2027. The app behaves the same for all ages:
the answer is discarded, and is never stored or sent. This app closes right after it opens the
update screen, so Android may end the process before the answer arrives. Where Google Play does not
report mandatory sharing, nothing beyond that check is requested, and any failure is ignored.

- **Where:** `AgeSignal.kt`, called once from `StartActivity.kt`, and the
  `com.google.android.play:age-signals` dependency. Nothing else depends on them.
- **Review:** whenever the target SDK is raised, at least once a year. Check the
  [regions](https://developer.android.com/distribute/age-appropriate-experiences/regional-protections)
  and the [library release notes](https://developer.android.com/google/play/age-signals/release-notes).
  Last reviewed: 2026-12-29 (library 0.0.6).
- **Remove:** if the law no longer applies, delete `AgeSignal.kt`, `AgeSignalTest.kt`, the call, the
  dependency, and this section. If no other test uses Robolectric, also delete its dependency and
  `testOptions` in `app/build.gradle`, and `app/src/test/resources/robolectric.properties`.

## License

```
Copyright 2015 75py

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
