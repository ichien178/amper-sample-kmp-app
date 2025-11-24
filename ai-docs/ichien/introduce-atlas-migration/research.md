# Atlas マイグレーションツール調査レポート

## 調査日
2025-11-04

## 調査目的
Kotlin/Exposed環境にAtlasマイグレーションツールを導入するための調査

## Atlasとは

**公式サイト**: https://atlasgo.io/
**GitHub**: https://github.com/ariga/atlas

Atlasは、Ariga社が開発した「言語にとらわれないデータベーススキーマ管理ツール」です。

### 主要な特徴

1. **言語非依存**: Go、Python、Node.js、Java、C#、PHP等、多くの言語・ORMに対応
2. **自動マイグレーション計画**: スキーマの差分を自動計算し、安全なマイグレーションを生成
3. **スキーマ検証**: Linting、PII検出などのセキュリティチェック
4. **スキーマドリフト検出**: 環境間の不整合を監視
5. **AIコパイロット**: チャットベースのデータベース操作支援

### 対応データベース

MySQL、MariaDB、PostgreSQL、SQLite、TiDB、CockroachDB、SQL Server、ClickHouse、Redshift

## 2つのワークフロー

### 1. Declarative（宣言的）ワークフロー

**概念**: Terraformと同様に、「あるべき状態」を定義し、現在の状態との差分を自動計算

**コマンド例**:
```bash
atlas schema apply \
  -u "postgres://user:pass@localhost:5432/dbname" \
  --to file://schema.sql \
  --dev-url "docker://postgres/15/dev?search_path=public"
```

**メリット**:
- スキーマファイルを編集するだけで変更適用
- 差分計算が自動
- Terraformに慣れている開発者には直感的

**デメリット**:
- 変更履歴が残らない（スキーマファイルのみ）
- チーム開発で衝突の可能性

### 2. Versioned（バージョン管理型）ワークフロー

**概念**: マイグレーションファイルをバージョン管理し、真実の源とする

**コマンド例**:
```bash
# マイグレーション生成
atlas migrate diff initial \
  --to file://schema.sql \
  --dev-url "docker://postgres/15/dev?search_path=public"

# マイグレーション適用
atlas migrate apply \
  --url "postgres://user:pass@localhost:5432/dbname"
```

**メリット**:
- 変更履歴が明確（マイグレーションファイル）
- チーム開発に適している
- ロールバック可能

**デメリット**:
- マイグレーションファイルの管理が必要
- 手動で生成することもある

## ORM対応状況

Atlasは以下のORMを公式サポートしています：

### 公式サポート

- **GORM** (Go)
- **TypeORM** (TypeScript/JavaScript)
- **Prisma** (TypeScript/JavaScript)
- **Hibernate** (Java)
- **SQLAlchemy** (Python)
- **Django** (Python)
- **Sequelize** (Node.js)
- **Ent** (Go)

### JetBrains Exposed（Kotlin）

**現状**: **公式サポートなし**

調査の結果、AtlasはJetBrains Exposedを直接サポートしていません。Atlasのブログに「JetBrains」タグの記事はありますが、これはHibernateのサポート発表に関するものであり、Exposedではありません。

**参考**:
- Atlas blog with "jetbrains" tag: https://atlasgo.io/blog/tags/jetbrains
- Hibernate schema loader announcement: https://atlasgo.io/blog/2023/12/12/hibernate-schema-loader

## Exposedとの統合方法

公式サポートがないため、以下のアプローチを検討する必要があります：

### アプローチ1: SQL-based Declarative Migration

**概要**: ExposedのTable定義からSQL DDLを生成し、Atlasで管理

**手順**:
1. Exposedの`SchemaUtils.createStatements()`でDDLを生成
2. 生成したSQLをファイルに保存（`schema.sql`）
3. Atlasのdeclarativeモードで管理

**メリット**:
- ExposedのTable定義が真実の源として維持される
- Atlasの検証・Linting機能を活用できる
- スキーマドリフト検出が可能

**デメリット**:
- DDL生成ステップが必要
- Exposedの全機能がSQLで表現できない可能性

**実装例**:
```kotlin
// DDL生成スクリプト
fun generateDDL() {
    Database.connect(...)
    transaction {
        val statements = SchemaUtils.createStatements(TodosTable, UsersTable, AssignsTable)
        File("schema.sql").writeText(statements.joinToString(";\n"))
    }
}
```

### アプローチ2: Versioned Migration with Manual SQL

**概要**: マイグレーションファイルを手動で作成し、Atlasで管理

**手順**:
1. スキーマ変更時にマイグレーションファイルを手動作成
2. Atlasの`atlas migrate apply`で適用
3. Exposedは既存スキーマを前提として動作

**メリット**:
- 完全な制御と可視性
- チーム開発に適している
- ロールバック可能

**デメリット**:
- 手動作業が多い
- ExposedのTable定義とマイグレーションファイルの二重管理

