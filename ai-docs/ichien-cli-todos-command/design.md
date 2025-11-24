# todos-ssk CLI コマンド - 要件定義

## 概要

サーバー（`http://0.0.0.0:8080/api/todos`）からTODOデータを取得して表示するCLIコマンド `todos-ssk` を実装します。

## 目的

- Kotlin で CLI アプリケーション開発のベストプラクティスを学ぶ
- Ktor Client を使った HTTP 通信の実装を経験する
- Clikt ライブラリを使った CLI 引数パースの実装を学ぶ
- kotlinx.serialization を使った JSON デシリアライズを習得する

## 技術スタック

### ビルドツール
- **Amper**: Gradle の代わりに使用（プロジェクトの方針に従う）

### 使用ライブラリ

1. **Clikt** (CLI フレームワーク)
   - バージョン: 5.0.1（最新安定版）
   - 用途: コマンドライン引数の解析、ヘルプメッセージの生成
   - 公式ドキュメント: https://ajalt.github.io/clikt/
   - 選定理由:
     - kotlinx-cli は廃止予定（deprecated）でメンテナンスされていない
     - Kotlin Multiplatform 対応
     - 直感的で洗練された API
     - アクティブにメンテナンスされている

2. **Ktor Client** (HTTP クライアント)
   - 用途: HTTP GET リクエストの送信
   - 公式ドキュメント: https://ktor.io/docs/client-requests.html
   - エンジン: CIO（Coroutine-based I/O）

3. **kotlinx.serialization** (JSON シリアライゼーション)
   - 用途: JSON レスポンスのデシリアライズ
   - ContentNegotiation プラグインで JSON サポートを有効化

## 機能要件

### 基本機能

1. **TODO リスト取得**
   ```bash
   todos-ssk
   ```
   - デフォルトで `http://0.0.0.0:8080/api/todos` にアクセス
   - TODO の一覧を見やすく表示

2. **カスタム URL 指定（オプション）**
   ```bash
   todos-ssk --url http://localhost:8080/api/todos
   ```
   - `--url` または `-u` オプションで接続先を変更可能

3. **ヘルプ表示**
   ```bash
   todos-ssk --help
   ```
   - Clikt が自動生成するヘルプメッセージを表示

### API レスポンス形式

サーバーからのレスポンス:
```json
{
  "todos": [
    {
      "id": "8a42189e-21f4-4d96-ace4-08ba8777b782",
      "title": "aaaa",
      "description": "ttt",
      "isCompleted": false,
      "createdAt": "2025-11-24T07:09:02.393611Z",
      "updatedAt": "2025-11-24T07:09:02.393611Z",
      "createdBy": "android-user"
    }
  ],
  "count": 2
}
```

### 表示フォーマット

```
Total TODOs: 2

[1] aaaa
    Description: ttt
    Status: ⬜ Not completed
    Created by: android-user
    Created at: 2025-11-24T07:09:02.393611Z

[2] cccc
    Description: bbbb
    Status: ⬜ Not completed
    Created by: android-user
    Created at: 2025-11-24T07:08:56.069601Z
```

完了済みの場合は `✅ Completed` と表示

## 非機能要件

### エラーハンドリング

1. **ネットワークエラー**
   - サーバーに接続できない場合、わかりやすいエラーメッセージを表示
   - 例: "Error: Cannot connect to http://0.0.0.0:8080/api/todos"

2. **JSON パースエラー**
   - レスポンスが期待する形式でない場合のエラーメッセージ
   - 例: "Error: Invalid response format from server"

3. **HTTP エラー**
   - 4xx, 5xx エラーの適切な処理
   - ステータスコードとメッセージを表示

### コード品質

- Kotlin のコーディング規約に従う
- 適切な関数分割（責務の分離）
- データクラスの活用
- suspend 関数の適切な使用

## アーキテクチャ

### ファイル構成（予定）

```
cli/
├── module.yaml          # 依存関係定義
└── src/
    ├── main.kt          # エントリーポイント、CLIコマンド定義
    ├── models/
    │   └── Todo.kt      # データモデル
    └── client/
        └── TodoClient.kt # HTTP クライアントのラッパー
```

### レイヤー分離

1. **Presentation Layer (main.kt)**
   - Clikt コマンドクラスの定義
   - ユーザー入力の受け取り
   - 結果の整形と表示

2. **Domain Layer (models/)**
   - データモデルの定義
   - ビジネスロジック（もしあれば）

3. **Infrastructure Layer (client/)**
   - HTTP 通信の実装
   - Ktor Client の設定
   - JSON デシリアライゼーション

## 実装の制約

- Amper を使用するため、`module.yaml` で依存関係を管理
- プロジェクトの方針に従い、実装中の情報は `ai-docs/` 配下に保存
- コミット前に必ず確認を求める

## 参考ドキュメント

- [Clikt 公式ドキュメント](https://ajalt.github.io/clikt/)
- [Ktor Client ドキュメント](https://ktor.io/docs/client-requests.html)
- [Ktor Content Negotiation](https://ktor.io/docs/client-serialization.html)
- [kotlinx.serialization ガイド](https://github.com/Kotlin/kotlinx.serialization)
- [Amper プロジェクト](https://github.com/JetBrains/amper)
