# Flyway導入実装ガイド

## 決定事項

**選択**: Flyway（選択肢C）

**理由**:
- ✅ Kotlin/Javaエコシステムで実績豊富
- ✅ シンプルなAPI、学習コスト低
- ✅ Ktor + Exposedとの組み合わせ事例が豊富
- ✅ 本番環境での信頼性が高い

## Flywayとは

**公式サイト**: https://flywaydb.org/
**GitHub**: https://github.com/flyway/flyway

Flywayは、データベーススキーマのバージョン管理とマイグレーションを行うOSSツールです。

### 主な特徴

1. **シンプル**: SQLファイルベースでマイグレーション管理
2. **信頼性**: 2010年から開発、広く採用されている
3. **バージョン管理**: マイグレーションの順序と状態を追跡
4. **ロールバック**: 有償版で提供（Community版では手動）
5. **CI/CD統合**: コマンドラインツールとしても使用可能

### バージョン管理の仕組み

Flywayは`flyway_schema_history`テーブルでマイグレーションの履歴を管理：

```sql
SELECT * FROM flyway_schema_history;

installed_rank | version | description       | type | script                        | checksum    | installed_by | installed_on        | execution_time | success
---------------+---------+-------------------+------+-------------------------------+-------------+--------------+---------------------+----------------+---------
1              | 1       | initial schema    | SQL  | V1__initial_schema.sql        | 1234567890  | ichien       | 2025-11-04 12:00:00 | 45             | true
2              | 2       | add indexes       | SQL  | V2__add_indexes.sql           | 9876543210  | ichien       | 2025-11-04 13:00:00 | 12             | true
```

## アーキテクチャ設計

### ディレクトリ構造

```
examples/ktor/
├── src/
│   ├── main/
│   │   ├── resources/
│   │   │   └── db/
│   │   │       └── migration/
│   │   │           ├── V1__initial_schema.sql
│   │   │           ├── V2__add_triggers.sql
│   │   │           └── V3__add_indexes.sql (今後追加)
│   │   └── kotlin/
│   │       └── com/example/
│   │           ├── database/
│   │           │   ├── Tables.kt
│   │           │   ├── DatabaseFactory.kt (Flyway統合)
│   │           │   └── FlywayMigration.kt (新規)
│   │           └── ...
│   └── test/
│       └── ...
├── module.yaml (Flyway依存関係追加)
└── ...
```

### マイグレーションファイル命名規則

Flywayは以下の命名規則に従います：

```
V{バージョン}__{説明}.sql

例:
V1__initial_schema.sql
V2__add_triggers.sql
V3__add_user_status_column.sql
V4__create_audit_log_table.sql
```

**命名ルール**:
- `V`: バージョン管理されたマイグレーション（必須）
- `{バージョン}`: 数値（1, 2, 3...）またはセマンティック（1.0, 1.1, 2.0...）
- `__`: ダブルアンダースコア（必須）
- `{説明}`: スネークケースまたはキャメルケース
- `.sql`: SQL拡張子

**特殊なプレフィックス**:
- `V`: バージョン管理マイグレーション
- `U`: Undoマイグレーション（Pro版のみ）
- `R`: リピータブルマイグレーション（毎回実行）

## 実装方針

### Phase 1: 依存関係の追加

#### module.yamlの更新

```yaml
# module.yaml
product:
  type: jvm/app
  platforms: [jvm]

dependencies:
  # Ktor
  - io.ktor:ktor-server-core:3.0.2
  - io.ktor:ktor-server-netty:3.0.2

  # Exposed
  - org.jetbrains.exposed:exposed-core:0.61.0
  - org.jetbrains.exposed:exposed-jdbc:0.61.0
  - org.jetbrains.exposed:exposed-dao:0.61.0
  - org.jetbrains.exposed:exposed-java-time:0.61.0

  # Database
  - org.postgresql:postgresql:42.7.2
  - com.zaxxer:HikariCP:5.1.0

  # Flyway（追加）
  - org.flywaydb:flyway-core:10.21.0
  - org.flywaydb:flyway-database-postgresql:10.21.0

test-dependencies:
  - io.kotest:kotest-runner-junit5:5.9.1
  - io.kotest:kotest-assertions-core:5.9.1
  - io.kotest:kotest-framework-engine:5.9.1

settings:
  jvm:
    mainClass: com.example.ApplicationKt
```

**Flywayバージョン**: 10.21.0（2024年最新安定版）

**参考**: https://flywaydb.org/documentation/usage/api-java

### Phase 2: 初回マイグレーションファイル作成

現在のスキーマ（Tables.ktで定義されているもの）を元に、初回マイグレーションを作成します。

