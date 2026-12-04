# App Bundle ビルド前ルール (Release & Documentation Rules)

App Bundle (`bundleRelease` 等) をビルドする前に、アプリケーションの最新の仕様・機能変更・バージョン情報に合わせて、以下のドキュメント、メタデータ、**多言語翻訳項目**、および**ヘルプ画面（使い方ガイド）**を必ず最新の状態に更新・検証してください。

## 📋 更新・確認対象項目

1. **ドキュメント・README**
   - [`README.md`](README.md) (英語版 README / 機能紹介 / サンプル等)
   - [`README_ja.md`](README_ja.md) (日本語版 README / 主な機能等)
   - [`LICENSE`](LICENSE) (ライセンス条項・著作権表示の確認)

2. **Webサイトドキュメント (`docs/*.html`)**
   - `docs/index.html` / `docs/index_ja.html` および各言語版（de, es, fr, in, ko, ne, pt, tl, vi, zh, zh_tw）
   - `docs/privacy.html` / `docs/privacy_ja.html` 等のプライバシーポリシー
   - `docs/support.html` / `docs/support_ja.html` 等のサポートページ

3. **ストア掲載情報 メタデータ (`store_listing/metadata*.txt`)**
   - [`store_listing/metadata_ja.txt`](store_listing/metadata_ja.txt) (日本語ストア用タイトル・短い説明・詳細説明)
   - [`store_listing/metadata_en.txt`](store_listing/metadata_en.txt) (英語ストア用タイトル・短い説明・詳細説明)
   - `docs/store_listing/metadata_ja.txt` / `docs/store_listing/metadata_en.txt`

4. **🌐 未翻訳項目の確認ルール (Translation Completeness Check)**
   - App Bundle ビルド前に、全対応言語（14言語）において、以下の未翻訳項目・プレースホルダーがないことを確認してください。
     - **アプリ内文字列リソース**: `app/src/main/res/values-*/strings.xml` に不足しているキーがないこと、`TODO` や未翻訳の項目がないこと。
     - **ストア説明文**: メタデータファイル（`metadata_*.txt`）の全言語版が最新機能に対応していること。
     - **Webページ**: `docs/*.html` の各言語版が正しく同期されていること。

5. **📖 ヘルプ画面・使い方ガイドの更新ルール (Help Screen Update Rule)**
   - App Bundle ビルド前に、アプリ内ヘルプ画面（`PdfHelpDialog` / `res/values/strings.xml` の `help_*` 文字列リソース）が、新しい機能（余白カット、オプション設定、診断機能、ローカル監査ログ、複数デバイス対応等）を含めた最新の仕様を正確に反映していることを確認・更新してください。

6. **🌐 翻訳漏れ・未翻訳項目の確認ルール (Translation Leak & Missing Key Verification)**
   - App Bundle ビルド前に、全14言語の `strings.xml` を走査し、英語のデフォルト文字列がそのまま残留していないか、あるいは `TODO` などのプレースホルダーが残っていないかを検証してください。

7. **♿ アクセシビリティ診断ルール (Accessibility Audit Rule)**
   - App Bundle ビルド前に、すべてのインタラクティブ要素（IconButton、Switch、Button等）に適切な `contentDescription` が設定されていること、およびアクセシビリティ要件（タッチターゲットサイズ 48dp 以上、コントラスト要件等）を満たしているかを Android Lint (`./gradlew lintDebug`) を用いて検証してください。

---

## 🚀 アプリ公開後ルール (Post-Release README & GitHub Pages Rule)

Google Play でアプリの新バージョン・ストア掲載情報・配信地域拡大が**公開（審査通過・配信開始）**された場合、または GitHub Releases でサイドロード版等を公開した場合は、速やかに以下の公開ドキュメントを最新状態へ更新してください。

1. **README（`README.md` / `README_ja.md`）の更新**
   - 公開済みバージョン番号・リリース状況（「審査中」→「公開済み」への更新）、配信国・地域数、主要な変更点、対応言語一覧、サイドロード APK リンク等を現状と一致させる。
2. **GitHub Pages（`docs/*.html`）の更新**
   - `docs/index.html` / `docs/index_ja.html` および各言語版ページ（`index_*.html` / `privacy_*.html` / `support_*.html`）の公開リンク・対応言語切替・サンプル PDF 案内・機能説明等を最新状態へ同期する。
3. **検証とデプロイ確認**
   - `python3 scripts/validate_public_pages.py`、`python3 scripts/verify_sample_release_assets.py`、`python3 scripts/update_docs_and_listings.py` を実行してエラーがないことを確認する。
   - `main` ブランチへコミット・プッシュ後、GitHub Pages のビルド成功（`status: built`）および公開ページの表示（HTTP 200）を確認する。

---

## ✅ プッシュ前ルール (Pre-Push Local CI Python Verification Rule)

`git push` を実行する前に、必ずローカルで GitHub Actions（`.github/workflows/ci.yml`）と同一の **Python 検証・ユニットテスト全 13 項目** を実行し、すべてエラー 0（終了コード 0）で通過することを確認してください。出力を省略してエラーを見落とさないよう、`set -e` 下で全項目を確実に検証すること。

```bash
set -e
python3 scripts/validate_localized_strings.py
python3 scripts/validate_plurals.py
python3 scripts/audit_english_residue.py
python3 scripts/validate_store_metadata.py
python3 scripts/validate_public_pages.py
python3 scripts/verify_sample_release_assets.py
python3 -m unittest discover -s scripts -p 'test_sample_public_catalog.py'
python3 -m unittest discover -s scripts -p 'test_sample_pdf_inputs.py'
python3 -m unittest discover -s scripts -p 'test_capture_store_screenshots.py'
python3 -m unittest discover -s scripts -p 'test_review_store_screenshots.py'
python3 scripts/update_docs_and_listings.py
python3 -m unittest discover -s scripts -p 'test_run_device_tests_and_save.py'
python3 -m unittest discover -s scripts -p 'test_update_docs_and_listings.py'
```

---

## ⚙️ 自動検証ルール (Gradle Task)

Gradleビルドシステムには、App Bundleのビルド前（`bundle` タスク実行時）に自動的に実行される検証タスク `preBundleDocumentationCheck` が組み込まれています。

- 必須ドキュメント、メタデータファイル、全14言語の翻訳リソース（`strings.xml`）、およびアプリ内ヘルプ画面の定義キーの存在と整合性を検証します。
- **翻訳キー完全性自動検証 (Localization Parity Rule)**: App Bundle (`bundleRelease` 等) のビルド前に、すべてのサポート対象非英語ロケール（`values-[lang]/strings.xml`）とベース英語（`values/strings.xml`）の間で 100% の翻訳キー完全一致（パリティ）を自動検証します。不足キーがある場合はビルドを中断します。
- 更新漏れを防ぐためのビルド前チェックとして機能します。

## 🛠️ 開発者向け診断・ロギング仕様 (Testing & Diagnostics)

- **Diagnostic Logger (`AppLogger`)**: レンダリング時間、メモリ使用量、およびアプリケーションイベントをメモリ内のローリングバッファに記録します。
- **Testing & Diagnostics Screen**: 「設定 → 診断」からアクセス可能であり、リアルタイムのメモリ使用量および直近のアプリケーションログを表示します。
