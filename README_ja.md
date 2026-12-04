# 見開きPDFユーティリティ (Android)

製品版は一般公開前です。2026-11-23時点の公開状況とXのテスト案内は[公開準備記録](docs/PRODUCTION_DISTRIBUTION_PLAN_2026-11-15.ja.md)を参照してください。

[![サイドロード試験公開 APK](https://img.shields.io/badge/GitHub%20Releases-%E8%A9%A6%E9%A8%93%E5%85%AC%E9%96%8B%20APK-blue?style=flat&logo=android&logoColor=white)](https://github.com/tyamada/MihirakiPDFUtility_Android/releases/tag/v1.2.17-sideload-test.1)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

Android向けの強力で直感的なPDFユーティリティアプリです。仕事・学業・提出書類のPDF整理や、**見開き（2ページスプレッド表示）**による自炊書籍・漫画の管理に最適です。

[**Webサイト (日本語)**](https://tyamada.github.io/MihirakiPDFUtility_Android/index_ja.html) | [**English Website**](https://tyamada.github.io/MihirakiPDFUtility_Android/) | [**English README (README.md)**](README.md)


## 動画ガイド

日本語と英語の動画ガイドです。YouTubeで開きます。

- [日本語の説明動画（5本・春日部つむぎ）](https://www.youtube.com/playlist?list=PLNNwgShEZ8RA)
- [英語の説明動画（5本）](https://www.youtube.com/playlist?list=PLa-QGEwHSDRo)

## サイドロード試験公開 APK（Pre-release）

Google Play を利用できない環境や直接 APK インストールを試したい方向けに、[GitHub Releases（`v1.2.17-sideload-test.1`）](https://github.com/tyamada/MihirakiPDFUtility_Android/releases/tag/v1.2.17-sideload-test.1) でサイドロード用 APK と `SHA256SUMS`・署名証明書フィンガープリントを試験公開しています。

- Google Play 版とは別のパッケージ ID（`com.takumayamada22.pdfutility.sideload`）を使用しているため、Play 版と共存できます。
- PDF 編集機能および無料こよみバッジはすべて同様に利用できます（任意の Play 応援購入・Play アプリ内更新は無効）。

## 最新リリース

版情報：<!-- current-app-version:start -->1.2.17 (33)<!-- current-app-version:end -->。1.2.17ではタイ語（`th`）のアプリUI・公開ページ・ストア掲載情報を追加し、1.2.16では保存候補名のPDF拡張子重複とツールバーの文字切れを修正しています。最新版JSONを検証してサンプル一覧を取得し、取得できない場合は保存済み一覧または同梱一覧を利用します。検証済みの取得済みPDFは保持します。無料のこよみバッジは2027年12月31日（日本時間）まで自動取得でき、取得済みは期限後も保持します。取得通知は手動で閉じ、アプリ情報から拡大画像と説明を確認できます。製品版 1.2.17（33）および全17ロケールのストア掲載情報（`ja-JP`, `en-US`, `ko-KR`, `zh-CN`, `zh-TW`, `zh-HK`, `th`, `de-DE`, `es-ES`, `fil`, `fr-FR`, `id`, `it-IT`, `ms`, `ne-NP`, `pt-BR`, `vi` — スマートフォン・7インチ／10インチタブレット用スクリーンショット完備）は、2026年12月4日（日本時間）に48か国・地域向けに Google Play で公開済みです。

同梱サンプル漫画は14言語・17言語地域区分×第1〜3話です。最新版オンライン一覧には日本語の第4話も含まれます（2026年11月28日時点で52冊）。追加作品はJSONの各項目の取得URLから読み込みます。地域名は原語と英語名を併記し、英語名順に表示します。第1話順／最新話順の選択は再起動後も保持します。

[配信報告書](docs/CLOSED_TEST_RELEASE_PROGRESS_1.2.9_25.ja.md) ／ [実機再確認手順](docs/CLOSED_TEST_DEVICE_CHECKLIST_1.2.9_25.ja.md)。

## 🚀 主な機能

| 機能 | 説明 |
| :--- | :--- |
| 📖 **見開き表示** | 2ページを横並びで表示。日本の書籍や漫画に合わせた「右開き（RTL）」にも完全対応しています。 |
| ✂️ **スマートページ分割** | 見開き1ページを2つのページに分割。垂直（左右）と水平（上下）の両方の分割方向をサポートします。 |
| 🔀 **ドラッグ＆ドロップ並べ替え** | サムネイルをドラッグするだけでページ順序を整理。直感的なインターフェースで編集が捗ります。 |
| ➕ **結合と追加** | 複数のPDFファイルを1つに結合したり、既存のPDFにページを追加したりできます。 |
| 🖥️ **アダプティブメニューとカスタマイズ** | 画面幅840dp以上の水平メニューバーと、小さい画面向けのカテゴリ別スクロール可能なボトムシートメニューの自動切り替え、およびオプションからのツールバーボタンカスタマイズ。 |
| 🔒 **セキュリティ＆プライバシー** | アプリ内プライバシーポリシー画面、パスワード保護、メタデータ編集、自動サニタイズ、ローカル監査ログ。 |
| 🌟 **インタラクティブチュートリアル** | 初回起動時の分かりやすいガイド画面。サンプルPDFの即時試用や、ヘルプからのいつでも再確認に対応。 |
| 🔍 **総合診断・ベンチマーク** | アプリ内で動的生成するテストPDFを活用した総合診断・ベンチマークテストの実行と、端末内ローカル監査ログ（24時間自動保持・外部送信なし）の確認が可能。 |
| 💻 **クロスデバイス対応** | スマートフォン、タブレット、折りたたみ端末、ChromeOS（デスクトップ環境）で快適に動作。 |
| 🔄 Play Store 更新確認 | 起動時の自動更新確認およびバージョン画面からの手動更新確認（レートリミット機能付き）、更新検出時のツールバーへの動的更新ボタン表示。 |

### 機能紹介

<img src="docs/images/feature-graphic-ja.png" alt="Feature Showcase" width="100%" style="margin: 20px 0; border-radius: 8px;">

### 画面イメージ

各デバイスでの動作例：

| デバイス | 表示 | 画像 |
| :--- | :--- | :--- |
| **スマートフォン** | 見開き表示 | <img src="docs/screenshots/smartphone/ja_phone_02_spread_landscape.png" width="300" height="auto" style="margin: 5px;"> |
| **タブレット** | ページ分割 | <img src="docs/screenshots/tablet_10/ja_tablet10_04_split_landscape.png" width="300" height="auto" style="margin: 5px;"> |
| **ChromeOS** | デスクトップUI | <img src="docs/screenshots/chromebook/ja_desktop_02_spread_landscape.png" width="300" height="auto" style="margin: 5px;"> |

## 🌐 多言語サポート

日本語、英語、韓国語、中国語（簡体字・繁体字台湾・繁体字香港）、ドイツ語、フランス語、スペイン語、ポルトガル語、イタリア語、ベトナム語、タガログ語（フィリピン語）、ネパール語、インドネシア語、マレー語、タイ語の15言語（17ロケール）に対応しています。

## サンプルPDF

アプリでお試しいただけるサンプルPDF（マンガ）をダウンロードできます：

最新版一覧は14言語・17言語地域区分×第1〜3話と、日本語の第4話を合わせた52冊です（2026年11月28日時点）。オフライン時の同梱フォールバックは従来の51冊です。スペイン／中南米、ブラジル／ポルトガル、台湾／香港を区別して選べます。香港版は標準書面語で、口語の広東語版ではありません。取得時にサイズとSHA-256を検証し、旧PDFは保持します。

第4話は現在、日本語版のみ公開されています。オンラインで「サンプルPDF」を開くと一覧を再取得します。

[サンプルPDFのダウンロード](https://tyamada.github.io/manga-prompt-kit/samples/ja/)

### サンプルPDFのライセンス (CC BY 4.0)

『ためし部』第1〜3話および日本語版第4話
© 2026 こまいろ日和

本作品のうち、公開者が著作権その他の許諾対象となる権利を有する部分を、[Creative Commons 表示 4.0 国際（CC BY 4.0）](https://creativecommons.org/licenses/by/4.0/)で提供します。

再利用時は、作品名、作者名「こまいろ日和」、原作品の公開元、ライセンスへのリンクを表示し、変更した場合はその旨を明示してください。

本作品は、文章・画像の制作および翻訳に生成AIを使用しています。フォントなど第三者に権利がある素材には、それぞれのライセンスが適用されます。著作権等による保護を受けない部分の利用を、この表示によって制限するものではありません。

## 技術スタック

*   **UI**: Jetpack Compose (Material 3)
*   **アーキテクチャ**: MVVM (ViewModel, StateFlow)
*   **PDF処理**: [PdfBox-Android](https://github.com/TomRoush/PdfBox-Android)
*   **言語**: Kotlin

## 開発者向けセットアップ

### 開発環境とビルド・インストール

- JDK 21（Gradle DaemonはJetBrains製JDK 21を使用。未導入時はGradleのtoolchain resolverが取得します）
- Android SDK Platform 36、Build Tools 36.0.0、Platform Tools
- Android Studioで開く場合は、このリポジトリのGradle/AGPバージョンに対応する版を使用してください。
- SDKはAndroid StudioのSDK Manager、または[公式のコマンドラインツール](https://developer.android.com/tools/sdkmanager)で導入します。SDKライセンスへの同意が必要です。

```bash
git clone https://github.com/tyamada/MihirakiPDFUtility_Android.git
cd MihirakiPDFUtility_Android
# JAVA_HOMEはJDK 21、ANDROID_HOMEは自身のAndroid SDKディレクトリに設定
sdkmanager "platforms;android-36" "build-tools;36.0.0" "platform-tools"
sdkmanager --licenses
./gradlew assembleDebug lintPlayDebug lintSideloadDebug testPlayDebugUnitTest testSideloadDebugUnitTest
# USBデバッグを許可した端末、または起動済みエミュレータ1台にインストール
./gradlew installPlayDebug
```

Windowsでは`gradlew.bat`を使用します。SDKの場所は`ANDROID_HOME`、または追跡対象外の`local.properties`の`sdk.dir=/absolute/path/to/Android/sdk`で指定します。Android Studioではプロジェクトを開いてGradle Sync後、Runを実行できます。Android 8.0（API 26）以上が必要です。

Debug APKの出力先は`app/build/outputs/apk/play/debug/app-play-debug.apk`（サイドロード版は`app/build/outputs/apk/sideload/debug/app-sideload-debug.apk`）です。Debugは自動生成の開発用鍵で署名され、作者の秘密鍵は不要です。Play版と署名が異なるため、同じアプリIDで上書きできません。試験用端末を使用してください。

### Release署名

自分の配布用鍵を作成します。作者の鍵は公開・配布しません。

```bash
keytool -genkeypair -v -keystore /absolute/private/path/release-key.jks -alias release -keyalg RSA -keysize 3072 -validity 10000
```

パスワードは対話入力します。追跡対象外の`local.properties`に以下を追加してください（パスワード欄は自分の値に置換）。

```properties
signing.storeFile=/absolute/private/path/release-key.jks
signing.storePassword=YOUR_STORE_PASSWORD
signing.keyAlias=release
signing.keyPassword=YOUR_KEY_PASSWORD
```

`./gradlew bundlePlayRelease`で`app/build/outputs/bundle/playRelease/app-play-release.aab`を生成します（サイドロード版APKは`./gradlew assembleSideloadRelease`で`app/build/outputs/apk/sideload/release/app-sideload-release.apk`を生成）。鍵・パスワード・`local.properties`・署名済み成果物をGitへ登録しないでください。補助Pythonスクリプトの依存は必要に応じて`requirements-play-console.txt`を参照してください。通常のアプリビルドにPlay Console認証は不要です。

## ライセンス

Apache License 2.0

## リリースおよびドキュメント更新ルール

App Bundle ビルド前に、最新の仕様に合わせて `README.md`、`LICENSE`、`docs/*.html`、`store_listing/metadata*.txt` を更新するルールが設定されています。詳細は [RELEASE_RULES.md](RELEASE_RULES.md) を参照してください。Gradle (`preBundleDocumentationCheck`) によりビルド前の自動検証が行われます。

### サンプルPDFの配布

従来の51件のサンプル漫画PDFは制作資料リポジトリの固定[GitHub Release](https://tyamada.github.io/manga-prompt-kit/samples/ja/)から配布します。旧アプリ向けのGitHub Pages上のPDFと既存URLは維持します。[移行・検証記録](docs/SAMPLE_PDF_RELEASE_MIGRATION.ja.md)を参照してください。


[2026-11-12 配布先移行・検証記録](docs/SAMPLE_PDF_DISTRIBUTION_MIGRATION_20261112.ja.md)

[サンプルv2の実装・検証記録](docs/SAMPLE_PDF_V2_UPDATE.ja.md)

サンプル案内の更新手順：https://github.com/tyamada/manga-prompt-kit/blob/main/docs/sample-download-maintenance.md
