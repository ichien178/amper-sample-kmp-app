# Compose for Web + Ktor Todo アプリケーション 設計書

## 📖 プロジェクト概要

Amper + Kotlin + Ktor + Compose for Web を使用して、Todoの追加・閲覧ができるWebアプリケーションを開発します。

## 🎯 目的

- Server-side Kotlin（Ktor）でREST APIを提供
- Compose for Web（Kotlin/Wasm）でフロントエンドを実装
- Amperによるビルドツールの統合
- Kotlin Multiplatformの実践的な学習

## 🏗️ アーキテクチャ

### 全体構成

```
┌─────────────────────────────────────────┐
│  Browser (Kotlin/Wasm)                  │
│  ┌───────────────────────────────────┐  │
│  │ Compose for Web                   │  │
│  │  - Todo追加フォーム               │  │
│  │  - Todo一覧表示                   │  │
│  │  - 完了状態トグル                 │  │
│  └───────────────────────────────────┘  │
└─────────────────────────────────────────┘
                    │
                    │ HTTP (REST API)
                    ↓
┌─────────────────────────────────────────┐
│  Ktor Server (JVM)                      │
│  ┌───────────────────────────────────┐  │
│  │ REST API Endpoints                │  │
│  │  GET    /api/todos                │  │
│  │  POST   /api/todos                │  │
│  │  PUT    /api/todos/{id}           │  │
│  │  DELETE /api/todos/{id}           │  │
│  └───────────────────────────────────┘  │
│  ┌───────────────────────────────────┐  │
│  │ Static File Server                │  │
│  │  GET / → index.html               │  │
│  │  GET /static/* → wasm files       │  │
│  └───────────────────────────────────┘  │
└─────────────────────────────────────────┘
                    │
                    ↓
┌─────────────────────────────────────────┐
│  PostgreSQL Database                    │
│  - todos table (既存)                   │
│  - TodoRepository (既存)                │
└─────────────────────────────────────────┘
```

### ディレクトリ構造

```
examples/ktor/
├── module.yaml              # Ktor サーバー設定
├── src/
│   ├── Application.kt       # 既存: サーバーエントリーポイント
│   ├── Routing.kt           # 既存 → 拡張: API routing
│   ├── api/                 # 新規: REST API handlers
│   │   ├── TodoRoutes.kt    # Todo API エンドポイント
│   │   └── dto/             # Data Transfer Objects
│   │       ├── TodoDto.kt
│   │       └── ErrorResponse.kt
│   ├── database/            # 既存: DB層
│   │   ├── DatabaseFactory.kt
│   │   └── Tables.kt
│   └── repository/          # 既存: Repository層
│       └── TodoRepository.kt
├── web-app/                 # 新規: Compose for Web アプリ
│   ├── module.yaml          # wasmJs/app 設定
│   └── src/
│       ├── Main.kt          # エントリーポイント
│       ├── App.kt           # ルートComposable
│       ├── ui/
│       │   ├── TodoList.kt  # Todo一覧コンポーネント
│       │   └── TodoForm.kt  # Todo追加フォーム
│       ├── api/
│       │   └── TodoApi.kt   # API クライアント
│       └── model/
│           └── Todo.kt      # フロントエンドのモデル
└── resources/
    └── application.yaml     # Ktor設定
```

## 🔧 技術スタック

### バックエンド（Ktor Server）

| 技術 | バージョン | 用途 |
|------|-----------|------|
| Ktor | 最新 | Webフレームワーク |
| Exposed | 0.61.0 | ORM |
| PostgreSQL | 42.7.2 | データベース |
| kotlinx.serialization | 最新 | JSON シリアライゼーション |

### フロントエンド（Compose for Web）

| 技術 | バージョン | 用途 |
|------|-----------|------|
| Kotlin/Wasm | 最新 | WebAssembly コンパイル |
| Compose Multiplatform | 最新 | UI フレームワーク |
| Ktor Client | 最新 | HTTP クライアント |

### ビルドツール

| 技術 | バージョン | 用途 |
|------|-----------|------|
| Amper | 0.8.0+ | ビルド・依存関係管理 |

## 📡 REST API 仕様

### エンドポイント一覧

#### 1. Todo一覧取得

```http
GET /api/todos
```

**レスポンス例:**
```json
{
  "todos": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "title": "Kotlinを学ぶ",
      "description": "Compose for Webの使い方を理解する",
      "isCompleted": false,
      "createdAt": "2025-01-15T10:30:00Z",
      "updatedAt": "2025-01-15T10:30:00Z",
      "createdBy": "ichien"
    }
  ]
}
```

#### 2. Todo作成

```http
POST /api/todos
Content-Type: application/json
```

