# Flywayマイグレーションツール導入 - 完了レポート

## 実装完了日
2025-11-04

## 目的

データベーススキーマのバージョン管理とマイグレーションツールの導入

**当初の要望**: Atlas導入
**調査結果**: AtlasはExposedを公式サポートしていない
**最終決定**: Flyway導入（実績豊富、Kotlin/Javaエコシステムで標準的）

## 実装内容

### 1. 依存関係の追加

```yaml
# module.yaml
dependencies:
  # Flyway Database Migration
  - org.flywaydb:flyway-core:10.21.0
  - org.flywaydb:flyway-database-postgresql:10.21.0
```

**バージョン**: 10.21.0 (2024年最新安定版)

### 2. マイグレーションファイル作成

**ディレクトリ構造**:
```
examples/ktor/
└── resources/
    └── db/
        └── migration/
            ├── V1__initial_schema.sql
            └── V2__add_update_triggers.sql
```

#### V1__initial_schema.sql
- Usersテーブル作成
- Todosテーブル作成（UUID主キー）
- Assignsテーブル作成
- 5個のインデックス作成

#### V2__add_update_triggers.sql
- `update_updated_at_column()` トリガー関数作成
- Usersテーブルのトリガー作成
- Todosテーブルのトリガー作成

### 3. FlywayMigration.kt作成

```kotlin
object FlywayMigration {
    fun migrate(jdbcUrl: String, username: String, password: String, clean: Boolean = false): Int
    fun info(jdbcUrl: String, username: String, password: String)
    fun validate(jdbcUrl: String, username: String, password: String)
}
```

**機能**:
- **migrate()**: マイグレーション実行
- **info()**: マイグレーション履歴表示
- **validate()**: マイグレーション検証

### 4. DatabaseFactory.kt更新

```kotlin
object DatabaseFactory {
    fun init(
        jdbcUrl: String = "jdbc:postgresql://localhost:5433/main",
        username: String = "ichien",
        password: String = "password",
        runMigration: Boolean = true
    )
}
```

**初期化フロー**:
1. Flywayでマイグレーション実行
2. HikariCPで接続プール作成
3. Exposedでデータベース接続確立

### 5. init.sql簡素化

**削除内容**:
- CREATE TABLE文
- CREATE INDEX文
- CREATE TRIGGER文
- トリガー関数定義

**保持内容**:
- UUID拡張機能有効化
- ichienユーザー作成
- 権限付与

## 動作確認結果

### テスト実行

```
Test run finished after 572 ms
[        17 tests found           ]
[        17 tests successful      ]
[         0 tests failed          ]
```

✅ 全17テスト成功

### Flywayマイグレーション履歴

```sql
SELECT * FROM flyway_schema_history;

 installed_rank | version |     description     | type |           script            |  checksum  | installed_by |        installed_on        | execution_time | success
----------------+---------+---------------------+------+-----------------------------+------------+--------------+----------------------------+----------------+---------
              1 | 1       | initial schema      | SQL  | V1__initial_schema.sql      | -216679924 | ichien       | 2025-11-04 17:05:11.622681 |             15 | t
              2 | 2       | add update triggers | SQL  | V2__add_update_triggers.sql | -881429403 | ichien       | 2025-11-04 17:05:11.651349 |              3 | t
```

✅ 2件のマイグレーション適用成功

### データベーステーブル

```sql
\dt

                List of relations
 Schema |         Name          | Type  | Owner
--------+-----------------------+-------+--------
 public | assigns               | table | ichien
 public | flyway_schema_history | table | ichien
 public | todos                 | table | ichien
 public | users                 | table | ichien
```

✅ 4テーブル作成（3テーブル + Flyway履歴テーブル）

## メリット

### 1. スキーマのバージョン管理

- マイグレーション履歴が`flyway_schema_history`テーブルで管理される
- どのマイグレーションがいつ適用されたか追跡可能
- チェックサムで改ざん検出

### 2. チーム開発に最適

- SQLファイルベースで明示的
- Git管理でマージ衝突が起きにくい
- レビューしやすい

### 3. 本番環境での安全性

- 適用済みマイグレーションは再実行されない（冪等性）
- トランザクション内で実行（PostgreSQL）
- 失敗時のロールバック

### 4. Kotlin/Exposedとの整合性

- Tables.ktとマイグレーションファイルの両方でスキーマ定義
- Exposedはスキーマを前提としてデータ操作
- マイグレーションファイルが真実の源

## 運用フロー

### 開発者のワークフロー

1. **スキーマ変更が必要な場合**
   ```bash
   # 新しいマイグレーションファイル作成
   touch resources/db/migration/V3__add_priority_column.sql
   ```

2. **SQLを記述**
   ```sql
   -- V3__add_priority_column.sql
   ALTER TABLE todos ADD COLUMN priority INTEGER DEFAULT 0 NOT NULL;
   CREATE INDEX idx_todos_priority ON todos(priority);
   ```

3. **Tables.ktを更新**
   ```kotlin
   object TodosTable : Table("todos") {
       val priority = integer("priority").default(0)
       // ...
   }
   ```

4. **テスト実行**
   ```bash
   ./amper test
   ```
   Flywayが自動的にマイグレーションを適用

