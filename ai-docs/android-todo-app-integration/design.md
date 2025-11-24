# Android Todo アプリケーション - API連携設計

## 概要

既存のKtorサーバーAPIと連携して、Todoの閲覧・登録機能を持つAndroidアプリケーションを実装します。
Kotlin Multiplatform、Jetpack Compose、Ktor Clientを活用した現代的なAndroidアプリケーション開発を学びます。

**ブランチ:** `ichien/android-todo-app-integration`

---

## 1. 要件定義

### 1.1 機能要件

| ID | 機能 | 説明 | 優先度 |
|----|------|------|--------|
| F01 | Todo一覧表示 | サーバーから取得したTodo一覧を表示 | High |
| F02 | Todo作成 | 新しいTodoをサーバーに送信して作成 | High |
| F03 | Todo完了切替 | Todoの完了状態を切り替え | Medium |
| F04 | エラー表示 | API通信エラーを適切にユーザーに通知 | High |
| F05 | ローディング表示 | API通信中のローディング状態を表示 | Medium |

### 1.2 非機能要件

| ID | 項目 | 説明 |
|----|------|------|
| NF01 | 可読性 | コードは初心者にも理解しやすい構造で実装 |
| NF02 | 保守性 | レイヤーアーキテクチャに従った実装 |
| NF03 | パフォーマンス | UI操作はメインスレッドをブロックしない |
| NF04 | エラーハンドリング | 適切な例外処理とユーザーへのフィードバック |

---

## 2. システム構成

### 2.1 アーキテクチャ図

```
┌─────────────────────────────────────────┐
│          Presentation Layer              │
│  ┌─────────────┐      ┌──────────────┐ │
│  │ MainActivity│──────│ TodoScreen   │ │
│  │   (Entry)   │      │ (Composable) │ │
│  └─────────────┘      └──────────────┘ │
│                             │            │
│                       ┌─────▼─────────┐ │
│                       │ TodoViewModel │ │
│                       └───────────────┘ │
└─────────────────────────┬───────────────┘
                          │
┌─────────────────────────▼───────────────┐
│            Domain Layer                  │
│  ┌────────────────────────────────────┐ │
│  │  TodoRepository (Interface)        │ │
│  └────────────────────────────────────┘ │
└─────────────────────────┬───────────────┘
                          │
┌─────────────────────────▼───────────────┐
│            Data Layer                    │
│  ┌────────────────────────────────────┐ │
│  │  TodoRepositoryImpl                │ │
│  │  (Ktor Client HTTP通信)           │ │
│  └────────────────────────────────────┘ │
│                                          │
│  ┌────────────────────────────────────┐ │
│  │  DTOs (Data Transfer Objects)      │ │
│  │  - TodoResponse                    │ │
│  │  - CreateTodoRequest               │ │
│  │  - UpdateTodoRequest               │ │
│  └────────────────────────────────────┘ │
└──────────────────────────────────────────┘
                   │
                   │ HTTP/JSON
                   ▼
        ┌──────────────────┐
        │  Ktor Server API │
        │  localhost:8080  │
        └──────────────────┘
```

### 2.2 技術スタック

| レイヤー | 技術 | 用途 |
|----------|------|------|
| UI | Jetpack Compose | 宣言的UI構築 |
| 状態管理 | ViewModel + State | UI状態の管理 |
| 非同期処理 | Kotlin Coroutines | バックグラウンド処理 |
| HTTP通信 | Ktor Client | REST API通信 |
| シリアライゼーション | kotlinx.serialization | JSON <-> Kotlin オブジェクト変換 |
| ビルドツール | Amper | プロジェクトビルド |

---

## 3. API仕様（Ktorサーバー）

### 3.1 ベースURL

```
http://10.0.2.2:8080  (Androidエミュレータから localhost へのアクセス)
```

