# Exposed導入とTODOアプリ実装 - 完了レポート

## 📋 プロジェクト概要

Kotlin製ORMライブラリ「Exposed」をKtorアプリケーションに導入し、PostgreSQLを使用したTODOアプリケーションのCRUD操作を実装しました。

**実装期間**: 2025-11-04
**ブランチ**: `ichien/setup-exposed-todo-app`
**対象ディレクトリ**: `examples/ktor`

---

## ✅ 実装した機能

### 1. Docker環境の構築

#### docker-compose.yml
- PostgreSQL 17-alpine の実行環境
- データベース名: `main`
- ユーザー: `ichien` / パスワード: `password`
- ポート: `5432:5432`
- ヘルスチェック機能付き

#### init.sql
- 3つのテーブル作成（Users, Todos, Assigns）
- インデックスの設定
- `updated_at`自動更新のためのトリガー関数
- テストデータの投入

### 2. 依存関係の追加

`module.yaml` に以下を追加:

```yaml
# Exposed ORM
- org.jetbrains.exposed:exposed-core:0.61.0
- org.jetbrains.exposed:exposed-jdbc:0.61.0
- org.jetbrains.exposed:exposed-dao:0.61.0
- org.jetbrains.exposed:exposed-java-time:0.61.0

# PostgreSQL
- org.postgresql:postgresql:42.7.2

# Connection Pool
- com.zaxxer:HikariCP:5.1.0

# Kotest (test-dependencies)
- io.kotest:kotest-runner-junit5:6.0.0
- io.kotest:kotest-assertions-core:6.0.0
- io.kotest:kotest-framework-engine:6.0.0
```

### 3. Exposedテーブル定義

**ファイル**: `src/database/Tables.kt`

- `TodosTable`: UUIDをPKとするTODOテーブル
- `UsersTable`: ユーザー情報テーブル
- `AssignsTable`: TODO-User関連テーブル
- 各テーブルに対応するEntityクラス

**ポイント**:
- `uuid().autoGenerate()` でUUIDの自動生成
- `timestamp().defaultExpression(CurrentTimestamp)` でタイムスタンプの自動設定
- `uniqueIndex()` でユニーク制約
- `references()` で外部キー制約

### 4. データベース接続設定

**ファイル**: `src/database/DatabaseFactory.kt`

- HikariCPによる接続プール管理
  - 最大接続数: 10
  - 最小アイドル接続数: 2
  - 接続タイムアウト: 30秒
- 環境変数による設定の上書き対応
- `dbQuery<T>()` サスペンド関数でKtorとの統合

**重要な設計判断**:
```kotlin
suspend fun <T> dbQuery(block: suspend () -> T): T =
    newSuspendedTransaction(Dispatchers.IO) { block() }
```

Dispatchers.IOを使用することで、ブロッキングなDB操作をKtorのメインイベントループから分離し、パフォーマンスを保証。

### 5. CRUD操作の実装

**ファイル**: `src/repository/TodoRepository.kt`

実装したメソッド:

| メソッド | 説明 |
|---------|------|
| `createTodo()` | 新規TODO作成（UUID自動生成） |
| `getAllTodos()` | 全件取得（作成日時降順） |
| `getTodoById()` | ID指定取得 |
| `getTodosByCreatedBy()` | ユーザー名でフィルタリング |
| `getTodosByCompletionStatus()` | 完了状態でフィルタリング |
| `updateTodo()` | 部分更新（nullを渡したフィールドは更新しない） |
| `deleteTodo()` | 削除 |
| `deleteAllTodos()` | 全削除（テスト用） |

**特徴**:
- すべてのメソッドがsuspend関数
- Exposed DSL APIを使用した型安全なクエリ
- ResultRowからEntityへの変換を内部で処理

### 6. テストコードの実装

**ファイル**: `test/repository/TodoRepositoryTest.kt`

Kotestの`FunSpec`スタイルを使用して、以下をテスト:

- **Create操作**:
  - 新規TODO作成
  - descriptionがnullの場合

- **Read操作**:
  - 全件取得
  - ID指定取得
  - 存在しないIDの処理
  - 作成者フィルタリング
  - 完了状態フィルタリング

- **Update操作**:
  - タイトル、説明、完了状態の個別更新
  - 複数フィールドの同時更新
  - 存在しないIDの処理

- **Delete操作**:
  - 削除処理
  - 存在しないIDの処理
  - 全削除

- **統合テスト**:
  - CRUD操作を組み合わせた総合テスト

**テストの特徴**:
```kotlin
beforeEach {
    transaction {
        TodosTable.deleteAll()
    }
}
```
各テスト前にデータをクリーンアップして、テストの独立性を確保。

### 7. Application.ktの更新

アプリケーション起動時にデータベースを初期化:

```kotlin
fun Application.module() {
    // データベースの初期化
    DatabaseFactory.init()

    configureRouting()
}
```

---

## 🎓 学んだこと

### 1. Exposed DSL APIの基本

#### テーブル定義
```kotlin
object TodosTable : Table("todos") {
    val id = uuid("id").autoGenerate()
    val title = varchar("title", 255)
    val isCompleted = bool("is_completed").default(false)
    override val primaryKey = PrimaryKey(id)
}
```

