# 更新の試験の結果(1.4.2から)

✅ 合格: 2件の試験のうち2件が成功しました。👤の1項目は自動では試せません。

公開中の1.4.2を入れて設定し、そこへ新しい版を上書きで入れて、残るべきものが残るかを試しました。どちらもソースからビルドし、**試験用の鍵で署名したもの**です。Google Playが配るファイルそのものではありません。

`main`, [run](https://github.com/75py/YourSystemIsUpToDate/actions/runs/53293762687)

## 「こう動くべき」の一覧
| 番号 | 操作 | こうなるべき | 結果 | 画面 |
| --- | --- | --- | --- | --- |
| 1 | 「Android version」をホーム画面に置いてから更新する | 同じ場所に残り、Androidのバージョン、セキュリティパッチの日付、ビルド番号、APIレベルが表示される。折りたたみ端末を開いても同じ | ✅ | <a href="androidVersionWidgetStays-01-before.png"><img src="androidVersionWidgetStays-01-before.png" width="130"></a> <a href="androidVersionWidgetStays-02-after.png"><img src="androidVersionWidgetStays-02-after.png" width="130"></a> <a href="androidVersionWidgetStays-03-unfolded.png"><img src="androidVersionWidgetStays-03-unfolded.png" width="130"></a> |
| 2 | 更新したあとで「Android version」をタップする | システム更新の画面が開く | ✅ | <a href="androidVersionWidgetStays-04-widget-tapped.png"><img src="androidVersionWidgetStays-04-widget-tapped.png" width="130"></a> |
| 3 | 「Google Play update」をホーム画面に置いてから更新する | 同じ場所に残り、同じ日付が表示される | ✅ | <a href="googlePlayWidgetStays-01-before.png"><img src="googlePlayWidgetStays-01-before.png" width="130"></a> <a href="googlePlayWidgetStays-02-after.png"><img src="googlePlayWidgetStays-02-after.png" width="130"></a> |
| 4 | 更新したあとで「Google Play update」をタップする | Google Playシステム アップデートの画面がない端末では、開けないことを知らせるメッセージが表示される | ✅ |  |
| 5 | 製品版を、Google Playから更新する | 1から4と同じ | 👤 人が確認 |  |

## 試験ごとの画面

### ✅ androidVersionWidgetStays

<img src="androidVersionWidgetStays-01-before.png" width="260" title="androidVersionWidgetStays-01-before">
<img src="androidVersionWidgetStays-02-after.png" width="260" title="androidVersionWidgetStays-02-after">
<img src="androidVersionWidgetStays-03-unfolded.png" width="260" title="androidVersionWidgetStays-03-unfolded">
<img src="androidVersionWidgetStays-04-widget-tapped.png" width="260" title="androidVersionWidgetStays-04-widget-tapped">

### ✅ googlePlayWidgetStays

<img src="googlePlayWidgetStays-01-before.png" width="260" title="googlePlayWidgetStays-01-before">
<img src="googlePlayWidgetStays-02-after.png" width="260" title="googlePlayWidgetStays-02-after">
