# マイグレーションツール導入設計

## 設計方針の変更

### 当初の要望
「データベースのmigrateツールに https://github.com/ariga/atlas を採用しましょう」

### 調査結果を踏まえた提案

調査の結果、**AtlasはJetBrains Exposedを公式サポートしていない**ことが判明しました。

そのため、以下の2つの選択肢を提案します：

## 選択肢1: Exposed MigrationUtils（推奨）

### 概要

Exposed 0.40.0以降で提供されているネイティブのマイグレーション機能を使用します。

**公式ドキュメント**: https://www.jetbrains.com/help/exposed/migrations.html

### メリット

✅ **ネイティブ統合**: ExposedのTable定義と完全に統合
✅ **学習コスト低**: Exposedの既存知識で使用可能
✅ **シンプル**: 追加ツール不要
✅ **型安全性**: KotlinのコンパイラがTable定義をチェック
✅ **整合性保証**: Table定義とスキーマの不整合が起きにくい

### デメリット

⚠️ **機能が発展途上**: 比較的新しい機能
⚠️ **高度な機能なし**: Linting、AIアシスト等はない
⚠️ **本番実績少ない**: コミュニティ事例が少ない

### アーキテクチャ

```
開発フロー:
1. Table定義を変更（Tables.kt）
   ↓
2. マイグレーションスクリプト生成
   MigrationUtils.generateMigrationScript()
   ↓
3. 生成されたSQLをレビュー
   ↓
4. マイグレーション適用
   MigrationUtils.statementsRequiredToActualizeScheme()
   ↓
5. Git commit（Table定義 + マイグレーションスクリプト）

CI/CD:
1. PR作成時にマイグレーションの検証
2. マージ後、本番環境へのマイグレーション適用
```

### 実装方針

#### 依存関係の追加

```yaml
# module.yaml
dependencies:
  - org.jetbrains.exposed:exposed-migration:0.61.0
```

#### マイグレーションディレクトリ構造

```
examples/ktor/
├── migrations/
│   ├── V001__initial_schema.sql
│   ├── V002__add_indexes.sql
│   └── ...
├── src/
│   ├── database/
│   │   ├── Tables.kt
│   │   ├── DatabaseFactory.kt
│   │   └── MigrationManager.kt  # 新規作成
│   └── ...
```

#### MigrationManager実装

```kotlin
object MigrationManager {
    /**
     * 現在のスキーマと定義の差分を検出
     */
    fun checkMigration(database: Database): List<String> {
        return transaction(database) {
            SchemaUtils.statementsRequiredToActualizeScheme(
                TodosTable, UsersTable, AssignsTable
            )
        }
    }

    /**
     * マイグレーションスクリプトを生成
     */
    fun generateMigrationScript(database: Database): String {
        val statements = checkMigration(database)
        if (statements.isEmpty()) {
            return "-- No changes detected"
        }

        val timestamp = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val version = "V${timestamp}"

        return buildString {
            appendLine("-- Migration: $version")
            appendLine("-- Generated: ${LocalDateTime.now()}")
            appendLine()
            statements.forEach { statement ->
                appendLine("$statement;")
            }
        }
    }

    /**
     * マイグレーションを適用
     */
    fun applyMigration(database: Database) {
        val statements = checkMigration(database)
        if (statements.isEmpty()) {
            println("No migration needed")
            return
        }

        transaction(database) {
            statements.forEach { statement ->
                exec(statement)
            }
        }
        println("Migration applied: ${statements.size} statements")
    }
}
```

#### DatabaseFactory.ktの変更

```kotlin
object DatabaseFactory {
    fun init(...) {
        val database = Database.connect(...)

        // 環境に応じた初期化
        when (System.getenv("ENV") ?: "development") {
            "development" -> {
                // 開発環境: 自動でスキーマ作成
                transaction(database) {
                    SchemaUtils.create(TodosTable, UsersTable, AssignsTable)
                    createUpdateTimestampTriggers()
                }
            }
            "production" -> {
                // 本番環境: マイグレーションの確認のみ
                val pendingMigrations = MigrationManager.checkMigration(database)
                if (pendingMigrations.isNotEmpty()) {
                    error("Pending migrations detected. Please apply migrations first.")
                }
            }
        }
    }
}
```

### 運用フロー

#### 開発者の作業フロー

1. **スキーマ変更**
   ```kotlin
   // Tables.ktを編集
   object TodosTable : Table("todos") {
       val priority = integer("priority").default(0)  // 新しいカラム追加
       // ...
   }
   ```

2. **マイグレーションスクリプト生成**
   ```bash
   ./gradlew generateMigration  # カスタムGradleタスク
   # または
   ./amper :ktor:run --args="generate-migration"
   ```

3. **生成されたSQLをレビュー**
   ```sql
   -- migrations/V20251104_163000__add_priority_column.sql
   ALTER TABLE todos ADD COLUMN priority INTEGER DEFAULT 0 NOT NULL;
   ```

4. **ローカルで適用**
   ```bash
   ./amper :ktor:run --args="apply-migration"
   ```

5. **Git commit**
   ```bash
   git add src/database/Tables.kt migrations/V20251104_163000__add_priority_column.sql
   git commit -m "feat: Todosテーブルにpriorityカラムを追加"
   ```

#### CI/CDパイプライン