- Tableオブジェクトでスキーマを定義
- カラム型は型安全に定義（uuid, varchar, bool等）
- デフォルト値やnullable、制約も簡潔に記述可能

#### CRUD操作

**INSERT**:
```kotlin
TodosTable.insert {
    it[title] = "タイトル"
    it[description] = "説明"
}[TodosTable.id] // 挿入したidを返す
```

**SELECT**:
```kotlin
TodosTable.selectAll()
    .where { TodosTable.id eq someId }
    .map { row -> /* マッピング */ }
```

**UPDATE**:
```kotlin
TodosTable.update({ TodosTable.id eq someId }) {
    it[title] = "新しいタイトル"
}
```

**DELETE**:
```kotlin
TodosTable.deleteWhere { TodosTable.id eq someId }
```

### 2. KtorとExposedの統合パターン

Exposedは同期的なJDBCライブラリですが、Ktorは非同期フレームワーク。この2つを統合するためのパターン:

```kotlin
suspend fun <T> dbQuery(block: suspend () -> T): T =
    newSuspendedTransaction(Dispatchers.IO) { block() }
```

**なぜこれが必要か**:
- Exposedのトランザクションはブロッキング操作
- Dispatchers.IOを使用することで、専用のスレッドプールで実行
- Ktorのメインイベントループをブロックしない
- サスペンド関数として公開することで、呼び出し側は通常のコルーチンとして扱える

### 3. HikariCPの設定

接続プールの重要な設定項目:

```kotlin
maximumPoolSize = 10        // 最大接続数
minimumIdle = 2             // 最小アイドル接続数
connectionTimeout = 30_000  // 接続タイムアウト
idleTimeout = 600_000       // アイドルタイムアウト
maxLifetime = 1_800_000     // 最大ライフタイム
```

**学び**:
- 接続プールは適切に設定しないとリソース枯渇やパフォーマンス劣化を引き起こす
- 環境（開発/本番）に応じて調整が必要
- ヘルスチェッククエリ（`SELECT 1`）で接続の有効性を確認

### 4. Kotestの便利な機能

#### FunSpecスタイル
```kotlin
class TodoRepositoryTest : FunSpec({
    test("テストケース名") {
        // テストコード
    }
})
```

- シンプルで読みやすい
- `beforeSpec`, `beforeEach`, `afterEach` でライフサイクル管理
- サスペンド関数を直接テストできる

#### Matchers
```kotlin
todos shouldHaveSize 3
todo shouldNotBe null
todo.isCompleted shouldBe true
todos.shouldBeEmpty()
```

- 自然言語に近い読みやすいアサーション
- 豊富なマッチャーが用意されている

### 5. PostgreSQLのUUID型

```sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE TABLE todos (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    ...
);
```

- UUIDを使用することで、分散環境でも一意性を保証
- Kotlinでは`java.util.UUID`型として扱う
- Exposedでは`uuid()`カラム型を使用

### 6. トリガーによる自動更新

```sql
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_todos_updated_at
    BEFORE UPDATE ON todos
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
```

- アプリケーション側で`updated_at`を更新する必要がない
- データベース側で保証されるため、直接SQLで更新しても正しく動作

---

## 🔍 技術的なハイライト

### 1. 型安全なクエリビルダー

Exposedの最大の利点は、コンパイル時に型チェックされること:

```kotlin
// コンパイルエラー: 型が一致しない
TodosTable.insert {
    it[title] = 123 // エラー！titleはString型
}

// コンパイルエラー: 存在しないカラム
TodosTable.insert {
    it[nonExistentColumn] = "value" // エラー！
}
```

### 2. 部分更新の実装

`updateTodo()`では、nullを渡したフィールドは更新しないという仕様:

```kotlin
suspend fun updateTodo(
    id: UUID,
    title: String? = null,
    description: String? = null,
    isCompleted: Boolean? = null
): Boolean = dbQuery {
    TodosTable.update({ TodosTable.id eq id }) {
        title?.let { newTitle -> it[TodosTable.title] = newTitle }
        description?.let { newDesc -> it[TodosTable.description] = newDesc }
        isCompleted?.let { newStatus -> it[TodosTable.isCompleted] = newStatus }
    }
}
```

これにより、REST APIで`PATCH`リクエストを実装する際に便利。

### 3. テストの独立性

各テストケースが独立して実行できるよう、`beforeEach`でクリーンアップ:

```kotlin
beforeEach {
    transaction {
        TodosTable.deleteAll()
    }
}
```

これにより:
- テストの実行順序に依存しない
- 並列実行も可能（テーブルが分離されていれば）
- デバッグが容易

---

## 🚀 動作確認方法

### 1. Docker環境の起動

```bash
cd examples/ktor
docker-compose up -d
```

PostgreSQLが起動し、初期化スクリプトが実行されます。

### 2. テストの実行

```bash
./amper test
```

すべてのテストが green になることを確認します。

### 3. アプリケーションの起動

```bash
./amper run
```

アプリケーションが起動し、データベースに接続されます。

### 4. データベースの確認