**リクエストボディ:**
```json
{
  "title": "新しいTodo",
  "description": "説明（オプション）",
  "createdBy": "ichien"
}
```

**レスポンス例:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "新しいTodo",
  "description": "説明（オプション）",
  "isCompleted": false,
  "createdAt": "2025-01-15T10:30:00Z",
  "updatedAt": "2025-01-15T10:30:00Z",
  "createdBy": "ichien"
}
```

#### 3. Todo更新

```http
PUT /api/todos/{id}
Content-Type: application/json
```

**リクエストボディ:**
```json
{
  "title": "更新されたタイトル",
  "description": "更新された説明",
  "isCompleted": true
}
```

#### 4. Todo削除

```http
DELETE /api/todos/{id}
```

**レスポンス:**
```json
{
  "success": true,
  "message": "Todo deleted successfully"
}
```

### エラーレスポンス

全エンドポイント共通のエラーレスポンス形式：

```json
{
  "error": {
    "code": "TODO_NOT_FOUND",
    "message": "Todo with id xxx not found",
    "timestamp": "2025-01-15T10:30:00Z"
  }
}
```

## 🎨 UI設計

### 画面構成

#### メイン画面

```
┌────────────────────────────────────────┐
│  📝 Todo アプリケーション               │
├────────────────────────────────────────┤
│                                        │
│  ┌──────────────────────────────────┐ │
│  │ 新しいTodo                       │ │
│  │ ┌─────────────────────────────┐  │ │
│  │ │ タイトルを入力...           │  │ │
│  │ └─────────────────────────────┘  │ │
│  │ ┌─────────────────────────────┐  │ │
│  │ │ 説明を入力（オプション）... │  │ │
│  │ └─────────────────────────────┘  │ │
│  │         [追加]                   │ │
│  └──────────────────────────────────┘ │
│                                        │
│  Todo一覧 (3件)                        │
│  ┌──────────────────────────────────┐ │
│  │ ☐ Kotlinを学ぶ                  │ │
│  │   Compose for Webの使い方       │ │
│  │   作成: 2025-01-15 by ichien    │ │
│  │                        [削除]    │ │
│  ├──────────────────────────────────┤ │
│  │ ☑ データベース設計              │ │
│  │   PostgreSQLのテーブル設計      │ │
│  │   作成: 2025-01-14 by ichien    │ │
│  │                        [削除]    │ │
│  └──────────────────────────────────┘ │
└────────────────────────────────────────┘
```

### コンポーネント構成

1. **TodoApp** (ルート)
   - 全体のレイアウト
   - 状態管理

2. **TodoForm**
   - タイトル入力フィールド
   - 説明入力フィールド
   - 追加ボタン
   - 入力バリデーション

3. **TodoList**
   - Todo項目のリスト表示
   - ローディング状態
   - エラー表示

4. **TodoItem**
   - チェックボックス（完了/未完了）
   - タイトル・説明表示
   - 削除ボタン
   - 作成者・日時情報

## 🔄 データフロー

### Todo追加フロー

```
1. ユーザーがフォームに入力
   ↓
2. [追加]ボタンをクリック
   ↓
3. バリデーション（フロントエンド）
   ↓
4. POST /api/todos リクエスト
   ↓
5. Ktorサーバーで受信・バリデーション
   ↓
6. TodoRepository.createTodo() → DB保存
   ↓
7. レスポンスをJSON形式で返却
   ↓
8. フロントエンドで受信
   ↓
9. UIを更新（Todo一覧に追加）
```

### Todo一覧表示フロー

```
1. アプリ起動時/画面表示時
   ↓
2. GET /api/todos リクエスト
   ↓
3. TodoRepository.getAllTodos() → DB取得
   ↓
4. JSON形式でレスポンス
   ↓
5. フロントエンドでデシリアライズ
   ↓
6. Compose UIに反映
```

## 🔐 セキュリティ考慮事項

### 現時点の実装範囲

1. **CORS設定**
   - 開発環境: すべて許可
   - 本番環境: 特定オリジンのみ許可

2. **入力バリデーション**
   - タイトル: 必須、最大255文字
   - 説明: オプション、最大10000文字
   - SQLインジェクション対策（Exposed ORMが対応）

### 将来的な拡張

- 認証・認可（JWT Token）
- ユーザーごとのTodo管理
- HTTPS必須化
- CSRFトークン

## 📦 依存関係

### Ktor Server (module.yaml)

```yaml
product: jvm/app

settings:
  ktor: enabled
  jvm:
    mainClass: com.example.com.ApplicationKt

