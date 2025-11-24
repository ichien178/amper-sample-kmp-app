# Exposed導入とTODOアプリ実装 - タスク管理

## タスク一覧

### Phase 1: ブランチ作成とドキュメント準備 ✅

- [x] ブランチ `ichien/setup-exposed-todo-app` を作成
- [x] `ai-docs/exposed-setup-design.md` を作成（要件定義・設計ドキュメント）
- [ ] `ai-docs/exposed-setup-task.md` を作成（このファイル）

### Phase 2: Docker環境の構築

- [ ] `examples/ktor/docker-compose.yml` を作成
  - PostgreSQL 17-alpineを使用
  - データベース名: main
  - ユーザー: ichien / パスワード: password
  - ポートマッピング: 5432:5432
  - ヘルスチェックの設定

- [ ] `examples/ktor/init.sql` を作成
  - Usersテーブルの作成
  - Todosテーブルの作成（id: UUID）
  - Assignsテーブルの作成
  - インデックスの作成
  - テストデータの投入（オプション）

- [ ] Docker環境の動作確認
  - `docker-compose up -d` で起動
  - `docker-compose ps` で状態確認
  - `docker-compose logs postgres` でログ確認
  - `psql`コマンドでDB接続テスト

### Phase 3: 依存関係の追加

- [ ] `examples/ktor/module.yaml` に以下を追加:
  ```yaml
  # Exposed関連
  - org.jetbrains.exposed:exposed-core:0.61.0
  - org.jetbrains.exposed:exposed-jdbc:0.61.0
  - org.jetbrains.exposed:exposed-dao:0.61.0
  - org.jetbrains.exposed:exposed-java-time:0.61.0

  # PostgreSQLドライバ
  - org.postgresql:postgresql:42.7.2

  # 接続プール
  - com.zaxxer:HikariCP:5.1.0
  ```

- [ ] テスト依存関係の追加:
  ```yaml
  # Kotest
  - io.kotest:kotest-runner-junit5:6.0.0
  - io.kotest:kotest-assertions-core:6.0.0
  - io.kotest:kotest-framework-engine:6.0.0

  # Testcontainers（オプション）
  - org.testcontainers:postgresql:1.19.0
  - org.testcontainers:testcontainers:1.19.0
  ```

- [ ] ビルド確認
  - `./amper build` を実行
  - 依存関係のダウンロード確認

### Phase 4: Exposedテーブル定義

- [ ] `examples/ktor/src/database/` ディレクトリを作成

- [ ] `examples/ktor/src/database/Tables.kt` を作成
  - パッケージ: `com.example.database`
  - TodosTableオブジェクト
    - id: UUID (PRIMARY KEY)
    - title: varchar(255)
    - description: text().nullable()
    - isCompleted: bool().default(false)
    - createdAt: timestamp()
    - updatedAt: timestamp()
    - createdBy: varchar(100)

  - UsersTableオブジェクト
    - id: integer().autoIncrement()
    - username: varchar(100).uniqueIndex()
    - email: varchar(255).uniqueIndex()
    - passwordHash: varchar(255)
    - createdAt: timestamp()
    - updatedAt: timestamp()

  - AssignsTableオブジェクト
    - id: integer().autoIncrement()
    - todoId: uuid().references(TodosTable.id)
    - userId: integer().references(UsersTable.id)
    - assignedAt: timestamp()

- [ ] データクラスの作成
  - TodoEntity
  - UserEntity
  - AssignEntity

### Phase 5: データベース接続設定

- [ ] `examples/ktor/src/database/DatabaseFactory.kt` を作成
  - パッケージ: `com.example.database`
  - HikariCPの設定
    - jdbcUrl: jdbc:postgresql://localhost:5432/main
    - username: ichien
    - password: password
    - maximumPoolSize: 10
    - minimumIdle: 2

  - `init()` 関数
    - Database.connect(HikariCP)
    - SchemaUtils.create() でテーブル作成

  - `dbQuery<T>()` サスペンド関数
    - Dispatchers.IOでトランザクション実行
    - Ktorの非同期処理との統合

- [ ] `examples/ktor/src/Application.kt` の更新
  - DatabaseFactory.init() の呼び出し
  - アプリケーション起動時のDB初期化

### Phase 6: CRUD操作の実装

- [ ] `examples/ktor/src/repository/` ディレクトリを作成

