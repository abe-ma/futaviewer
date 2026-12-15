# ふたばビューア (futaviewer)

ふたばちゃんねる (may / img) の Android 向けビューア。

## 機能
- カタログ表示 (ホット順 = 勢順 / 作成順 = 新順)、may と img の切り替え
- スレッド閲覧 (引用行の色分け、引っ張って更新)
- 画像のみモード: スレ内の画像・動画をサムネ一覧 → フォトビューア (スワイプ・ピンチ/ダブルタップ拡大)
- ダウンロード: 1件 / スレ内全件。`Pictures/Futaba`、`Movies/Futaba` に保存 (権限不要)
- 対応形式: jpg / png / gif / mp4 / webm

投稿・NG・履歴などは未対応です。

## 動作環境
Android 10 (API 29) 以上。

## インストール (APK)
署名付き APK を [Releases](https://github.com/abe-ma/futaviewer/releases) で配布しています (Google Play では配布していません)。

1. 最新の Release から `futaviewer-<バージョン>.apk` をダウンロードして開く。
2. 「この提供元のアプリのインストールを許可」を求められたら、使っているブラウザ/ファイルアプリに対して許可する。
3. (任意) `sha256sum futaviewer-<バージョン>.apk` の結果を Release の `SHA256SUMS.txt` と比べる。
4. 更新は同じ鍵で署名されているので、新しい APK をそのまま上書きインストールできます。

無保証です ([LICENSE](LICENSE))。

## ビルド
JDK 17 と Android SDK (platform 37.2) が必要です。`local.properties` に `sdk.dir=<SDKのパス>` を書くか `ANDROID_HOME` を設定してください。

```
./gradlew testDebugUnitTest   # パーサのユニットテスト (実HTMLのfixture)
./gradlew assembleDebug       # app/build/outputs/apk/debug/futaviewer-<ver>-debug.apk
./gradlew assembleRelease     # 署名付き: ルートに keystore.properties が必要 (storeFile/storePassword/keyAlias/keyPassword)
```
`keystore.properties` が無いと release は署名なしになります。
