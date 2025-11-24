# テーブル作成のKotlin/Exposed移行 - 実装完了レポート

## 概要

SQLベースのテーブル作成（init.sql）からKotlin/Exposedベースのテーブル作成に移行する作業が完了しました。

## 実装内容

### 1. Tables.kt の更新

**変更点**: インデックス定義の追加

- **TodosTable**に3つのインデックスを追加：
  - `created_by`: 作成者でのフィルタリング高速化
  - `is_completed`: 完了状態でのフィルタリング高速化
  - `created_at`: 日時ソートクエリ高速化

- **AssignsTable**に2つのインデックスを追加：
  - `todo_id`: TODOからのアサイン検索高速化
  - `user_id`: ユーザーからのアサイン検索高速化

```kotlin
init {
    index(isUnique = false, createdBy)
    index(isUnique = false, isCompleted)
    index(isUnique = false, createdAt)
}
```

**参考**: [Exposed Indices](https://github.com/JetBrains/Exposed/wiki/DataBase-and-DataSource#indices)

### 2. DatabaseFactory.kt の更新

**変更点**: トリガー作成ロジックをKotlinコードに統合

`init()`メソッド内の`transaction`ブロックで以下を実行：

1. **テーブル作成**: `SchemaUtils.create(TodosTable, UsersTable, AssignsTable)`
2. **トリガー関数作成**: `update_updated_at_column()`
3. **トリガー作成**:
   - `update_users_updated_at`: Usersテーブル用
   - `update_todos_updated_at`: Todosテーブル用

```kotlin
transaction(database) {
    SchemaUtils.create(TodosTable, UsersTable, AssignsTable)

    // トリガー関数の作成
    exec("""
        CREATE OR REPLACE FUNCTION update_updated_at_column()
        RETURNS TRIGGER AS $$
        BEGIN
            NEW.updated_at = CURRENT_TIMESTAMP;
            RETURN NEW;
        END;
        $$ LANGUAGE plpgsql;
    """.trimIndent())

    // トリガーの作成（Users, Todos）
    // ...
}
```

**ポイント**:
- `exec()`関数は`Transaction`のメンバー関数なので、トランザクションブロック内で直接呼び出す必要がある
- `CREATE OR REPLACE`により冪等性を確保
- `DROP TRIGGER IF EXISTS`で既存トリガーの衝突を回避

**参考**:
- [Exposed Transactions](https://github.com/JetBrains/Exposed/wiki/Transactions)
- [PostgreSQL Triggers](https://www.postgresql.org/docs/current/plpgsql-trigger.html)

### 3. init.sql の簡素化

**削除内容**:
- CREATE TABLE文（users, todos, assigns）
- CREATE INDEX文
- CREATE TRIGGER文
- トリガー関数定義（update_updated_at_column）
- テストデータの投入

**保持内容**:
- UUID拡張機能の有効化（`CREATE EXTENSION IF NOT EXISTS "uuid-ossp"`）
- ichienユーザーの作成
- 権限付与（`GRANT ALL PRIVILEGES`）
- デフォルト権限設定（`ALTER DEFAULT PRIVILEGES`）

```sql
-- PostgreSQL拡張機能の有効化（UUID生成用）
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ユーザーichienを作成
-- ...

-- 権限付与
GRANT ALL PRIVILEGES ON DATABASE main TO ichien;
GRANT ALL PRIVILEGES ON SCHEMA public TO ichien;

-- 将来作成されるテーブルとシーケンスにも権限を付与
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO ichien;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON SEQUENCES TO ichien;
```

## 動作確認結果

### テスト実行

✅ **Kotest テスト**: 17/17 テスト成功

```
Test run finished after 477 ms
[        17 tests found           ]
[        17 tests successful      ]
[         0 tests failed          ]
```

### データベース状態確認

✅ **テーブル**: 3テーブル作成確認
```
 Schema |  Name   | Type  | Owner
--------+---------+-------+--------
 public | assigns | table | ichien
 public | todos   | table | ichien
 public | users   | table | ichien
```

✅ **インデックス**: 10インデックス作成確認
```
assigns_pkey, assigns_todo_id, assigns_user_id
todos_pkey, todos_created_at, todos_created_by, todos_is_completed
users_pkey, users_email_unique, users_username_unique
```

✅ **トリガー**: 2トリガー作成確認
```
update_users_updated_at on users
update_todos_updated_at on todos
```

## メリット

### 1. コードベースの一貫性

- スキーマ定義がすべてKotlinコードに集約
- SQLとKotlinの二重管理が不要に

### 2. 型安全性の向上

- コンパイル時にスキーマの整合性チェック
- IDEの補完機能が利用可能

### 3. メンテナンス性の向上

- スキーマ変更時にKotlinコードのみ修正すればよい
- init.sqlはインフラ設定（ユーザー、権限）に専念

### 4. 開発体験の向上

- テーブル定義とビジネスロジックが近接
- Exposedの機能をフル活用可能

## 技術的な学び

### Exposedでのインデックス定義

```kotlin
init {
    index(isUnique = false, columnName)
}
```

テーブル定義の`init`ブロック内で`index()`メソッドを使用してインデックスを定義できます。

### トランザクション内でのSQL実行

```kotlin
transaction {
    exec("SQL文")
}
```

`exec()`は`Transaction`のメンバー関数であり、トランザクションブロック内でのみ使用可能です。

### updated_at自動更新のベストプラクティス

Exposedは標準でupdated_atの自動更新をサポートしていないため、PostgreSQLのトリガー機能を使用するのがベストプラクティスです。

## 次のステップ

ユーザーから「データベースのmigrateツールに https://github.com/ariga/atlas を採用しましょう」というリクエストがありました。

### Atlasについて

**Atlas**は、スキーママイグレーションツールで、以下の特徴があります：

- **宣言的スキーマ管理**: 現在の状態ではなく、あるべき状態を定義
- **自動マイグレーション生成**: スキーマの差分から自動的にマイグレーションSQLを生成
- **複数DB対応**: PostgreSQL, MySQL, SQLite, SQL Server等に対応
- **CI/CD統合**: GitHub Actionsなどと統合可能

**公式サイト**: https://atlasgo.io/

### 検討事項

1. **Exposedとの統合方法**
   - AtlasでスキーマをHCLで定義するか
   - ExposedのTable定義からAtlasスキーマを生成するか

2. **マイグレーション戦略**
   - 開発環境: SchemaUtils.create()を継続使用
   - 本番環境: Atlasでマイグレーション実行

3. **導入タイミング**
   - 新規ブランチで検証
   - 設計ドキュメント作成
   - POC実装

## ファイル変更サマリー

### 変更ファイル

- `examples/ktor/src/database/Tables.kt`: インデックス定義追加
- `examples/ktor/src/database/DatabaseFactory.kt`: トリガー作成ロジック追加
- `examples/ktor/init.sql`: テーブル作成削除、簡素化

### 影響範囲

- テーブル作成タイミング: Docker起動時 → アプリケーション起動時
- インデックス作成: SQL → Kotlin/Exposed
- トリガー作成: SQL → Kotlin/Exposed

### 後方互換性

✅ 既存のテストは全て成功
✅ Repository層のAPIに変更なし
✅ データベーススキーマ構造は同一

## まとめ

テーブル作成をinit.sqlからKotlin/Exposedに移行する作業が完了しました。全17テストが成功し、データベースの状態も期待通りであることを確認しました。

この変更により、スキーマ定義がKotlinコードに集約され、コードベースの一貫性とメンテナンス性が向上しました。

次のステップとして、Atlasマイグレーションツールの導入を検討します。