> **重要:** Androidエミュレータでは `localhost` の代わりに `10.0.2.2` を使用します。
> - 参考: [Android Emulator networking](https://developer.android.com/studio/run/emulator-networking)

### 3.2 エンドポイント

#### GET /api/todos
Todo一覧を取得

**レスポンス例:**
```json
{
  "todos": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "title": "Kotlinを学ぶ",
      "description": "Compose for Webの使い方",
      "isCompleted": false,
      "createdAt": "2025-01-15T10:30:00Z",
      "updatedAt": "2025-01-15T10:30:00Z",
      "createdBy": "ichien"
    }
  ],
  "count": 1
}
```

#### POST /api/todos
新しいTodoを作成

**リクエスト例:**
```json
{
  "title": "Kotlinを学ぶ",
  "description": "Compose for Webの使い方",
  "createdBy": "ichien"
}
```

**レスポンス:** `201 Created` + TodoResponse

#### PUT /api/todos/{id}
Todoを更新

**リクエスト例:**
```json
{
  "title": "更新されたタイトル",
  "isCompleted": true
}
```

**レスポンス:** `200 OK` + TodoResponse

---

## 4. データモデル設計

### 4.1 DTOs（Data Transfer Objects）

サーバーAPIとの通信用データクラス

```kotlin
@Serializable
data class TodoResponse(
    val id: String,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val createdBy: String
)

@Serializable
data class TodoListResponse(
    val todos: List<TodoResponse>,
    val count: Int
)

@Serializable
data class CreateTodoRequest(
    val title: String,
    val description: String? = null,
    val createdBy: String
)

@Serializable
data class UpdateTodoRequest(
    val title: String? = null,
    val description: String? = null,
    val isCompleted: Boolean? = null
)
```

### 4.2 UI State

```kotlin
data class TodoUiState(
    val todos: List<TodoResponse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

---

## 5. 実装詳細

### 5.1 ディレクトリ構造

```
android-app/
└── src/
    ├── MainActivity.kt           (エントリーポイント)
    ├── data/
    │   ├── dto/
    │   │   ├── TodoResponse.kt
    │   │   ├── CreateTodoRequest.kt
    │   │   └── UpdateTodoRequest.kt
    │   ├── repository/
    │   │   └── TodoRepository.kt
    │   └── api/
    │       └── KtorClient.kt
    ├── ui/
    │   ├── TodoScreen.kt         (メインUI)
    │   ├── components/
    │   │   ├── TodoItem.kt
    │   │   └── AddTodoDialog.kt
    │   └── viewmodel/
    │       └── TodoViewModel.kt
    └── util/
        └── Constants.kt
```

### 5.2 Ktor Client設定

```kotlin
val client = HttpClient(Android) {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
        })
    }
    install(Logging) {
        logger = Logger.DEFAULT
        level = LogLevel.BODY
    }
}
```

- **参考ドキュメント:**
  - [Ktor Client for Android](https://ktor.io/docs/client-engines.html#android)
  - [Content Negotiation](https://ktor.io/docs/serialization-client.html)

### 5.3 Repository実装

```kotlin
interface TodoRepository {
    suspend fun getAllTodos(): Result<TodoListResponse>
    suspend fun createTodo(request: CreateTodoRequest): Result<TodoResponse>
    suspend fun updateTodo(id: String, request: UpdateTodoRequest): Result<TodoResponse>
}

class TodoRepositoryImpl(private val client: HttpClient) : TodoRepository {
    companion object {
        private const val BASE_URL = "http://10.0.2.2:8080"
    }

    override suspend fun getAllTodos(): Result<TodoListResponse> = runCatching {
        client.get("$BASE_URL/api/todos").body()
    }