### アプローチ3: ハイブリッド（開発環境vs本番環境）

**概要**: 環境に応じて異なる方式を使用

**手順**:
- **開発環境**: Exposedの`SchemaUtils.create()`で自動作成
- **本番環境**: Atlasのマイグレーションファイルで管理

**メリット**:
- 開発の柔軟性と本番の安全性を両立
- 各環境に最適な方式

**デメリット**:
- 環境による動作の違いが生じる
- マイグレーションファイルの作成が手動

### アプローチ4: Flyway等の代替ツール

**概要**: Atlasではなく、Kotlin/Exposedコミュニティで実績のあるFlywayを使用

**Flyway**:
- Java/Kotlinエコシステムで広く使用されている
- Exposedとの統合事例が豊富
- シンプルで学習コストが低い

**参考**:
- Stack Overflow: "What's the recommended way to do database migrations with Ktor + Exposed (Kotlin)?"
- 多くの回答がFlywayを推奨

**メリット**:
- 実績とコミュニティサポート
- Kotlinとの親和性が高い
- シンプルなAPI

**デメリット**:
- Atlasの高度な機能（AI、Linting、ドリフト検出）が使えない

## Exposedの標準マイグレーション機能

Exposed自体もマイグレーション機能を提供しています：

### MigrationUtils（Exposed 0.40.0以降）

**機能**:
- `exposed-migration-jdbc` または `exposed-migration-r2dbc` パッケージ
- スキーマの差分検出
- マイグレーションスクリプト生成・適用

**公式ドキュメント**: https://www.jetbrains.com/help/exposed/migrations.html

**メリット**:
- Exposedネイティブの機能
- 追加ツール不要
- Table定義との整合性が保証される

**デメリット**:
- 機能がまだ発展途上（比較的新しい機能）
- Atlasのような高度な検証・Linting機能はない
- コミュニティ・ドキュメントがまだ少ない

## 比較: Atlas vs Flyway vs Exposed MigrationUtils

| 項目 | Atlas | Flyway | Exposed MigrationUtils |
|------|-------|--------|------------------------|
| **Exposed統合** | ❌ 非公式 | 🟡 コミュニティ事例あり | ✅ ネイティブ |
| **自動マイグレーション生成** | ✅ 高度 | ❌ 手動 | ✅ あり |
| **Linting/検証** | ✅ 高度 | 🟡 基本的 | 🟡 基本的 |
| **学習コスト** | 🟡 中 | ✅ 低 | ✅ 低 |
| **コミュニティ** | 🟡 成長中 | ✅ 成熟 | 🟡 発展途上 |
| **Kotlin親和性** | 🟡 中 | ✅ 高 | ✅ 最高 |
| **本番環境実績** | 🟡 成長中 | ✅ 豊富 | ❌ 少ない |

## 推奨アプローチ

### 短期的推奨: Exposed MigrationUtils

**理由**:
1. **ネイティブ統合**: Exposedの公式機能で、Table定義との整合性が保証される
2. **学習コスト低**: ExposedのAPIに統一されており、新しいツールの学習不要
3. **シンプル**: 追加の依存関係やツールが最小限

**実装方針**:
- Exposed 0.61.0のMigrationUtils機能を活用
- 開発環境・本番環境ともに同じ方式で管理
- CI/CDパイプラインに統合

### 中長期的検討: Atlasの導入

**条件**:
1. Exposedプロジェクトが成熟し、大規模になった場合
2. 高度なLinting・検証機能が必要になった場合
3. AtlasがExposedを公式サポートした場合

**段階的アプローチ**:
1. Phase 1: Exposed MigrationUtilsで基盤構築
2. Phase 2: スキーマが複雑化したらAtlas導入を再検討
3. Phase 3: Atlas + Exposedのカスタムプロバイダ実装（必要に応じて）

## 次のステップ

1. **Exposed MigrationUtilsのPOC実装**
   - 基本的なマイグレーションフロー確認
   - CI/CD統合の検証

2. **ドキュメント作成**
   - マイグレーション運用ガイド
   - トラブルシューティング

3. **チーム共有**
   - マイグレーション戦略の合意形成
   - ベストプラクティスの策定

## 参考リンク

### Atlas
- 公式サイト: https://atlasgo.io/
- GitHub: https://github.com/ariga/atlas
- PostgreSQL自動マイグレーション: https://atlasgo.io/guides/postgres/automatic-migrations

### Exposed
- 公式サイト: https://www.jetbrains.com/exposed/
- マイグレーションドキュメント: https://www.jetbrains.com/help/exposed/migrations.html
- GitHub Issue: Database Migrations: https://github.com/JetBrains/Exposed/issues/165

### Flyway
- 公式サイト: https://flywaydb.org/
- GitHub: https://github.com/flyway/flyway

### コミュニティリソース
- Stack Overflow: "What's the recommended way to do database migrations with Ktor + Exposed?"
- Medium: "An opinionated Kotlin backend service - Database / Migration / ORM"