5. **コミット**
   ```bash
   git add resources/db/migration/V3__add_priority_column.sql src/database/Tables.kt
   git commit -m "feat: Todosテーブルにpriorityカラムを追加"
   ```

### CI/CDパイプライン

```yaml
# .github/workflows/migration.yml
jobs:
  test-migration:
    runs-on: ubuntu-latest
    services:
      postgres:
        image: postgres:17-alpine
    steps:
      - uses: actions/checkout@v3
      - name: Run migration tests
        run: ./amper test
```

## トラブルシューティング

### マイグレーションファイルが見つからない

**症状**:
```
WARN  o.f.core.internal.command.DbValidate - No migrations found. Are your locations set up correctly?
```

**原因**: マイグレーションファイルが正しいディレクトリにない

**解決策**: `resources/db/migration/` にファイルを配置

### チェックサムエラー

**症状**:
```
ERROR: Migration checksum mismatch
```

**原因**: 適用済みマイグレーションファイルが変更された

**解決策**:
1. **開発環境**: データベースをクリーンして再マイグレーション
2. **本番環境**: 新しいマイグレーションファイルで修正（Versionを上げる）

**絶対にやってはいけないこと**:
- 適用済みマイグレーションファイルの変更
- `flyway_schema_history`テーブルの手動編集（特殊な場合を除く）

## 技術的な学び

### Flywayの命名規則

```
V{バージョン}__{説明}.sql

例:
V1__initial_schema.sql
V2__add_triggers.sql
V3__add_priority_column.sql
V4_1__hotfix_user_email.sql  # マイナーバージョン
```

**ルール**:
- `V`: バージョン管理マイグレーション（必須）
- バージョン番号: 数値または`X.Y.Z`形式
- `__`: ダブルアンダースコア（必須）
- 説明: スネークケースまたはキャメルケース

### Flywayのマイグレーション戦略

**Baseline Migration**:
既存のデータベースにFlywayを導入する場合、`baselineOnMigrate = true`を使用することで、現在の状態をベースラインとしてマイグレーション履歴を開始できます。

```kotlin
Flyway.configure()
    .baselineOnMigrate(true)  // 既存DBの場合ベースライン作成
    .baselineVersion("0")     // ベースラインバージョン
```

### Amperのリソースディレクトリ

Amperでは、リソースファイルは`src/main/resources`ではなく、**`resources/`**直下に配置します。

```
examples/ktor/
├── resources/          # ← Amperのリソースディレクトリ
│   └── db/
│       └── migration/
└── src/
    └── *.kt
```

## 比較: Exposed SchemaUtils vs Flyway

| 項目 | SchemaUtils.create() | Flyway |
|------|---------------------|--------|
| **使用目的** | 開発環境での迅速なプロトタイピング | 本番環境でのスキーマ管理 |
| **バージョン管理** | ❌ なし | ✅ あり |
| **マイグレーション履歴** | ❌ なし | ✅ flyway_schema_history |
| **チーム開発** | 🟡 衝突の可能性 | ✅ 衝突が起きにくい |
| **本番環境適用** | ⚠️ 非推奨 | ✅ 推奨 |
| **ロールバック** | ❌ 不可 | 🟡 手動（Pro版で自動） |

**推奨**:
- **開発環境**: Flyway（一貫性のため）
- **テスト環境**: Flyway
- **本番環境**: Flyway（必須）

## 次のステップ

### 短期

- [x] Flyway導入完了
- [x] 全テスト成功確認
- [x] ドキュメント作成

### 中期

- [ ] CI/CDパイプラインにマイグレーション検証を追加
- [ ] 本番環境へのマイグレーション手順書作成
- [ ] ロールバック手順の整備

### 長期

- [ ] Flyway Pro版の検討（自動ロールバック機能）
- [ ] マイグレーションのドライラン機能追加
- [ ] スキーマドリフト検出の自動化

## 参考リンク

### Flyway公式ドキュメント
- 公式サイト: https://flywaydb.org/
- Documentation: https://flywaydb.org/documentation/
- API Java: https://flywaydb.org/documentation/usage/api-java
- Naming Patterns: https://flywaydb.org/documentation/concepts/migrations#naming

### JetBrains Exposed
- 公式サイト: https://www.jetbrains.com/exposed/
- Documentation: https://www.jetbrains.com/help/exposed/home.html

### コミュニティリソース
- Stack Overflow: "Ktor + Exposed + Flyway"
- Medium: Kotlin backend service with database migrations

## まとめ

Flywayデータベースマイグレーションツールの導入が成功しました。

**達成したこと**:
- ✅ スキーマのバージョン管理
- ✅ マイグレーション履歴の追跡
- ✅ チーム開発対応
- ✅ 本番環境適用可能な構成

**技術スタック**:
- Flyway 10.21.0
- PostgreSQL 17-alpine
- JetBrains Exposed 0.61.0
- Ktor 3.0
- Amper (build tool)

**テスト結果**:
- 全17テスト成功
- 2件のマイグレーション適用成功
- flyway_schema_history テーブル作成確認

これにより、安全で信頼性の高いデータベーススキーマ管理が実現されました。