- [ ] `examples/ktor/src/repository/TodoRepository.kt` を作成
  - パッケージ: `com.example.repository`

  - Create操作
    - `createTodo(title, description, createdBy): UUID`
    - UUIDの自動生成
    - タイムスタンプの自動設定

  - Read操作
    - `getAllTodos(): List<TodoEntity>`
    - `getTodoById(id: UUID): TodoEntity?`
    - `getTodosByCreatedBy(username: String): List<TodoEntity>`

  - Update操作
    - `updateTodo(id, title, description, isCompleted): Boolean`
    - updated_atの自動更新

  - Delete操作
    - `deleteTodo(id: UUID): Boolean`

- [ ] 動作確認用の簡易テスト
  - Applicationにテスト用エンドポイントを追加
  - curlコマンドで動作確認

### Phase 7: テストの作成

- [ ] `examples/ktor/test/` ディレクトリの確認・作成

- [ ] `examples/ktor/test/repository/` ディレクトリを作成

- [ ] `examples/ktor/test/repository/TodoRepositoryTest.kt` を作成
  - Kotestのベーススペックを継承（例: FunSpec, StringSpec）

  - テストセットアップ
    - beforeEach: トランザクション開始
    - afterEach: テストデータクリーンアップ

  - Create操作のテスト
    - 正常系: TODOが作成できる
    - 必須フィールドのバリデーション

  - Read操作のテスト
    - 全件取得のテスト
    - ID指定取得のテスト
    - 存在しないIDのテスト（nullが返る）

  - Update操作のテスト
    - タイトル更新のテスト
    - 完了状態更新のテスト
    - updated_at更新のテスト

  - Delete操作のテスト
    - 削除成功のテスト
    - 存在しないIDの削除テスト

- [ ] テストの実行
  - `./amper test` を実行
  - すべてのテストがパスすることを確認

- [ ] テストカバレッジの確認
  - 主要な処理がテストされていることを確認

### Phase 8: ドキュメント更新と完了

- [ ] `ai-docs/exposed実装完了レポート.md` を作成
  - 実装内容のサマリー
  - 学んだこと
  - ハマったポイントと解決方法
  - 参考にしたリンク集
  - 次のステップの提案

- [ ] このタスクファイルを最終更新
  - すべてのチェックボックスを確認
  - 追加で行ったタスクがあれば記載

- [ ] README更新（オプション）
  - `examples/ktor/README.md` に使い方を追記
  - Docker環境のセットアップ手順
  - アプリケーションの起動方法

---

## 進捗状況

- **全体進捗**: 2/11タスク完了 (18%)
- **現在のフェーズ**: Phase 1
- **次のアクション**: Phase 2のDocker環境構築

## メモ・備考

### 実装時の注意点

1. **UUIDの扱い**
   - PostgreSQLのUUID型を使用
   - Kotlinでは `java.util.UUID` を使用
   - Exposedでは `uuid()` 関数を使用

2. **タイムスタンプの自動更新**
   - `createdAt` は INSERT時に自動設定
   - `updatedAt` は UPDATE時に自動更新
   - ExposedのDSLで `.defaultExpression()` を使用

3. **Ktorとの統合**
   - ExposedはブロッキングAPI
   - `withContext(Dispatchers.IO)` で非同期処理と統合
   - トランザクションは適切にスコープを区切る

4. **テストの書き方**
   - Kotestの `FunSpec` または `StringSpec` を使用
   - テストデータは各テスト後にクリーンアップ
   - Testcontainersを使う場合は起動時間に注意

### 参考リンク

- [Exposed Getting Started](https://github.com/JetBrains/Exposed/wiki/Getting-Started)
- [Exposed DSL API](https://github.com/JetBrains/Exposed/wiki/DSL)
- [Ktor Database Integration](https://ktor.io/docs/server-integrate-database.html)
- [HikariCP Configuration](https://github.com/brettwooldridge/HikariCP#configuration-knobs-baby)
- [Kotest Documentation](https://kotest.io/)

### トラブルシューティング

問題が発生した場合の対処法:

1. **依存関係の問題**
   - `./amper clean` でクリーン
   - `./amper build --refresh-dependencies` で再ビルド

2. **DB接続エラー**
   - Docker Composeが起動しているか確認
   - ポートが空いているか確認（`lsof -i :5432`）
   - 接続情報が正しいか確認

3. **テスト失敗**
   - テストデータがクリーンアップされているか確認
   - トランザクションが正しくロールバックされているか確認
   - ログを確認して詳細を調査

---

最終更新: 2025-11-04
