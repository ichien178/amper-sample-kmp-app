# Exposed導入とTODOアプリ実装 - 設計ドキュメント

## 1. プロジェクト概要

このドキュメントは、Kotlin製ORMライブラリ「Exposed」をKtorアプリケーションに導入し、TODOアプリケーションを実装するための設計書です。

### 1.1 目的

- Exposed ORMライブラリの導入と基本的な使い方の習得
- PostgreSQLデータベースとの連携
- CRUD操作の実装
- Kotestを使用したテストの作成

### 1.2 参考リンク

- [Exposed公式ドキュメント](https://github.com/jetbrains/exposed)
- [Exposed Wiki](https://github.com/JetBrains/Exposed/wiki)
- [Ktor - Integrate a database](https://ktor.io/docs/server-integrate-database.html)
- [Kotest公式ドキュメント](https://kotest.io/)

## 2. 技術スタック

| 項目 | 技術/バージョン | 説明 |
|------|----------------|------|
| ビルドツール | Amper | Gradle代替のKotlin向けビルドツール |
| Webフレームワーク | Ktor 3.x | 非同期Kotlinフレームワーク |
| ORM | Exposed 0.61.0 | JetBrains製のKotlin ORM |
| データベース | PostgreSQL 17 | リレーショナルデータベース |
| コネクションプール | HikariCP 5.1.0 | 高速なJDBC接続プール |
| テストフレームワーク | Kotest 6.x | Kotlin向けテストフレームワーク |
| テストコンテナ | Testcontainers | Dockerベースのテスト環境 |

## 3. データベース設計

### 3.1 ER図

```
┌─────────────────┐         ┌──────────────────┐         ┌─────────────────┐
│   Users         │         │   Assigns        │         │   Todos         │
├─────────────────┤         ├──────────────────┤         ├─────────────────┤
│ id (PK)         │◄────────┤ user_id (FK)     │         │ id (PK, UUID)   │
│ username        │         │ todo_id (FK)     ├────────►│ title           │
│ email           │         │ id (PK)          │         │ description     │
│ password_hash   │         │ assigned_at      │         │ is_completed    │
│ created_at      │         └──────────────────┘         │ created_at      │
│ updated_at      │                                       │ updated_at      │
└─────────────────┘                                       │ created_by      │
                                                          └─────────────────┘
```

### 3.2 テーブル定義

#### 3.2.1 Todosテーブル

| カラム名 | データ型 | 制約 | 説明 |
|---------|---------|------|------|
| id | UUID | PRIMARY KEY | 主キー（UUID） |
| title | VARCHAR(255) | NOT NULL | TODOのタイトル |
| description | TEXT | NULL | TODOの詳細説明 |
| is_completed | BOOLEAN | NOT NULL DEFAULT false | 完了フラグ |
| created_at | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP | 作成日時 |
| updated_at | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP | 更新日時（自動更新） |
| created_by | VARCHAR(100) | NOT NULL | 作成者のユーザー名 |

#### 3.2.2 Usersテーブル

| カラム名 | データ型 | 制約 | 説明 |
|---------|---------|------|------|
| id | SERIAL | PRIMARY KEY | 主キー（自動採番） |
| username | VARCHAR(100) | NOT NULL UNIQUE | ユーザー名 |
| email | VARCHAR(255) | NOT NULL UNIQUE | メールアドレス |
| password_hash | VARCHAR(255) | NOT NULL | パスワードハッシュ |
| created_at | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP | 作成日時 |
| updated_at | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP | 更新日時（自動更新） |

#### 3.2.3 Assignsテーブル

| カラム名 | データ型 | 制約 | 説明 |
|---------|---------|------|------|
| id | SERIAL | PRIMARY KEY | 主キー（自動採番） |
| todo_id | UUID | NOT NULL FOREIGN KEY | TODOのID（外部キー） |
| user_id | INTEGER | NOT NULL FOREIGN KEY | ユーザーのID（外部キー） |
| assigned_at | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP | アサイン日時 |

## 4. アーキテクチャ設計

### 4.1 ディレクトリ構成

```
examples/ktor/
├── module.yaml                    # Amper設定ファイル
├── docker-compose.yml             # PostgreSQL環境設定
├── init.sql                       # DB初期化スクリプト
├── src/
│   ├── Application.kt             # アプリケーションエントリーポイント
│   ├── Routing.kt                 # ルーティング定義
│   ├── database/
│   │   ├── Tables.kt              # Exposedテーブル定義
│   │   └── DatabaseFactory.kt    # DB接続・初期化
│   └── repository/
│       └── TodoRepository.kt      # TODOのCRUD操作
├── test/
│   └── repository/
│       └── TodoRepositoryTest.kt  # TODOリポジトリのテスト
└── resources/
    ├── application.yaml           # Ktor設定
    └── logback.xml                # ロギング設定
```

### 4.2 レイヤー構成

```
┌──────────────────────────────────┐
│      Application Layer           │  <- Application.kt, Routing.kt
│      (Ktor Routes & Handlers)    │
├──────────────────────────────────┤
│      Repository Layer            │  <- TodoRepository.kt
│      (Business Logic & CRUD)     │
├──────────────────────────────────┤
│      Database Layer              │  <- Tables.kt, DatabaseFactory.kt
│      (Exposed ORM)               │
├──────────────────────────────────┤
│      Connection Pool             │  <- HikariCP
├──────────────────────────────────┤
│      JDBC Driver                 │  <- PostgreSQL Driver
├──────────────────────────────────┤
│      PostgreSQL Database         │
└──────────────────────────────────┘
```

## 5. Exposed統合設計

### 5.1 DSL vs DAO

Exposedには2つのAPIがあります：

1. **DSL API**（推奨）
   - SQLに近い記述
   - 型安全なクエリビルダー
   - 柔軟性が高い

2. **DAO API**
   - オブジェクト指向的
   - Active Recordパターン
   - より簡潔な記述

今回は**DSL API**を採用します。理由：
- SQLの学習にもなる
- 複雑なクエリにも対応しやすい
- Kotlinらしい型安全な記述が可能

### 5.2 トランザクション管理

Exposedのトランザクションは `transaction` ブロック内で実行します：

```kotlin
transaction {
    // DB操作
}
```

Ktorの非同期処理との統合には、専用のDispatcherを使用：

```kotlin
suspend fun <T> dbQuery(block: suspend () -> T): T =
    withContext(Dispatchers.IO) {
        transaction { block() }
    }
```

### 5.3 接続設定

HikariCPを使用した接続プール設定：

- **最大接続数**: 10
- **最小アイドル接続数**: 2
- **接続タイムアウト**: 30秒
- **アイドルタイムアウト**: 600秒

## 6. CRUD操作設計

### 6.1 Create - TODO作成

```kotlin
suspend fun createTodo(
    title: String,
    description: String?,
    createdBy: String
): UUID
```

- 新しいTODOを作成
- UUIDを自動生成
- 作成日時・更新日時は自動設定

### 6.2 Read - TODO取得

```kotlin
// 全件取得
suspend fun getAllTodos(): List<TodoEntity>

// ID指定取得
suspend fun getTodoById(id: UUID): TodoEntity?

// ユーザー別取得
suspend fun getTodosByCreatedBy(username: String): List<TodoEntity>
```

### 6.3 Update - TODO更新

```kotlin
suspend fun updateTodo(
    id: UUID,
    title: String?,
    description: String?,
    isCompleted: Boolean?
): Boolean
```

- タイトル、説明、完了状態を更新可能
- updated_atは自動更新

### 6.4 Delete - TODO削除

```kotlin
suspend fun deleteTodo(id: UUID): Boolean
```

## 7. テスト設計

### 7.1 テスト戦略

- **単体テスト**: リポジトリ層のCRUD操作
- **統合テスト**: 実際のPostgreSQLを使用（Testcontainers）
- **テストフレームワーク**: Kotest

### 7.2 テストケース

1. **Create操作**
   - 正常にTODOが作成できること
   - 必須フィールドが正しく保存されること
   - UUIDが自動生成されること

2. **Read操作**
   - 全件取得が正常に動作すること
   - ID指定で取得できること
   - 存在しないIDの場合nullが返ること

3. **Update操作**
   - タイトルが更新できること
   - 完了状態が更新できること
   - updated_atが更新されること

4. **Delete操作**
   - TODOが削除できること
   - 存在しないIDの場合falseが返ること

### 7.3 テストデータのクリーンアップ

各テストケース実行後、テストデータをクリーンアップします：

```kotlin
afterEach {
    transaction {
        Todos.deleteAll()
    }
}
```

## 8. セキュリティ考慮事項

### 8.1 SQLインジェクション対策

- Exposedの型安全なDSLを使用することで、SQLインジェクションを防止
- 生のSQLは使用しない

### 8.2 パスワード管理

- パスワードはハッシュ化して保存（BCryptを推奨）
- 平文パスワードは保存しない

### 8.3 接続情報の管理

- データベース接続情報は環境変数で管理
- Git管理対象から除外（.env等）

## 9. パフォーマンス考慮事項

### 9.1 接続プーリング

- HikariCPによる効率的な接続管理
- 適切なプールサイズの設定

### 9.2 インデックス

必要に応じて以下のインデックスを作成：

```sql
CREATE INDEX idx_todos_created_by ON todos(created_by);
CREATE INDEX idx_todos_is_completed ON todos(is_completed);
CREATE INDEX idx_assigns_todo_id ON assigns(todo_id);
CREATE INDEX idx_assigns_user_id ON assigns(user_id);
```

### 9.3 N+1問題の回避

- 必要に応じてJOINを使用
- Exposedの `innerJoin()`, `leftJoin()` を活用

## 10. 今後の拡張性

### 10.1 機能拡張の余地

- [ ] ページネーション機能
- [ ] 検索・フィルタリング機能
- [ ] タグ機能の追加
- [ ] 優先度・期限の追加
- [ ] コメント機能

### 10.2 技術的拡張

- [ ] マイグレーションツールの導入（Flyway/Liquibase）
- [ ] キャッシュ層の追加（Redis）
- [ ] 読み取り専用レプリカの活用
- [ ] 監視・メトリクスの追加

## 11. まとめ

このドキュメントでは、Exposed ORMを使用したTODOアプリケーションの設計について詳述しました。

**重要なポイント**:
1. Exposed DSL APIを使用した型安全なDB操作
2. HikariCPによる効率的な接続管理
3. Ktorの非同期処理との適切な統合
4. Kotestによる包括的なテスト
5. セキュリティとパフォーマンスへの配慮

次のステップとして、`exposed-setup-task.md`に記載されたタスクを順次実行していきます。
