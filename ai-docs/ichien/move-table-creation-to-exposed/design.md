# テーブル作成のKotlin/Exposed移行

## 目的

現在、PostgreSQLのテーブル作成は`init.sql`で行われていますが、これをKotlin/Exposedの`SchemaUtils.create()`を使用した方式に移行します。

## 背景

- 現状では`init.sql`でテーブル（users, todos, assigns）を作成している
- `DatabaseFactory.kt`には既に`SchemaUtils.create()`が実装されているが、init.sqlで既にテーブルが存在するため実質的に冗長
- Kotlin/Exposedでテーブル作成を行うことで、コードベースの一貫性を保ち、スキーマ定義をKotlinコードに集約できる

## 要件

### 1. init.sqlから削除するもの

- CREATE TABLE文（users, todos, assigns）
- CREATE INDEX文（テーブルに依存するインデックス）
- CREATE TRIGGER文（テーブルに依存するトリガー）
- トリガー関数の定義（update_updated_at_column）

### 2. init.sqlに残すもの

- UUID拡張機能の有効化（`CREATE EXTENSION IF NOT EXISTS "uuid-ossp"`）
- ichienユーザーの作成とパスワード設定
- ichienユーザーへの権限付与
- テストデータの投入（オプション、そのまま残す）

### 3. Kotlin/Exposedで対応するもの

- `DatabaseFactory.init()`内の`SchemaUtils.create()`でテーブルを作成
  - 既に実装済み：`SchemaUtils.create(TodosTable, UsersTable, AssignsTable)`
- インデックスはExposedのTable定義で対応
  - Exposedでは`.index()`メソッドでインデックスを定義可能

### 4. updated_at自動更新の対応

Exposedには`updated_at`を自動更新する機能が標準では提供されていないため、以下のいずれかの方法で対応：

**選択肢A: トリガーを残す（推奨）**
- init.sqlでトリガー関数とトリガーを定義
- ただし、テーブル作成後に実行する必要があるため、アプリケーション起動後に実行

**選択肢B: アプリケーション側で更新**
- Repository層で更新時に`updatedAt`を明示的に設定
- トリガー不要だが、コードの変更が必要

**今回の採用案: 選択肢A（トリガーを`DatabaseFactory`から実行）**
- `DatabaseFactory.init()`でテーブル作成後、トリガー関数とトリガーをSQL実行で追加
- これによりinit.sqlからテーブル関連の定義を完全に削除できる

## 実装方針

1. `Tables.kt`にインデックス定義を追加
2. `DatabaseFactory.kt`で`SchemaUtils.create()`後にトリガー作成SQLを実行
3. `init.sql`からテーブル、インデックス、トリガー関連のSQL文を削除
4. 既存テストで動作確認

## アーキテクチャ

```
Application起動
  ↓
DatabaseFactory.init()
  ↓
  ├─ HikariCPでDB接続確立
  ↓
  ├─ SchemaUtils.create() ← テーブル作成（Exposed）
  ↓
  └─ execute(SQL) ← トリガー関数とトリガー作成

init.sql (Docker初回起動時)
  ↓
  ├─ UUID拡張機能有効化
  ├─ ichienユーザー作成
  ├─ 権限付与
  └─ テストデータ投入
```

## 参考ドキュメント

- [Exposed Schema Definition](https://github.com/JetBrains/Exposed/wiki/DataBase-and-DataSource)
- [Exposed SchemaUtils](https://github.com/JetBrains/Exposed/wiki/Getting-Started#working-with-database)
- [Exposed Indices](https://github.com/JetBrains/Exposed/wiki/DataBase-and-DataSource#indices)
