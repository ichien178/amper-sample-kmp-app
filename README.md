Amperで作るサンプルKotlin Multiplatformアプリ
---

![img.png](img.png)

## プロジェクト構成

このプロジェクトは3つのモジュールから構成されています：

### 🖥️ Backend (Ktor Server)

Ktorを使用したサーバーサイドアプリケーション

**技術スタック:**
- **Ktor** - Kotlinネイティブな軽量Webフレームワーク
- **Exposed ORM** - Kotlin製のタイプセーフなORM
- **PostgreSQL** - リレーショナルデータベース
- **Flyway** - データベースマイグレーション
- **HikariCP** - 高性能コネクションプール
- **Kotest** - Kotlin製のテストフレームワーク

**主な機能:**
- REST API エンドポイント
- データベース接続とマイグレーション
- CORS設定
- エラーハンドリング
- JSON シリアライゼーション

### 📱 Android App (Jetpack Compose)

Jetpack Composeを使用したAndroidクライアントアプリケーション

**技術スタック:**
- **Jetpack Compose** - 宣言的UIフレームワーク
- **Material3** - Googleのデザインシステム
- **ViewModel** - アーキテクチャコンポーネント
- **Ktor Client** - HTTP通信
- **Coroutines** - 非同期処理

**主な機能:**
- Compose UIによる画面構築
- API通信（Backend連携）
- 状態管理（ViewModel）
- 非同期処理

### 🔧 CLI (Command Line Tool)

Cliktを使用したコマンドラインツール

**技術スタック:**
- **Clikt** - Kotlin製のCLIフレームワーク
- **Ktor Client** - HTTP通信
- **kotlinx.serialization** - JSON変換

**主な機能:**
- コマンドライン引数の処理
- API通信（Backend連携）
- JSON データの取得と表示

## 技術スタック

### ビルドツール
- **Amper** - JetBrains製の次世代ビルドツール
    - [公式ドキュメント](https://github.com/JetBrains/amper)
    - Gradleより簡素な設定ファイル（YAML形式）
    - マルチモジュール・マルチプラットフォーム対応

### 言語
- **Kotlin** - 表現力豊かで安全なプログラミング言語

### フレームワーク
- **Ktor** - サーバー/クライアント両方で使用
- **Jetpack Compose** - モダンなAndroid UI
- **Exposed** - Kotlin製ORM

### データベース
- **PostgreSQL** - 本番環境でも使える高機能RDB
- **Docker** - データベースのコンテナ化

## セットアップ方法

### 前提条件
- Java 17以上
- Docker & Docker Compose（Backend用）
- Android Studio（Android App用）

### Amperのインストール

```bash
curl -fsSL -o amper https://jb.gg/amper-latest-wrapper.sh && chmod +x amper && ./amper update -c
```

📖 **参考:** [Amper公式ドキュメント - CLI使用方法](https://github.com/JetBrains/amper/blob/release/0.8/docs/Usage.md#using-amper-from-the-command-line)

### データベースのセットアップ（Backend用）

```bash
docker-compose -f ./backend/db/docker-compose.yml up -d
```

## 動作確認方法

### 🖥️ Backend（Ktorサーバー）

```bash
# サーバー起動
./amper run --module backend
```

**アクセス:**
- サーバー: `http://localhost:8080`

### 📱 Android App

```bash
./amper run --module android-app
```

### 🔧 CLI

```bash
./amper run --module cli
```

## ディレクトリ構造

```
.
├── backend/              # Ktorサーバー
│   ├── module.yaml      # Amperモジュール設定
│   └── src/             # ソースコード
├── android-app/          # Androidアプリ
│   ├── module.yaml
│   └── src/
├── cli/                  # CLIツール
│   ├── module.yaml
│   └── src/
├── ai-docs/              # AI会話のドキュメント
├── project.yaml          # Amperプロジェクト設定
├── amper                 # Amperラッパースクリプト
└── README.md

```

## 参考リンク

### Amper
- [Amper公式リポジトリ](https://github.com/JetBrains/amper)
- [Amper Documentation](https://github.com/JetBrains/amper/blob/main/docs/Documentation.md)
- [Compose Multiplatform Examples](https://github.com/JetBrains/amper/tree/release/0.8/examples/compose-multiplatform)

### Kotlin
- [Kotlin公式ドキュメント](https://kotlinlang.org/docs/home.html)
- [Kotlin Playground](https://play.kotlinlang.org/)

### Ktor
- [Ktor公式サイト](https://ktor.io/)
- [Ktor Documentation](https://ktor.io/docs/welcome.html)

### Jetpack Compose
- [Compose公式ガイド](https://developer.android.com/compose)
- [Compose Samples](https://github.com/android/compose-samples)

