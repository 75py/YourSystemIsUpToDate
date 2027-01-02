# 更新しても残るべきもの

公開中の版を使っている人が、新しい版に更新したときに、どうなるべきかをまとめた表です。新規インストールからの動きは、[acceptance/CHECKLIST.md](../acceptance/CHECKLIST.md)にあります。ウィジェットや保存する設定を増やすときは、この表と試験も同じPRで直します。

- **自動**: GitHub Actionsの「Update tests」で毎回確かめます。結果と画面は[最新の結果](https://github.com/75py/YourSystemIsUpToDate/tree/acceptance-results-update)で見られます。
- 公開中の版も新しい版も、ソースからビルドして**試験用の鍵で署名したもの**です。Google Playが配るファイルと、本物の鍵での更新は、ここでは確かめていません。

| 番号 | 操作 | こうなるべき | 確認 | 試験と画面 |
| --- | --- | --- | --- | --- |
| 1 | 「Android version」をホーム画面に置いてから更新する | 同じ場所に残り、Androidのバージョン、セキュリティパッチの日付、ビルド番号、APIレベルが表示される。折りたたみ端末を開いても同じ | 自動 | `androidVersionWidgetStays` 01 02 03 |
| 2 | 更新したあとで「Android version」をタップする | システム更新の画面が開く | 自動 | `androidVersionWidgetStays` 04 |
| 3 | 「Google Play update」をホーム画面に置いてから更新する | 同じ場所に残り、同じ日付が表示される | 自動 | `googlePlayWidgetStays` 01 02 |
| 4 | 更新したあとで「Google Play update」をタップする | Google Playシステム アップデートの画面がない端末では、開けないことを知らせるメッセージが表示される | 自動 | `googlePlayWidgetStays` |
| 5 | 製品版を、Google Playから更新する | 1から4と同じ | 実機 | なし |