    // ...
}
```

- **参考ドキュメント:**
  - [Kotlin Result](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin/-result/)
  - [Ktor Client Requests](https://ktor.io/docs/request.html)

### 5.4 ViewModel実装

```kotlin
class TodoViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    var uiState by mutableStateOf(TodoUiState())
        private set

    fun loadTodos() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)
            repository.getAllTodos()
                .onSuccess { response ->
                    uiState = uiState.copy(
                        todos = response.todos,
                        isLoading = false,
                        error = null
                    )
                }
                .onFailure { error ->
                    uiState = uiState.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
        }
    }

    // ...
}
```

- **参考ドキュメント:**
  - [ViewModel Overview](https://developer.android.com/topic/libraries/architecture/viewmodel)
  - [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### 5.5 UI実装（Compose）

```kotlin
@Composable
fun TodoScreen(viewModel: TodoViewModel) {
    val uiState = viewModel.uiState

    LaunchedEffect(Unit) {
        viewModel.loadTodos()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.error != null -> ErrorMessage(uiState.error)
            else -> TodoList(
                todos = uiState.todos,
                onToggleComplete = { id -> viewModel.toggleTodoComplete(id) }
            )
        }
    }
}
```

- **参考ドキュメント:**
  - [Jetpack Compose Basics](https://developer.android.com/jetpack/compose/documentation)
  - [State and Jetpack Compose](https://developer.android.com/jetpack/compose/state)
  - [Side-effects in Compose](https://developer.android.com/jetpack/compose/side-effects)

---

## 6. エラーハンドリング

### 6.1 エラーケースと対応

| エラーケース | 対応 |
|-------------|------|
| ネットワーク接続エラー | "ネットワーク接続を確認してください" |
| タイムアウト | "サーバーとの通信がタイムアウトしました" |
| サーバーエラー (5xx) | "サーバーエラーが発生しました" |
| クライアントエラー (4xx) | サーバーからのエラーメッセージを表示 |
| パースエラー | "データの取得に失敗しました" |

### 6.2 実装方針

- `Result` 型を使用した関数型エラーハンドリング
- ユーザーフレンドリーなエラーメッセージ
- リトライ機能（将来的な実装）

---

## 7. テスト計画

### 7.1 動作確認項目

1. **Todo一覧取得**
   - [ ] サーバーが起動していることを確認
   - [ ] アプリ起動時にTodo一覧が表示される
   - [ ] ローディング表示が正しく動作する

2. **Todo作成**
   - [ ] 新しいTodoを作成できる
   - [ ] 作成後、一覧が自動更新される
   - [ ] バリデーションエラーが表示される

3. **Todo完了切替**
   - [ ] チェックボックスで完了状態を切り替えられる
   - [ ] サーバー側の状態が更新される

4. **エラーハンドリング**
   - [ ] サーバーが停止している場合のエラー表示
   - [ ] ネットワーク切断時のエラー表示

---

## 8. 学習ポイント

このプロジェクトを通じて以下を学びます：

### 8.1 Kotlin言語

- データクラスとシリアライゼーション
- コルーチンと非同期処理
- Result型を使った関数型エラーハンドリング
- 拡張関数の活用

### 8.2 Android開発

- **Jetpack Compose**: 宣言的UIプログラミング
  - [公式ドキュメント](https://developer.android.com/jetpack/compose)
- **ViewModel**: UI状態管理とライフサイクル
  - [公式ガイド](https://developer.android.com/topic/libraries/architecture/viewmodel)
- **StateFlow/State**: リアクティブな状態管理

### 8.3 HTTP通信

- **Ktor Client**: Kotlin製HTTPクライアント
  - [公式ドキュメント](https://ktor.io/docs/client.html)
- REST APIの設計と利用
- Content Negotiation（JSON）

### 8.4 アーキテクチャ

- レイヤーアーキテクチャ
- Repository パターン
- 依存性の注入（将来的にHiltへ移行可能）

---

## 9. 今後の拡張案

- **依存性注入**: Hilt導入
- **永続化**: Room Database でオフライン対応
- **UI改善**: Material Design 3 コンポーネントの活用
- **テスト**: Unit Test、UI Test の追加
- **詳細画面**: Todo詳細表示・編集画面
- **削除機能**: Todo削除API連携

---

## 10. 参考リンク

### 公式ドキュメント

- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Android Developers](https://developer.android.com/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Ktor Documentation](https://ktor.io/docs/welcome.html)
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)

### ベストプラクティス

- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- [Android Architecture Blueprints](https://github.com/android/architecture-samples)

---

**作成日**: 2025-01-19
**最終更新**: 2025-01-19
