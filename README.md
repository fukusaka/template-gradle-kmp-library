template-gradle-kmp-library
------------------------------

Gradle でビルドする Kotlin Multiplatform ライブラリ (JVM + JS + Native) のテンプレートです。

* IntelliJ IDEA にて Kotlin + Library (JVM+JS+Native) を指定して作成したプロジェクトが元になっています
* buildSrc に共用処理を追加
* GitHub Packages にアップロードするワークフローを追加
* sample code を追加

構成
---

| 項目 | 内容 |
|---|---|
| Kotlin | 2.5.0 |
| Gradle | 9.9.4 (wrapper 同梱) |
| ビルドに必要な Java | 17 以上 |
| JVM ターゲット | 11 |
| JS | browser (テストに Chrome が必要) |
| Native | ビルドするホストに応じて `macosArm64` / `linuxX64` / `mingwX64` |

Kotlin 2.5.0 が `macosX64` に対応していないため、Intel Mac ではビルドできません。

使い方
---

ビルドとテスト

```bash
./gradlew build
```

ローカルの Maven リポジトリへの公開

```bash
./gradlew publishToMavenLocal
```

GitHub Packages への公開は、GitHub Actions の `CI` ワークフローを手動で実行します。
公開されるのは共通部分 (`hello-kmp`) と JVM、JS だけで、Native は対象外です。

テンプレートとして使うときは、次の箇所を書き換えてください。

* `settings.gradle.kts` の `rootProject.name`
* `build.gradle.kts` の `group`、`version`、`projectArtifactId`、GitHub Packages の URL

npm 依存の更新
---

`kotlin-js-store/yarn.lock` は Kotlin/JS のビルドとテストに使うツールのロックファイルです。
Dependabot alerts が出たときは、まず Kotlin のバージョンを上げてから、ロックファイルを作り直します。

```bash
rm kotlin-js-store/yarn.lock
```

```bash
./gradlew kotlinUpgradeYarnLock
```

それでも残るものは、`build.gradle.kts` の末尾にある `resolution` で修正版に固定しています。
Kotlin 側が対応したら、固定を外してください。

Kotlin Toolchain (旧 Amper) について
---

以前この README で紹介していた Amper は [Kotlin Toolchain](https://github.com/JetBrains/kotlin-toolchain) に改名されました。
2026 年 12 月時点では Alpha で、ライブラリの公開機能もプレビュー版のため、このテンプレートでは引き続き Gradle を使います。

参考
---
* [IntelliJ IDEA overview](https://www.jetbrains.com/help/idea/discover-intellij-idea.html)
* [Gradle User Manual](https://docs.gradle.org/current/userguide/userguide.html)
* [GitHub Actions](https://docs.github.com/ja/actions)
* [GitHub Packages](https://docs.github.com/ja/packages)
* [Publish a multiplatform library](https://kotlinlang.org/docs/mpp-publish-lib.html)
* [Kotlin Plugin for IDEA](https://plugins.jetbrains.com/plugin/6954-kotlin)
* [Kotlin Toolchain](https://kotlin-toolchain.org/)
