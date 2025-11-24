# todos-ssk CLI コマンド - タスク一覧

## ✅ 完了したタスク

- [x] ブランチ作成: `ichien/cli-todos-command`
- [x] 要件定義ドキュメント作成: `ai-docs/ichien-cli-todos-command/design.md`
- [x] タスク分割ドキュメント作成: `ai-docs/ichien-cli-todos-command/task.md`

## 📋 実装タスク

### Phase 1: 環境セットアップ

- [ ] **Task 1.1**: `cli/module.yaml` に依存関係を追加
  - Clikt: `com.github.ajalt.clikt:clikt:5.0.1`
  - Ktor Client Core: `io.ktor:ktor-client-core`
  - Ktor Client CIO: `io.ktor:ktor-client-cio`
  - Ktor Client Content Negotiation: `io.ktor:ktor-client-content-negotiation`
  - Ktor Serialization kotlinx JSON: `io.ktor:ktor-serialization-kotlinx-json`
  - kotlinx.serialization JSON: `org.jetbrains.kotlinx:kotlinx-serialization-json`

### Phase 2: データモデル実装

- [ ] **Task 2.1**: `cli/src/models/Todo.kt` を作成
  - `Todo` データクラスを定義
    - プロパティ: id, title, description, isCompleted, createdAt, updatedAt, createdBy
    - `@Serializable` アノテーションを付与
  - `TodoResponse` データクラスを定義
    - プロパティ: todos (List<Todo>), count (Int)
    - `@Serializable` アノテーションを付与

### Phase 3: HTTP クライアント実装

- [ ] **Task 3.1**: `cli/src/client/TodoClient.kt` を作成
  - `TodoClient` クラスを実装
  - Ktor HttpClient の初期化
    - CIO エンジンを使用
    - ContentNegotiation プラグインで JSON サポート
  - `suspend fun fetchTodos(url: String): TodoResponse` 関数を実装
    - HTTP GET リクエストを送信
    - レスポンスを `TodoResponse` にデシリアライズ
  - エラーハンドリング
    - ネットワークエラー
    - HTTP エラー（4xx, 5xx）
    - JSON パースエラー

### Phase 4: CLI コマンド実装

- [ ] **Task 4.1**: `cli/src/main.kt` を更新
  - Clikt の `CliktCommand` を継承したコマンドクラスを作成
  - コマンド名: `todos-ssk`
  - オプション定義:
    - `--url` または `-u`: サーバーURL（デフォルト: `http://0.0.0.0:8080/api/todos`）
  - `run()` メソッドを実装
    - `TodoClient` を使って TODO を取得
    - 結果を整形して表示
  - `main()` 関数で `runBlocking` を使用してコマンドを実行

- [ ] **Task 4.2**: TODO 表示フォーマットの実装
  - ヘッダー: `Total TODOs: {count}`
  - 各 TODO の表示:
    - インデックス番号
    - タイトル
    - 説明
    - 完了ステータス（✅ または ⬜）
    - 作成者
    - 作成日時

### Phase 5: テストと動作確認

- [ ] **Task 5.1**: ビルドの確認
  - `./amper run :cli` でビルドが通ることを確認

- [ ] **Task 5.2**: サーバーが起動していることを確認
  - `curl http://0.0.0.0:8080/api/todos` でレスポンスを確認

- [ ] **Task 5.3**: 基本動作のテスト
  - デフォルト URL でのデータ取得を確認
  - TODO が正しく表示されることを確認

- [ ] **Task 5.4**: オプションのテスト
  - `--url` オプションでカスタム URL を指定して動作確認
  - `--help` でヘルプが表示されることを確認

- [ ] **Task 5.5**: エラーケースのテスト
  - サーバーが起動していない場合のエラーメッセージ確認
  - 不正な URL を指定した場合の動作確認

### Phase 6: ドキュメント作成

- [ ] **Task 6.1**: 実装ドキュメントを作成
  - `ai-docs/ichien-cli-todos-command/implementation.md` を作成
  - 実装の詳細を記録
  - 学んだことをまとめる
  - 使用例を記載

- [ ] **Task 6.2**: コミット前の最終確認
  - コードフォーマットの確認
  - 不要なファイルが含まれていないか確認
  - ユーザーにコミット内容を提示して確認を求める

## 📝 メモ

### Amper での依存関係追加方法

`module.yaml` の `dependencies` セクションに追加:

```yaml
product: jvm/app

dependencies:
  - com.github.ajalt.clikt:clikt:5.0.1
  - io.ktor:ktor-client-core:2.3.7
  - io.ktor:ktor-client-cio:2.3.7
  - io.ktor:ktor-client-content-negotiation:2.3.7
  - io.ktor:ktor-serialization-kotlinx-json:2.3.7
```

### Kotlin Coroutines について

- Ktor Client は suspend 関数を使用するため、`runBlocking` でラップする必要がある
- `main()` 関数内で `runBlocking { ... }` を使用

### 参考リンク

- [Clikt - Quick Start](https://ajalt.github.io/clikt/quickstart/)
- [Ktor Client - Making requests](https://ktor.io/docs/client-requests.html)
- [Ktor Client - Content negotiation](https://ktor.io/docs/client-serialization.html)
