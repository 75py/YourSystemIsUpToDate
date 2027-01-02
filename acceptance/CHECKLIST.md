# Shortcut to System Updateの動作一覧

このアプリがどう動くべきかをまとめた表です。画面や機能を変えるときは、この表と試験も同じPRで直します。

- **自動**: GitHub Actionsの受け入れ試験で毎回確かめます。結果と画面は[最新の結果](https://github.com/75py/YourSystemIsUpToDate/tree/acceptance-results)で見られます。
- **実機**: エミュレーターでは確かめられないため、人が実機で確かめます。

「試験と画面」の数字は、その試験で撮った画面の番号です。

## アイコン

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 1 | アイコンをタップする | システム更新の画面が開く | 自動 | `iconOpensSystemUpdate` 01 |
| 2 | システム更新の画面がない端末で、アイコンをタップする | 代わりに端末情報の画面が開き、その理由が表示される | 自動 | `iconOpensDeviceInformationWithoutAnUpdateScreen` 01 |
| 3 | アイコンを長押しする | 「Play update」と「Privacy policy」が表示される | 自動 | `longPressOffersPlayUpdateAndPrivacyPolicy` 01 |
| 4 | 長押しして「Play update」を選ぶ | Google Playシステム アップデートの画面が開く | 実機 | なし |
| 5 | その画面がない端末で「Play update」を選ぶ | 開けないことを知らせるメッセージが表示される | 自動 | `longPressOffersPlayUpdateAndPrivacyPolicy` 02 |
| 6 | 長押しして「Privacy policy」を選ぶ | プライバシーポリシーのページが開く | 自動 | `longPressOpensPrivacyPolicy` 01 |

## ウィジェット

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 7 | 「Android version」をホーム画面に置く | 端末のAndroidのバージョン、セキュリティパッチの日付、ビルド番号、APIレベルが表示される(1段の高さが72dp未満のホーム画面では、バージョンだけ) | 自動 | `androidVersionWidgetOpensSystemUpdate` 02 |
| 8 | 「Android version」をタップする | システム更新の画面が開く | 自動 | `androidVersionWidgetOpensSystemUpdate` 03 |
| 9 | 「Android version」を大きくする | 大きくしても、セキュリティパッチの日付、ビルド番号、APIレベルがすべて表示される | 自動 | `largerWidgetShowsMore` 02 03 |
| 10 | 「Google Play update」をホーム画面に置く | 端末に適用済みの、Google Playシステム アップデートの日付が表示される | 自動 | `googlePlayWidgetOpensPlayUpdate` 02 |
| 11 | 「Google Play update」をタップする | Google Playシステム アップデートの画面が開く | 実機 | なし |
| 12 | その画面がない端末で「Google Play update」をタップする | 開けないことを知らせるメッセージが表示される | 自動 | `googlePlayWidgetOpensPlayUpdate` 03 |

## アプリ情報

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 13 | 端末の設定でこのアプリの情報を開き、「アプリ内のその他の設定」をタップする | プライバシーポリシーのリンクが表示され、タップするとページが開く | 自動 | `appInfoLeadsToPrivacyPolicy` 01 02 03 |

## 端末の状態が変わったとき

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 14 | 折りたたみ端末を開く | ウィジェットが消えずに表示される | 自動 | `widgetStaysWhenTheDeviceChanges` 02 |
| 15 | 端末の言語を日本語に変える | ウィジェットの表示と読み上げ用の説明が日本語になり、タップするとシステム更新の画面が開く | 自動 | `widgetStaysWhenTheDeviceChanges` 03 04 05 |
| 16 | 内側の画面、縦の短い外側の画面、表示サイズや文字を大きくした画面で、「Android version」を標準サイズで見る | どの画面でも、バージョン、セキュリティパッチの日付、ビルド番号、APIレベルが表示される | 自動 | `defaultSizeShowsTheSameOnOtherDisplays` 02 04 06 08 |