#### V1__initial_schema.sql

```sql
-- ============================================
-- V1: 初期スキーマ作成
-- ============================================
-- 作成日: 2025-11-04
-- 説明: users, todos, assignsテーブルの作成
-- ============================================

-- Usersテーブル
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Todosテーブル
CREATE TABLE todos (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100) NOT NULL
);

-- Assignsテーブル
CREATE TABLE assigns (
    id SERIAL PRIMARY KEY,
    todo_id UUID NOT NULL REFERENCES todos(id) ON DELETE CASCADE,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- インデックス作成
CREATE INDEX idx_todos_created_by ON todos(created_by);
CREATE INDEX idx_todos_is_completed ON todos(is_completed);
CREATE INDEX idx_todos_created_at ON todos(created_at);
CREATE INDEX idx_assigns_todo_id ON assigns(todo_id);
CREATE INDEX idx_assigns_user_id ON assigns(user_id);
```

#### V2__add_update_triggers.sql

```sql
-- ============================================
-- V2: updated_at自動更新トリガー追加
-- ============================================
-- 作成日: 2025-11-04
-- 説明: users, todosテーブルのupdated_at自動更新
-- ============================================

-- トリガー関数の作成
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Usersテーブルのトリガー
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Todosテーブルのトリガー
CREATE TRIGGER update_todos_updated_at
    BEFORE UPDATE ON todos
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
```

### Phase 3: FlywayMigration.ktの作成

```kotlin
package com.example.database

import org.flywaydb.core.Flyway
import org.slf4j.LoggerFactory

/**
 * Flywayマイグレーション管理
 *
 * データベーススキーマのバージョン管理とマイグレーションを行います。
 *
 * Flywayは以下のマイグレーションファイルを自動検出します：
 * - 場所: src/main/resources/db/migration/
 * - 命名規則: V{バージョン}__{説明}.sql
 *
 * 参考:
 * - Flyway Documentation: https://flywaydb.org/documentation/
 * - Flyway API Java: https://flywaydb.org/documentation/usage/api-java
 */
object FlywayMigration {
    private val logger = LoggerFactory.getLogger(FlywayMigration::class.java)

    /**
     * Flywayマイグレーションを実行
     *
     * @param jdbcUrl JDBC接続URL
     * @param username データベースユーザー名
     * @param password データベースパスワード
     * @param clean クリーンフラグ（開発環境のみtrueを許可）
     * @return マイグレーション結果
     */
    fun migrate(
        jdbcUrl: String,
        username: String,
        password: String,
        clean: Boolean = false
    ): Int {
        logger.info("Starting Flyway migration...")
        logger.info("JDBC URL: $jdbcUrl")
        logger.info("Username: $username")

        val flyway = Flyway.configure()
            .dataSource(jdbcUrl, username, password)
            .locations("classpath:db/migration")
            .baselineOnMigrate(true) // 既存DBの場合、ベースラインを作成
            .baselineVersion("0") // ベースラインバージョン
            .load()

        return try {
            // クリーンが要求された場合（開発環境のみ）
            if (clean) {
                logger.warn("Cleaning database (destructive operation)...")
                flyway.clean()
            }

            // マイグレーション実行
            val result = flyway.migrate()
            logger.info("Migration completed successfully")
            logger.info("Migrations applied: ${result.migrationsExecuted}")
            logger.info("Target schema version: ${result.targetSchemaVersion}")

            result.migrationsExecuted
        } catch (e: Exception) {
            logger.error("Migration failed: ${e.message}", e)
            throw e
        }
    }

    /**
     * マイグレーション情報を取得
     *
     * @return マイグレーション履歴
     */
    fun info(jdbcUrl: String, username: String, password: String) {
        val flyway = Flyway.configure()
            .dataSource(jdbcUrl, username, password)
            .locations("classpath:db/migration")
            .load()

        val info = flyway.info()
        logger.info("=== Flyway Migration Info ===")
        logger.info("Schema version: ${info.current()?.version ?: "No migrations applied"}")
        logger.info("Pending migrations: ${info.pending().size}")
        logger.info("Applied migrations: ${info.applied().size}")

        info.all().forEach { migration ->
            logger.info(
                "  - ${migration.version}: ${migration.description} " +
                        "(${migration.state}, installed: ${migration.installedOn})"
            )
        }
    }

    /**
     * マイグレーション検証
     *
     * チェックサムを検証し、適用済みマイグレーションが変更されていないか確認
     */
    fun validate(jdbcUrl: String, username: String, password: String) {
        val flyway = Flyway.configure()
            .dataSource(jdbcUrl, username, password)
            .locations("classpath:db/migration")
            .load()

        try {
            flyway.validate()
            logger.info("Migration validation successful")
        } catch (e: Exception) {
            logger.error("Migration validation failed: ${e.message}", e)
            throw e
        }
    }
}
```