dependencies:
  - $ktor.server.core
  - $ktor.server.netty
  - $ktor.server.configYaml
  - $ktor.server.contentNegotiation    # 新規: JSON
  - $ktor.serialization.kotlinxJson    # 新規: Serialization
  - $ktor.server.cors                  # 新規: CORS
  - $ktor.server.statusPages           # 新規: エラーハンドリング
  - ch.qos.logback:logback-classic:1.5.18
  - org.jetbrains.exposed:exposed-core:0.61.0
  - org.jetbrains.exposed:exposed-jdbc:0.61.0
  - org.jetbrains.exposed:exposed-dao:0.61.0
  - org.jetbrains.exposed:exposed-java-time:0.61.0
  - org.postgresql:postgresql:42.7.2
  - com.zaxxer:HikariCP:5.1.0
  - org.flywaydb:flyway-core:10.21.0
  - org.flywaydb:flyway-database-postgresql:10.21.0

test-dependencies:
  - $ktor.server.testHost
  - io.kotest:kotest-runner-junit5:5.9.1
  - io.kotest:kotest-assertions-core:5.9.1
  - io.kotest:kotest-framework-engine:5.9.1
  - org.junit.platform:junit-platform-launcher:1.11.4
```

### Web App (web-app/module.yaml)

```yaml
product: wasmJs/app

settings:
  compose: enabled

dependencies:
  - $compose.runtime
  - $compose.foundation
  - $compose.material3
  - $ktor.client.core
  - $ktor.client.contentNegotiation
  - $ktor.serialization.kotlinxJson
```

## 🧪 テスト戦略

### バックエンド

1. **単体テスト**
   - TodoRepository: 既存テストを活用
   - API Handlers: リクエスト/レスポンスのテスト

2. **統合テスト**
   - エンドポイントのE2Eテスト
   - Ktor TestApplication使用

### フロントエンド

1. **コンポーネントテスト**
   - UIコンポーネントの描画テスト
   - （Compose for Webのテスト機能が限定的なため、最小限）

2. **手動テスト**
   - ブラウザでの動作確認
   - 各ブラウザでの互換性確認

## 📝 実装上の注意点

### Amperの制限事項

- `wasmJs/app` は生成可能だが、`./amper run` は未対応
- 手動でビルド後、Ktorで配信する必要あり

### Kotlin/Wasm

- 現在Beta段階（将来的にStableになる予定）
- ブラウザ互換性: Chrome 119+, Firefox 120+, Safari 17.4+
- ファイルサイズが大きくなる可能性

### Compose for Web

- DOM APIへのアクセスは限定的
- Material 3コンポーネントのWeb対応状況を確認する必要あり

## 🔗 参考資料

### 公式ドキュメント

- [Amper Documentation](https://github.com/JetBrains/amper)
- [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)
- [Ktor Documentation](https://ktor.io/docs/)
- [Kotlin/Wasm](https://kotlinlang.org/docs/wasm-overview.html)
- [Exposed ORM](https://github.com/JetBrains/Exposed)

### サンプルコード

- [Amper Compose Examples](https://github.com/JetBrains/amper/tree/release/0.8/examples)
- [Ktor Full-stack Development](https://ktor.io/docs/full-stack-development-with-kotlin-multiplatform.html)

## 📅 開発スケジュール

### Phase 1: API開発（優先度: 高）
- [ ] REST APIエンドポイント実装
- [ ] JSON Serialization設定
- [ ] エラーハンドリング
- [ ] APIテスト

### Phase 2: フロントエンド基盤（優先度: 高）
- [ ] web-appモジュール作成
- [ ] Compose for Web セットアップ
- [ ] ビルド確認

### Phase 3: UI実装（優先度: 中）
- [ ] TodoListコンポーネント
- [ ] TodoFormコンポーネント
- [ ] API統合

### Phase 4: 統合・デプロイ（優先度: 中）
- [ ] Ktorで静的ファイル配信
- [ ] CORS設定
- [ ] 動作確認

### Phase 5: ドキュメント・改善（優先度: 低）
- [ ] READMEの更新
- [ ] コードコメント整備
- [ ] パフォーマンス最適化

## 🎓 学習ポイント

このプロジェクトで学べること：

1. **Ktor**
   - REST API設計
   - Content Negotiation（JSON）
   - CORS設定
   - 静的ファイル配信
   - StatusPages（エラーハンドリング）

2. **Compose for Web**
   - Composable関数の記述
   - 状態管理（remember, mutableStateOf）
   - イベントハンドリング
   - Material 3コンポーネント

3. **Kotlin Multiplatform**
   - プラットフォーム間のコード共有
   - シリアライゼーション
   - Ktor Clientの使用

4. **Amper**
   - マルチモジュール構成
   - 依存関係管理
   - ビルド設定

5. **Full-stack Kotlin**
   - バックエンドとフロントエンドの統合
   - 型安全な開発
   - エンドツーエンドのKotlin開発
