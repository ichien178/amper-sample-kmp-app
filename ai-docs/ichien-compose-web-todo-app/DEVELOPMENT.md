# Ktor + Compose for Web 開発・動作確認手順

このドキュメントでは、Ktor バックエンドと Compose for Web フロントエンドの開発から動作確認までの手順をまとめています。

## 📋 目次

1. [開発環境のセットアップ](#開発環境のセットアップ)
2. [プロジェクト構成](#プロジェクト構成)
3. [開発の流れ](#開発の流れ)
4. [ビルド・実行手順](#ビルド実行手順)
5. [動作確認手順](#動作確認手順)
6. [トラブルシューティング](#トラブルシューティング)

---

## 開発環境のセットアップ

### 前提条件

- **JDK**: 17以上
- **Docker**: PostgreSQL用
- **Amper**: プロジェクトに含まれている（`./amper`）
- **ブラウザ**: Chrome 119+, Firefox 120+, Safari 17.4+

### 初回セットアップ

1. **リポジトリのクローン**
```bash
cd examples/ktor
```

2. **PostgreSQLの起動**
```bash
docker-compose up -d
```

3. **データベースの確認**
```bash
docker-compose ps
# postgres が healthy になっていることを確認
```

---

## プロジェクト構成

```
examples/ktor/
├── project.yaml              # Amperマルチモジュール設定
├── module.yaml               # Ktorサーバー設定（jvm/app）
├── src/                      # Ktorサーバーのソースコード
│   ├── Application.kt        # アプリケーションエントリーポイント
│   ├── Routing.kt           # ルーティング設定
│   ├── api/                 # REST API
│   ├── database/            # データベース層
│   └── repository/          # リポジトリ層
├── resources/               # リソースファイル
│   ├── index.html          # フロントエンド用HTML
│   └── application.yaml    # Ktor設定
├── web-app/                # Compose for Webフロントエンド
│   ├── module.yaml         # フロントエンド設定（js/app）
│   └── src/
│       ├── Main.kt         # エントリーポイント
│       ├── ui/             # UIコンポーネント
│       ├── api/            # APIクライアント
│       └── model/          # データモデル
└── build/                  # ビルド成果物
    └── tasks/
        └── _web-app_linkJs/
            └── web-app.mjs  # 生成されたJavaScript
```

---

## 開発の流れ

### 1. バックエンド（Ktor）の開発

#### 新しいAPIエンドポイントの追加

**手順:**

1. **DTOクラスの作成** (`src/api/dto/`)
```kotlin
// src/api/dto/YourDto.kt
@Serializable
data class YourResponse(
    val id: String,
    val data: String
)
```

2. **APIルートの追加** (`src/api/YourRoutes.kt`)
```kotlin
// src/api/YourRoutes.kt
fun Route.yourRoutes() {
    route("/api/your-resource") {
        get {
            call.respond(YourResponse("1", "data"))
        }
    }
}
```

3. **ルーティングに登録** (`src/Routing.kt`)
```kotlin
fun Application.configureRouting() {
    routing {
        // 既存のルート...
        yourRoutes()  // 追加
    }
}
```

4. **ビルド・実行**
```bash
./amper build --module ktor
./amper run --module ktor
```

5. **動作確認**
```bash
curl http://localhost:8080/api/your-resource
```

#### リポジトリ層の変更

1. **リポジトリメソッドの追加** (`src/repository/`)
2. **テストの作成** (`test/repository/`)
3. **テスト実行**
```bash
./amper test --module ktor
```

---

### 2. フロントエンド（Compose for Web）の開発

#### 新しいUIコンポーネントの追加

**手順:**

1. **Composable関数の作成** (`web-app/src/ui/`)
```kotlin
// web-app/src/ui/YourComponent.kt
@Composable
fun YourComponent(data: String) {
    Div(attrs = {
        style {
            padding(20.px)
        }
    }) {
        Text(data)
    }
}
```

2. **必要なimportを追加**
```kotlin
import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.*
import org.jetbrains.compose.web.css.*
```

3. **App.ktに組み込み**
```kotlin
@Composable
fun App() {
    // ... 既存のコード

    YourComponent("Hello")  // 追加
}
```

#### APIクライアントの追加

1. **APIメソッドの追加** (`web-app/src/api/TodoApi.kt`)
```kotlin
suspend fun fetchYourData(): YourData {
    return client.get("$baseUrl/api/your-resource").body()
}
```

2. **データモデルの作成** (`web-app/src/model/`)
```kotlin
@Serializable
data class YourData(val id: String, val value: String)
```

#### スタイリング

**inline styleの使用:**
```kotlin
Div(attrs = {
    style {
        backgroundColor(Color("#f5f5f5"))
        padding(20.px)
        borderRadius(8.px)
        // カスタムプロパティ
        property("box-shadow", "0 2px 4px rgba(0,0,0,0.1)")
    }
}) { /* ... */ }
```

**注意点:**
- `lineHeight`, `margin` などは `property()` を使用
- `InputType` は `org.jetbrains.compose.web.attributes.*` からimport

---

## ビルド・実行手順

### 開発モードでの実行

#### 方法1: 個別ビルド（推奨）

```bash
# 1. web-appをビルド
./amper build

# 2. Ktorサーバーを起動
./amper run --module ktor
```

サーバーが起動したら、ブラウザで http://localhost:8080 にアクセス

#### 方法2: 一括ビルド

```bash
# すべてをビルドしてKtorを起動
./amper build && ./amper run --module ktor
```

### バックグラウンドでの実行

```bash
# バックグラウンドで起動
./amper run --module ktor &

# プロセスIDを確認
echo $!

# 停止する場合
kill <PID>

# またはポートで検索して停止
lsof -ti:8080 | xargs kill
```

### ファイル変更時の再ビルド

**web-appを変更した場合:**
```bash
# 1. Ktorサーバーを停止（Ctrl+C）
# 2. web-appを再ビルド
./amper build
# 3. Ktorサーバーを再起動
./amper run --module ktor
```

**Ktorサーバーを変更した場合:**
```bash
# 1. サーバーを停止（Ctrl+C）
# 2. 再ビルド・起動
./amper build --module ktor && ./amper run --module ktor
```

---

## 動作確認手順

### 1. ヘルスチェック

```bash
curl http://localhost:8080/health
# 期待される出力: OK
```

### 2. REST API の確認

#### Todo一覧を取得
```bash
curl http://localhost:8080/api/todos | jq
```

**期待される出力:**
```json
{
  "todos": [...],
  "count": N
}
```

#### Todoを作成
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "テストTodo",
    "description": "説明",
    "createdBy": "test-user"
  }' | jq
```

#### Todoを更新
```bash
curl -X PUT http://localhost:8080/api/todos/<ID> \
  -H "Content-Type: application/json" \
  -d '{
    "isCompleted": true
  }' | jq
```

#### Todoを削除
```bash
curl -X DELETE http://localhost:8080/api/todos/<ID> | jq
```

### 3. フロントエンドの確認

#### ブラウザでアクセス

1. **URLを開く**
   ```
   http://localhost:8080/
   ```

2. **開発者ツールを開く** (F12)
   - **Console**: エラーがないか確認
   - **Network**:
     - `web-app.mjs` が 200 OK で読み込まれているか
     - `/api/todos` へのリクエストが成功しているか

3. **機能テスト**
   - ✅ Todo一覧が表示される
   - ✅ 新しいTodoを追加できる
   - ✅ Todoのチェックボックスで完了/未完了を切り替えられる
   - ✅ Todoを削除できる

#### 静的ファイルの確認

```bash
# index.htmlの取得
curl http://localhost:8080/ | head -30

# JavaScriptファイルの取得
curl -I http://localhost:8080/static/web-app.mjs
# 期待される出力: HTTP/1.1 200 OK
```

---

## トラブルシューティング

### ❌ ポート8080が既に使用されている

**エラーメッセージ:**
```
java.net.BindException: Address already in use
```

**解決方法:**
```bash
# ポート8080を使用しているプロセスを確認
lsof -i:8080

# プロセスを終了
lsof -ti:8080 | xargs kill -9
```

### ❌ PostgreSQLに接続できない

**エラーメッセージ:**
```
PSQLException: Connection refused
```

**解決方法:**
```bash
# PostgreSQLの状態を確認
docker-compose ps

# 起動していない場合
docker-compose up -d

# ログを確認
docker-compose logs postgres
```

### ❌ web-app.mjsが404エラー

**症状:**
- ブラウザで白い画面が表示される
- Console に404エラーが表示される

**解決方法:**
```bash
# 1. web-appをビルド
./amper build

# 2. ビルド成果物を確認
ls -lh build/tasks/_web-app_linkJs/web-app.mjs

# 3. ファイルが存在することを確認してからKtorを再起動
./amper run --module ktor
```

### ❌ Compose for Webのビルドエラー

**よくあるエラー:**

1. **`InputType` が見つからない**
   ```kotlin
   import org.jetbrains.compose.web.attributes.*  // 追加
   ```

2. **`lineHeight` の型エラー**
   ```kotlin
   // ❌ 間違い
   lineHeight(1.5)

   // ✅ 正しい
   property("line-height", "1.5")
   ```

3. **`margin` の型エラー**
   ```kotlin
   // ❌ 間違い
   margin(0.px, "auto")

   // ✅ 正しい
   property("margin", "0 auto")
   ```

### ❌ API リクエストがCORSエラーになる

**症状:**
```
Access to fetch at 'http://localhost:8080/api/todos' has been blocked by CORS policy
```

**解決方法:**

`src/Application.kt` でCORS設定を確認:
```kotlin
install(CORS) {
    anyHost() // 開発環境用
    allowHeader(HttpHeaders.ContentType)
    allowMethod(HttpMethod.Get)
    allowMethod(HttpMethod.Post)
    allowMethod(HttpMethod.Put)
    allowMethod(HttpMethod.Delete)
}
```

### ❌ Amperコマンドが見つからない

```bash
# 実行権限を付与
chmod +x ./amper

# または絶対パスで実行
/Users/ichien/ghq/github.com/ichien178/server-side-kotlin-learnings/examples/ktor/amper build
```

---

## 便利なコマンド集

### データベース操作

```bash
# PostgreSQLコンテナに接続
docker exec -it server-side-kotlin-learning-ktor-postgres psql -U ichien -d main

# データベース内でSQLを実行
# SELECT * FROM todos;
# \q で終了
```

### ログ確認

```bash
# PostgreSQLのログ
docker-compose logs -f postgres

# Ktorサーバーのログ
# 標準出力に表示されます
```

### クリーンビルド

```bash
# ビルドキャッシュをクリア
rm -rf build/

# 再ビルド
./amper build
```

### テスト実行

```bash
# すべてのテストを実行
./amper test

# 特定のモジュールのみ
./amper test --module ktor
```

---

## 開発のベストプラクティス

### 1. コードフォーマット

- IntelliJ IDEAの自動フォーマット機能を使用
- コミット前に必ず整形

### 2. コミットメッセージ

Conventional Commits形式を使用:
```
feat: Todo削除機能を追加
fix: Todo更新時のバグを修正
chore: 依存関係を更新
docs: READMEを更新
```

### 3. エラーハンドリング

**バックエンド:**
```kotlin
try {
    // 処理
} catch (e: Exception) {
    call.respond(HttpStatusCode.InternalServerError,
        ErrorResponse.internalError(e.message))
}
```

**フロントエンド:**
```kotlin
try {
    val todos = api.fetchTodos()
    // 処理
} catch (e: Exception) {
    errorMessage = "読み込みに失敗しました: ${e.message}"
}
```

### 4. ログ出力

```kotlin
// バックエンド
application.log.info("Processing request: ${call.request.uri}")

// フロントエンド
console.log("Loaded todos: ${todos.size}")
console.error("Failed to load", e)
```

---

## 参考リンク

- **Ktor Documentation**: https://ktor.io/docs/
- **Compose for Web**: https://github.com/JetBrains/compose-multiplatform
- **Amper**: https://github.com/JetBrains/amper
- **Kotlin Serialization**: https://github.com/Kotlin/kotlinx.serialization
- **Exposed ORM**: https://github.com/JetBrains/Exposed

---

## まとめ

### 基本的な開発サイクル

1. **機能の設計** → 要件を明確にする
2. **バックエンドAPI実装** → DTO、ルート、リポジトリ
3. **APIテスト** → curlやPostmanで確認
4. **フロントエンド実装** → UIコンポーネント、APIクライアント
5. **統合テスト** → ブラウザで動作確認
6. **リファクタリング** → コード整理、最適化

### クイックスタート（既存プロジェクト）

```bash
# 1. PostgreSQL起動
docker-compose up -d

# 2. ビルド
./amper build

# 3. 実行
./amper run --module ktor

# 4. ブラウザでアクセス
# http://localhost:8080
```

以上で開発・動作確認の手順は完了です！🎉