### Phase 4: DatabaseFactory.ktの更新

```kotlin
package com.example.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

/**
 * データベースファクトリー
 *
 * HikariCPを使用したデータベース接続プールの管理と、
 * Flywayによるスキーママイグレーション、
 * Ktorの非同期処理との統合を提供します。
 *
 * 参考:
 * - Ktor Database Integration: https://ktor.io/docs/server-integrate-database.html
 * - HikariCP Configuration: https://github.com/brettwooldridge/HikariCP
 * - Flyway Documentation: https://flywaydb.org/documentation/
 */
object DatabaseFactory {

    /**
     * データベースを初期化します
     *
     * 1. Flywayでマイグレーションを実行
     * 2. HikariCPで接続プールを作成
     * 3. Exposedでデータベース接続を確立
     *
     * @param jdbcUrl JDBC接続URL
     * @param username データベースユーザー名
     * @param password データベースパスワード
     * @param runMigration マイグレーション実行フラグ（デフォルト: true）
     */
    fun init(
        jdbcUrl: String = System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5433/main",
        username: String = System.getenv("DB_USER") ?: "ichien",
        password: String = System.getenv("DB_PASSWORD") ?: "password",
        runMigration: Boolean = true
    ) {
        // Flywayでマイグレーション実行
        if (runMigration) {
            FlywayMigration.migrate(jdbcUrl, username, password)
        }

        // Exposedでデータベース接続
        Database.connect(createHikariDataSource(jdbcUrl, username, password))
    }

    /**
     * HikariCPデータソースを作成します
     */
    private fun createHikariDataSource(
        jdbcUrl: String,
        username: String,
        password: String
    ): HikariDataSource {
        val config = HikariConfig().apply {
            this.jdbcUrl = jdbcUrl
            this.username = username
            this.password = password
            driverClassName = "org.postgresql.Driver"

            // 接続プール設定
            maximumPoolSize = 10
            minimumIdle = 2
            connectionTimeout = 30_000
            idleTimeout = 600_000
            maxLifetime = 1_800_000

            // 接続の検証設定
            connectionTestQuery = "SELECT 1"
            validationTimeout = 5_000

            // ロギング設定
            poolName = "KtorHikariPool"
        }

        return HikariDataSource(config)
    }

    /**
     * データベースクエリを非同期的に実行します
     */
    suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}
```

### Phase 5: init.sqlの更新

Flywayがスキーマを管理するため、init.sqlは最小限にします：

```sql
-- ============================================
-- データベース初期化スクリプト
-- ============================================
-- 注意:
-- スキーマはFlywayが管理します（db/migration/配下）
-- ここではユーザー作成と権限付与のみを行います
-- ============================================

-- UUID拡張機能の有効化
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ユーザーichienを作成
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_user WHERE usename = 'ichien') THEN
        CREATE USER ichien WITH PASSWORD 'password';
    END IF;
END $$;

-- 権限付与
GRANT ALL PRIVILEGES ON DATABASE main TO ichien;
GRANT ALL PRIVILEGES ON SCHEMA public TO ichien;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO ichien;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON SEQUENCES TO ichien;

-- Flyway管理テーブルへの権限付与
GRANT ALL PRIVILEGES ON TABLE flyway_schema_history TO ichien;

-- 完了メッセージ
DO $$
BEGIN
    RAISE NOTICE '==============================================';
    RAISE NOTICE 'Database initialization completed!';
    RAISE NOTICE 'User: ichien';
    RAISE NOTICE 'Schema management: Flyway';
    RAISE NOTICE '==============================================';
END $$;
```

## 運用フロー

### 開発者のワークフロー

#### 1. スキーマ変更が必要になった場合

```bash
# 1. 新しいマイグレーションファイルを作成
# 例: priorityカラムをtodosに追加
touch src/main/resources/db/migration/V3__add_priority_to_todos.sql
```

```sql
-- V3__add_priority_to_todos.sql
ALTER TABLE todos ADD COLUMN priority INTEGER DEFAULT 0 NOT NULL;
CREATE INDEX idx_todos_priority ON todos(priority);
```

#### 2. ローカルでマイグレーション適用

```bash
# アプリケーション起動時に自動適用
./amper :ktor:run

# またはテストで確認
./amper :ktor:test
```

#### 3. Tables.ktを更新（Exposedの定義）

```kotlin
object TodosTable : Table("todos") {
    // ...
    val priority = integer("priority").default(0)  // 追加
}
```