```yaml
# .github/workflows/migration.yml
name: Database Migration Check

on:
  pull_request:
    paths:
      - 'examples/ktor/src/database/**'
      - 'examples/ktor/migrations/**'

jobs:
  check-migration:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3

      - name: Start PostgreSQL
        run: docker-compose -f examples/ktor/docker-compose.yml up -d

      - name: Check pending migrations
        run: ./amper :ktor:test  # テストでマイグレーションチェック

      - name: Verify schema consistency
        run: ./amper :ktor:run --args="check-migration"
```

### テスト戦略

```kotlin
class MigrationTest : FunSpec({
    test("マイグレーションスクリプトが必要な場合に検出できる") {
        // Given: 古いスキーマのデータベース
        val oldDb = Database.connect("jdbc:postgresql://localhost:5433/test_old")

        // When: マイグレーションチェック
        val statements = MigrationManager.checkMigration(oldDb)

        // Then: 差分が検出される
        statements shouldNotBe empty()
    }

    test("マイグレーション適用後にスキーマが一致する") {
        // Given: データベース
        val db = Database.connect("jdbc:postgresql://localhost:5433/test")

        // When: マイグレーション適用
        MigrationManager.applyMigration(db)

        // Then: 差分がない
        val statements = MigrationManager.checkMigration(db)
        statements shouldBe empty()
    }
})
```

---

## 選択肢2: Atlas（カスタム統合）

### 概要

Atlasを使用するが、Exposedとの統合は手動で行います。

### アプローチ

#### アプローチA: SQL-based Declarative

```kotlin
// DDL生成スクリプト
fun main() {
    Database.connect("jdbc:postgresql://localhost:5433/main", user = "ichien", password = "password")
    transaction {
        val statements = SchemaUtils.createStatements(TodosTable, UsersTable, AssignsTable)
        File("schema.sql").writeText(statements.joinToString(";\n\n"))
    }
}
```

Atlasで管理:
```bash
atlas schema apply \
  -u "postgres://ichien:password@localhost:5433/main" \
  --to file://schema.sql \
  --dev-url "docker://postgres/15/dev"
```

#### アプローチB: Versioned Migration

手動でマイグレーションファイルを作成:
```bash
atlas migrate diff add_priority_column \
  --to file://schema.sql \
  --dev-url "docker://postgres/15/dev"
```

### メリット

✅ **高度な機能**: Linting、AIアシスト、ドリフト検出
✅ **マルチDB対応**: 将来的に他のDBに移行しやすい
✅ **視覚化**: Atlas Cloudでスキーマ視覚化
✅ **成長中**: 活発な開発とコミュニティ

### デメリット

⚠️ **統合の手間**: ExposedのTable定義とSQLの二重管理
⚠️ **学習コスト**: 新しいツールの学習が必要
⚠️ **複雑性**: ツールチェーンが増える

---

## 推奨決定

### Phase 1: Exposed MigrationUtils（即時導入）

**理由**:
1. **シンプル**: 既存のExposedスキルで使用可能
2. **低リスク**: ネイティブ機能で安全
3. **迅速**: すぐに導入可能

**実装期間**: 1-2日

### Phase 2: 評価期間（3-6ヶ月）

Exposed MigrationUtilsを使用しながら、以下を評価：
- 機能の十分性
- チーム開発での使いやすさ
- 本番環境での安定性

### Phase 3: 再評価（必要に応じて）

以下の条件が揃った場合、Atlasを再検討：
1. Exposed MigrationUtilsの機能不足が明確になった
2. 高度なLinting・検証機能が必要になった
3. AtlasがExposedを公式サポートした
4. チームがAtlas導入に合意した

---

## ユーザーへの質問

以下の点について確認させてください：

### 1. 選択肢の確認

調査の結果、Atlasは現時点でExposedを公式サポートしていないことが判明しました。

以下のどちらを希望されますか？

**A. Exposed MigrationUtilsを使用（推奨）**
- ネイティブ統合
- シンプルで学習コスト低
- すぐに導入可能

**B. Atlasをカスタム統合**
- 高度な機能（Linting、AI等）
- 統合の手間が必要
- SQLとKotlinの二重管理

**C. Flywayを使用（代替案）**
- Kotlin/Javaエコシステムで実績豊富
- シンプルなAPI
- コミュニティサポート充実

### 2. 優先事項の確認

何を最も重視されますか？（優先順位をつけてください）

- [ ] シンプルさ・学習コストの低さ
- [ ] 高度な機能（Linting、検証、AI）
- [ ] Exposedとの統合度
- [ ] 本番環境での実績
- [ ] チーム開発のしやすさ

### 3. Atlas採用の理由

Atlasを希望された理由を教えていただけますか？

- [ ] 特定の機能が必要（具体的に：_____）
- [ ] 他プロジェクトで使用経験がある
- [ ] 最新ツールを試したい
- [ ] その他（_____）

## 次のステップ

ユーザーからの回答を踏まえて、以下を進めます：

1. **選択肢Aの場合**: Exposed MigrationUtilsのPOC実装
2. **選択肢Bの場合**: Atlasカスタム統合のPOC実装
3. **選択肢Cの場合**: Flyway統合の設計

どの選択肢でも、まずPOCを実装して評価してから本格導入を決定します。
