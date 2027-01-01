# Google Play store listing

The texts and images of the store page are in [`metadata/<language>/`](../../metadata). This file explains the
images.

## Screenshots

The PNG files in `metadata/<language>/images/phoneScreenshots/` are shown in the
order of their numbers. The images are 1080×1920 and show the running
app's widgets and launcher shortcut. Home screen dates and version values come
from the capture emulator. The widget picker shows the app's built-in sample
previews, a fixed example Android release and Play level. These values are
examples, not claims that a device is up to date.

| Order | Japanese | English | Content |
| --- | --- | --- | --- |
| 1 | [ja-JP/1.png](../../metadata/ja-JP/images/phoneScreenshots/1.png) | [en-US/1.png](../../metadata/en-US/images/phoneScreenshots/1.png) | Expanded Android version widget with the Google Play widget |
| 2 | [ja-JP/2.png](../../metadata/ja-JP/images/phoneScreenshots/2.png) | [en-US/2.png](../../metadata/en-US/images/phoneScreenshots/2.png) | Long-press menu with Play update |
| 3 | [ja-JP/3.png](../../metadata/ja-JP/images/phoneScreenshots/3.png) | [en-US/3.png](../../metadata/en-US/images/phoneScreenshots/3.png) | System update screen opened by the app |
| 4 | [ja-JP/4.png](../../metadata/ja-JP/images/phoneScreenshots/4.png) | [en-US/4.png](../../metadata/en-US/images/phoneScreenshots/4.png) | Widget picker showing both widget types |

### Screenshot alternative text

| Image | 日本語 | English |
| --- | --- | --- |
| 1 | Androidバージョン、セキュリティパッチ、ビルドID、APIレベルを表示するウィジェットと、Google Playシステム更新のウィジェット | An expanded widget showing the Android version, security patch, build ID, and API level, with the Google Play system update widget. |
| 2 | アプリアイコンを長押しすると表示される「Play更新」ショートカット | The Play update shortcut in the app icon's long-press menu. |
| 3 | アプリアイコンから開いた端末のシステムアップデート設定 | The device system update settings opened from the app icon. |
| 4 | 「Android バージョン」と「Google Play更新」を選べるウィジェット一覧 | The widget picker with Android version and Google Play update widgets. |

## Feature graphic

Each language has its own feature graphic. Both are 1024×500,
24-bit RGB PNG.

| Japanese | English |
| --- | --- |
| [ja-JP](../../metadata/ja-JP/images/featureGraphic.png) | [en-US](../../metadata/en-US/images/featureGraphic.png) |

The widgets are cropped from screenshot 1 of the same language, with the widget's
rounded corners kept, so they match the app. The icons are the app's launcher and
Play update icons. Text is set in Hiragino Sans and avoids saying a device is up
to date.