#### 4. コミット

```bash
git add src/main/resources/db/migration/V3__add_priority_to_todos.sql
git add src/database/Tables.kt
git commit -m "feat: todosテーブルにpriorityカラムを追加"
```

### マイグレーション情報の確認

```kotlin
// Application.ktまたは専用のCLIツール
fun main() {
    FlywayMigration.info(
        jdbcUrl = "jdbc:postgresql://localhost:5433/main",
        username = "ichien",
        password = "password"
    )
}
```

出力例:
```
=== Flyway Migration Info ===
Schema version: 2
Pending migrations: 1
Applied migrations: 2
  - 1: initial schema (SUCCESS, installed: 2025-11-04 12:00:00)
  - 2: add update triggers (SUCCESS, installed: 2025-11-04 12:00:05)
  - 3: add priority to todos (PENDING)
```

## テスト戦略

### マイグレーションテスト

```kotlin
class FlywayMigrationTest : FunSpec({
    test("マイグレーションが正常に適用される") {
        // Given: クリーンなデータベース
        val testJdbcUrl = "jdbc:postgresql://127.0.0.1:5433/test_db"

        // When: マイグレーション実行
        val result = FlywayMigration.migrate(
            jdbcUrl = testJdbcUrl,
            username = "ichien",
            password = "password",
            clean = true
        )

        // Then: 全マイグレーションが適用される
        result shouldBeGreaterThan 0
    }

    test("適用済みマイグレーションの検証が成功する") {
        val testJdbcUrl = "jdbc:postgresql://127.0.0.1:5433/test_db"

        // マイグレーション適用後
        FlywayMigration.migrate(testJdbcUrl, "ichien", "password")

        // 検証が成功すること
        shouldNotThrowAny {
            FlywayMigration.validate(testJdbcUrl, "ichien", "password")
        }
    }
})
```

## CI/CDパイプライン

### GitHub Actions例

```yaml
name: Database Migration

on:
  pull_request:
    paths:
      - 'examples/ktor/src/main/resources/db/migration/**'
      - 'examples/ktor/src/database/**'

jobs:
  test-migration:
    runs-on: ubuntu-latest

    services:
      postgres:
        image: postgres:17-alpine
        env:
          POSTGRES_DB: test_db
          POSTGRES_USER: test_user
          POSTGRES_PASSWORD: test_password
        ports:
          - 5433:5432
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - uses: actions/checkout@v3

      - name: Setup JDK
        uses: actions/setup-java@v3
        with:
          java-version: '21'

      - name: Run migration tests
        run: ./amper :ktor:test
        env:
          DB_URL: jdbc:postgresql://localhost:5433/test_db
          DB_USER: test_user
          DB_PASSWORD: test_password

      - name: Validate migrations
        run: ./amper :ktor:run --args="validate-migration"
```

## ロールバック戦略

Flyway Community版ではUndoマイグレーション（`U`プレフィックス）が使えないため、手動でロールバックを行います。

### ロールバック手順

1. **ロールバック用SQLファイルを作成**

```sql
-- rollback/R3__rollback_priority_column.sql
ALTER TABLE todos DROP COLUMN priority;
DROP INDEX IF EXISTS idx_todos_priority;
```

2. **手動でSQL実行**

```bash
psql -h localhost -p 5433 -U ichien -d main -f rollback/R3__rollback_priority_column.sql
```

3. **Flyway履歴を手動更新（必要に応じて）**

```sql
DELETE FROM flyway_schema_history WHERE version = '3';
```

**注意**: 本番環境でのロールバックは慎重に行い、必ずバックアップを取得してから実施してください。

## メリット・デメリット

### メリット

✅ **シンプル**: SQLファイルベース、学習コスト低
✅ **実績**: 2010年から開発、広く採用
✅ **Kotlin親和性**: Java/Kotlinエコシステムで標準的
✅ **バージョン管理**: マイグレーション履歴の明確な追跡
✅ **チーム開発**: 衝突が起きにくい
✅ **CI/CD統合**: 容易に統合可能

### デメリット

⚠️ **手動作成**: マイグレーションファイルを手動で作成
⚠️ **二重管理**: Tables.ktとマイグレーションファイルの同期が必要
⚠️ **ロールバック**: Community版では手動ロールバック

## 次のステップ

1. ✅ Flyway導入の詳細設計作成
2. ⏭ 依存関係の追加
3. ⏭ マイグレーションファイル作成
4. ⏭ FlywayMigration.kt実装
5. ⏭ DatabaseFactory.kt更新
6. ⏭ テスト実行
7. ⏭ ドキュメント更新

実装を進めてよろしいでしょうか？