```bash
# PostgreSQLに接続
docker exec -it server-side-kotlin-learning-ktor-postgres psql -U ichien -d main

# テーブル一覧を表示
\dt

# TODOを確認
SELECT * FROM todos;

# ユーザーを確認
SELECT * FROM users;
```

---

## 📚 参考リンク集

### Exposed公式ドキュメント
- [Exposed GitHub](https://github.com/JetBrains/Exposed)
- [Exposed Wiki - Getting Started](https://github.com/JetBrains/Exposed/wiki/Getting-Started)
- [Exposed Wiki - DSL](https://github.com/JetBrains/Exposed/wiki/DSL)
- [Exposed Wiki - DAO API](https://github.com/JetBrains/Exposed/wiki/DAO)
- [Exposed Wiki - Transactions](https://github.com/JetBrains/Exposed/wiki/Transactions)
- [Exposed Releases](https://github.com/JetBrains/Exposed/releases)

### Ktor公式ドキュメント
- [Ktor - Integrate a database](https://ktor.io/docs/server-integrate-database.html)
- [Ktor - Creating HTTP APIs](https://ktor.io/docs/creating-http-apis.html)

### HikariCP
- [HikariCP GitHub](https://github.com/brettwooldridge/HikariCP)
- [HikariCP Configuration](https://github.com/brettwooldridge/HikariCP#configuration-knobs-baby)

### Kotest
- [Kotest公式サイト](https://kotest.io/)
- [Kotest - Testing Styles](https://kotest.io/docs/framework/testing-styles.html)
- [Kotest - Matchers](https://kotest.io/docs/assertions/matchers.html)

### PostgreSQL
- [PostgreSQL公式ドキュメント](https://www.postgresql.org/docs/)
- [PostgreSQL UUID Functions](https://www.postgresql.org/docs/current/uuid-ossp.html)

### Kotlin Coroutines
- [Kotlin Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [Coroutine Context and Dispatchers](https://kotlinlang.org/docs/coroutine-context-and-dispatchers.html)

---

## 🎯 次のステップ

### 短期的な改善

1. **REST APIの実装**
   - Ktorのルーティングを追加
   - JSON シリアライゼーション（kotlinx.serialization）
   - CRUD操作のエンドポイント実装

2. **バリデーションの追加**
   - タイトルの長さチェック
   - 必須フィールドの検証
   - カスタムバリデーションルール

3. **エラーハンドリングの改善**
   - カスタム例外クラスの定義
   - エラーレスポンスの統一
   - ロギングの強化

4. **ページネーション**
   - `limit()`と`offset()`の実装
   - カーソルベースページング
   - ページ情報のレスポンス

### 中期的な機能追加

5. **認証・認可**
   - JWT認証の実装
   - パスワードハッシュ化（BCrypt）
   - ロールベースアクセス制御

6. **検索機能**
   - タイトルや説明での全文検索
   - 複数条件でのフィルタリング
   - ソート機能

7. **Assignsテーブルの活用**
   - ユーザーへのTODOアサイン機能
   - アサイン一覧の取得
   - アサイン通知機能

8. **テストカバレッジの向上**
   - 統合テストの追加
   - APIエンドポイントのテスト
   - エラーケースのテスト

### 長期的な拡張

9. **マイグレーション管理**
   - Flywayの導入
   - バージョン管理されたスキーマ変更

10. **パフォーマンス最適化**
    - インデックスの最適化
    - クエリのプロファイリング
    - キャッシュ層の追加（Redis）

11. **監視・ロギング**
    - メトリクスの収集（Prometheus）
    - 分散トレーシング（OpenTelemetry）
    - 構造化ロギング

12. **CI/CDパイプライン**
    - GitHub Actionsの設定
    - 自動テスト実行
    - Dockerイメージのビルド

---

## 📊 プロジェクト統計

| 項目 | 詳細 |
|------|------|
| 作成ファイル数 | 9ファイル |
| コード行数 | 約800行（コメント含む） |
| テストケース数 | 19ケース |
| 使用ライブラリ | Exposed 0.61.0, Ktor 3.x, HikariCP 5.1.0, Kotest 6.0.0 |
| データベース | PostgreSQL 17-alpine |

---

## 💡 まとめ

このプロジェクトを通じて、Kotlin製ORMライブラリ「Exposed」の基本的な使い方を習得しました。

**成果**:
- ✅ Docker環境でのPostgreSQL構築
- ✅ Exposedによる型安全なデータベース操作
- ✅ Ktorとの非同期統合
- ✅ HikariCPによる接続プール管理
- ✅ Kotestによる包括的なテスト

**重要な学び**:
- Exposedは型安全で、SQLを書くよりもKotlinらしいコードが書ける
- Kotlinのコルーチンとの統合により、非同期処理も自然に記述できる
- テストファーストで実装することで、品質の高いコードが書ける

Exposedは、Kotlinでサーバーサイド開発を行う際の強力なツールであることを実感しました。次は、このベースの上にREST APIを実装し、実際に動作するTODOアプリケーションを完成させていきます！

---

**作成日**: 2025-11-04
**作成者**: Claude + ichien
