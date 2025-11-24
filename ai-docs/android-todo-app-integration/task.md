# Android Todo アプリケーション - タスク管理

**ブランチ:** `ichien/android-todo-app-integration`
**作成日:** 2025-01-19

---

## タスク進捗サマリー

| フェーズ | 状態 | 完了率 |
|---------|------|--------|
| 1. 環境準備 | 🔄 進行中 | 0% |
| 2. データ層実装 | ⏳ 未着手 | 0% |
| 3. ビジネスロジック層実装 | ⏳ 未着手 | 0% |
| 4. プレゼンテーション層実装 | ⏳ 未着手 | 0% |
| 5. テスト・動作確認 | ⏳ 未着手 | 0% |
| 6. ドキュメント作成 | ⏳ 未着手 | 0% |

**凡例:** ✅ 完了 | 🔄 進行中 | ⏳ 未着手 | ❌ ブロック中

---

## Phase 1: 環境準備

### 1.1 ブランチ作成とドキュメント準備

- [x] ブランチ `ichien/android-todo-app-integration` 作成
- [x] `ai-docs/android-todo-app-integration/design.md` 作成
- [x] `ai-docs/android-todo-app-integration/task.md` 作成

### 1.2 依存関係の確認

- [ ] `android-app/module.yaml` の依存関係を確認
- [ ] Ktor Client依存が正しく設定されているか確認
  - `io.ktor:ktor-client-core`
  - `io.ktor:ktor-client-android` (Engine)
  - `io.ktor:ktor-client-content-negotiation`
  - `io.ktor:ktor-serialization-kotlinx-json`
- [ ] 必要に応じて `module.yaml` を更新

**参考:**
- [Ktor Client Engines](https://ktor.io/docs/client-engines.html)

---

## Phase 2: データ層実装

### 2.1 ディレクトリ構造作成

- [ ] `android-app/src/data/` ディレクトリ作成
- [ ] `android-app/src/data/dto/` ディレクトリ作成
- [ ] `android-app/src/data/api/` ディレクトリ作成
- [ ] `android-app/src/data/repository/` ディレクトリ作成

### 2.2 DTOクラス作成

#### 2.2.1 TodoResponse.kt

- [ ] `TodoResponse` データクラス作成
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
  ```
- [ ] KDocコメント追加

**ファイル:** `android-app/src/data/dto/TodoResponse.kt`

#### 2.2.2 TodoListResponse.kt

- [ ] `TodoListResponse` データクラス作成
  ```kotlin
  @Serializable
  data class TodoListResponse(
      val todos: List<TodoResponse>,
      val count: Int
  )
  ```

**ファイル:** `android-app/src/data/dto/TodoListResponse.kt`

#### 2.2.3 CreateTodoRequest.kt

- [ ] `CreateTodoRequest` データクラス作成
  ```kotlin
  @Serializable
  data class CreateTodoRequest(
      val title: String,
      val description: String? = null,
      val createdBy: String
  )
  ```

**ファイル:** `android-app/src/data/dto/CreateTodoRequest.kt`

#### 2.2.4 UpdateTodoRequest.kt

- [ ] `UpdateTodoRequest` データクラス作成
  ```kotlin
  @Serializable
  data class UpdateTodoRequest(
      val title: String? = null,
      val description: String? = null,
      val isCompleted: Boolean? = null
  )
  ```

**ファイル:** `android-app/src/data/dto/UpdateTodoRequest.kt`

**学習ポイント:**
- `@Serializable` アノテーションの役割
- kotlinx.serialization の仕組み
- データクラスのデフォルト値

**参考:**
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
- [Data Classes](https://kotlinlang.org/docs/data-classes.html)

### 2.3 Ktor Client設定

#### 2.3.1 Constants.kt

- [ ] 定数管理クラス作成
  ```kotlin
  object ApiConstants {
      const val BASE_URL = "http://10.0.2.2:8080"
      const val TODOS_ENDPOINT = "/api/todos"
  }
  ```

**ファイル:** `android-app/src/util/Constants.kt`

**学習ポイント:**
- `10.0.2.2` はAndroidエミュレータからlocalhostへアクセスするための特別なIP
- 実機の場合は開発マシンのIPアドレスを使用

**参考:**
- [Android Emulator networking](https://developer.android.com/studio/run/emulator-networking)

#### 2.3.2 KtorClient.kt

- [ ] HttpClient インスタンス作成
  ```kotlin
  object KtorClientFactory {
      fun create(): HttpClient {
          return HttpClient(Android) {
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
      }
  }
  ```

**ファイル:** `android-app/src/data/api/KtorClient.kt`

**学習ポイント:**
- `HttpClient` の設定方法
- `ContentNegotiation` プラグインの役割
- `Logging` プラグインでデバッグを効率化

**参考:**
- [Ktor Client Configuration](https://ktor.io/docs/client-create-and-configure.html)
- [Content Negotiation](https://ktor.io/docs/serialization-client.html)

### 2.4 Repositoryインターフェース作成

- [ ] `TodoRepository` インターフェース定義
  ```kotlin
  interface TodoRepository {
      suspend fun getAllTodos(): Result<TodoListResponse>
      suspend fun createTodo(request: CreateTodoRequest): Result<TodoResponse>
      suspend fun updateTodo(id: String, request: UpdateTodoRequest): Result<TodoResponse>
  }
  ```

**ファイル:** `android-app/src/data/repository/TodoRepository.kt`

**学習ポイント:**
- `suspend` 関数の意味
- `Result` 型を使ったエラーハンドリング
- インターフェースによる抽象化

**参考:**
- [Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [Result](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin/-result/)

### 2.5 Repository実装

- [ ] `TodoRepositoryImpl` クラス作成
- [ ] `getAllTodos()` 実装
  ```kotlin
  override suspend fun getAllTodos(): Result<TodoListResponse> = runCatching {
      client.get("${ApiConstants.BASE_URL}${ApiConstants.TODOS_ENDPOINT}").body()
  }
  ```
- [ ] `createTodo()` 実装
  ```kotlin
  override suspend fun createTodo(request: CreateTodoRequest): Result<TodoResponse> = runCatching {
      client.post("${ApiConstants.BASE_URL}${ApiConstants.TODOS_ENDPOINT}") {
          contentType(ContentType.Application.Json)
          setBody(request)
      }.body()
  }
  ```
- [ ] `updateTodo()` 実装
  ```kotlin
  override suspend fun updateTodo(id: String, request: UpdateTodoRequest): Result<TodoResponse> = runCatching {
      client.put("${ApiConstants.BASE_URL}${ApiConstants.TODOS_ENDPOINT}/$id") {
          contentType(ContentType.Application.Json)
          setBody(request)
      }.body()
  }
  ```

**ファイル:** `android-app/src/data/repository/TodoRepositoryImpl.kt`

**学習ポイント:**
- `runCatching` で例外を `Result` に変換
- Ktor Client のHTTPメソッド（get, post, put）
- `body()` 拡張関数で自動デシリアライゼーション

**参考:**
- [Ktor Client Requests](https://ktor.io/docs/request.html)
- [Ktor Client Response](https://ktor.io/docs/response.html)

---

## Phase 3: ビジネスロジック層実装

### 3.1 UI State定義

- [ ] `TodoUiState` データクラス作成
  ```kotlin
  data class TodoUiState(
      val todos: List<TodoResponse> = emptyList(),
      val isLoading: Boolean = false,
      val error: String? = null
  )
  ```

**ファイル:** `android-app/src/ui/viewmodel/TodoUiState.kt`

### 3.2 ViewModel作成

#### 3.2.1 TodoViewModel基本構造

- [ ] `TodoViewModel` クラス作成
- [ ] `uiState` State 変数定義
  ```kotlin
  var uiState by mutableStateOf(TodoUiState())
      private set
  ```

**ファイル:** `android-app/src/ui/viewmodel/TodoViewModel.kt`

#### 3.2.2 Todo一覧取得機能

- [ ] `loadTodos()` 関数実装
  ```kotlin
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
                      error = error.message ?: "Unknown error"
                  )
              }
      }
  }
  ```

**学習ポイント:**
- `viewModelScope` でコルーチンを安全に実行
- `copy()` でイミュータブルな状態更新
- `onSuccess` / `onFailure` でResult型を処理

**参考:**
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [ViewModelScope](https://developer.android.com/topic/libraries/architecture/coroutines#viewmodelscope)

#### 3.2.3 Todo作成機能

- [ ] `createTodo()` 関数実装
  ```kotlin
  fun createTodo(title: String, description: String?, createdBy: String) {
      viewModelScope.launch {
          val request = CreateTodoRequest(title, description, createdBy)
          repository.createTodo(request)
              .onSuccess {
                  loadTodos() // 一覧を再読み込み
              }
              .onFailure { error ->
                  uiState = uiState.copy(error = error.message)
              }
      }
  }
  ```

#### 3.2.4 Todo完了切替機能

- [ ] `toggleTodoComplete()` 関数実装
  ```kotlin
  fun toggleTodoComplete(todoId: String) {
      viewModelScope.launch {
          val todo = uiState.todos.find { it.id == todoId } ?: return@launch
          val request = UpdateTodoRequest(isCompleted = !todo.isCompleted)

          repository.updateTodo(todoId, request)
              .onSuccess {
                  loadTodos()
              }
              .onFailure { error ->
                  uiState = uiState.copy(error = error.message)
              }
      }
  }
  ```

---

## Phase 4: プレゼンテーション層実装

### 4.1 ディレクトリ構造作成

- [ ] `android-app/src/ui/` ディレクトリ作成
- [ ] `android-app/src/ui/components/` ディレクトリ作成
- [ ] `android-app/src/ui/viewmodel/` ディレクトリ作成

### 4.2 UIコンポーネント作成

#### 4.2.1 TodoItem.kt

- [ ] `TodoItem` Composable作成
  ```kotlin
  @Composable
  fun TodoItem(
      todo: TodoResponse,
      onToggleComplete: (String) -> Unit
  ) {
      Row(
          modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
      ) {
          Checkbox(
              checked = todo.isCompleted,
              onCheckedChange = { onToggleComplete(todo.id) }
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
              Text(
                  text = todo.title,
                  style = MaterialTheme.typography.bodyLarge
              )
              if (todo.description != null) {
                  Text(
                      text = todo.description,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color.Gray
                  )
              }
          }
      }
  }
  ```

**ファイル:** `android-app/src/ui/components/TodoItem.kt`

**学習ポイント:**
- `@Composable` アノテーション
- `Row` と `Column` でレイアウト構築
- `Modifier` でスタイリング
- Material Design 3 コンポーネント

**参考:**
- [Compose Layouts](https://developer.android.com/jetpack/compose/layouts)
- [Material Design 3 in Compose](https://developer.android.com/jetpack/compose/designsystems/material3)

#### 4.2.2 AddTodoDialog.kt

- [ ] `AddTodoDialog` Composable作成
  ```kotlin
  @Composable
  fun AddTodoDialog(
      onDismiss: () -> Unit,
      onConfirm: (title: String, description: String?) -> Unit
  ) {
      var title by remember { mutableStateOf("") }
      var description by remember { mutableStateOf("") }

      AlertDialog(
          onDismissRequest = onDismiss,
          title = { Text("新しいTodo") },
          text = {
              Column {
                  TextField(
                      value = title,
                      onValueChange = { title = it },
                      label = { Text("タイトル") }
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  TextField(
                      value = description,
                      onValueChange = { description = it },
                      label = { Text("説明（任意）") }
                  )
              }
          },
          confirmButton = {
              TextButton(
                  onClick = {
                      if (title.isNotBlank()) {
                          onConfirm(title, description.takeIf { it.isNotBlank() })
                          onDismiss()
                      }
                  }
              ) {
                  Text("作成")
              }
          },
          dismissButton = {
              TextButton(onClick = onDismiss) {
                  Text("キャンセル")
              }
          }
      )
  }
  ```

**ファイル:** `android-app/src/ui/components/AddTodoDialog.kt`

**学習ポイント:**
- `remember` で状態を保持
- `mutableStateOf` で変更可能な状態
- ダイアログの実装パターン

**参考:**
- [State in Compose](https://developer.android.com/jetpack/compose/state)
- [Dialogs](https://developer.android.com/jetpack/compose/components/dialog)

### 4.3 メイン画面実装

#### 4.3.1 TodoScreen.kt

- [ ] `TodoScreen` Composable作成
- [ ] ローディング表示実装
- [ ] エラー表示実装
- [ ] Todo一覧表示実装
- [ ] FAB（Floating Action Button）追加

```kotlin
@Composable
fun TodoScreen(viewModel: TodoViewModel = remember { TodoViewModel(/* inject repository */) }) {
    val uiState = viewModel.uiState
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadTodos()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Todo")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "エラー: ${uiState.error}",
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.loadTodos() }) {
                            Text("再試行")
                        }
                    }
                }
                uiState.todos.isEmpty() -> {
                    Text(
                        text = "Todoがありません",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn {
                        items(uiState.todos) { todo ->
                            TodoItem(
                                todo = todo,
                                onToggleComplete = { viewModel.toggleTodoComplete(it) }
                            )
                            Divider()
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTodoDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, description ->
                viewModel.createTodo(title, description, "android-user")
            }
        )
    }
}
```

**ファイル:** `android-app/src/ui/TodoScreen.kt`

**学習ポイント:**
- `LaunchedEffect` で初期化処理
- `Scaffold` でレイアウト構造
- `LazyColumn` で効率的なリスト表示
- 状態に応じた条件分岐UI

**参考:**
- [Side-effects in Compose](https://developer.android.com/jetpack/compose/side-effects)
- [Lists and grids](https://developer.android.com/jetpack/compose/lists)

### 4.4 MainActivity更新

- [ ] 既存の `MainActivity.kt` を更新
- [ ] `Screen()` を `TodoScreen()` に置き換え

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TodoScreen()
            }
        }
    }
}
```

**ファイル:** `android-app/src/MainActivity.kt`

---

## Phase 5: テスト・動作確認

### 5.1 サーバー起動確認

- [ ] Ktorサーバーが起動していることを確認
  ```bash
  cd examples/ktor
  ./amper run
  ```
- [ ] ブラウザで動作確認: `http://localhost:8080/api/todos`
- [ ] 必要に応じて初期データを作成

### 5.2 ビルド確認

- [ ] Android Studioでプロジェクトを開く
- [ ] Gradleシンクが成功することを確認
- [ ] コンパイルエラーがないことを確認
  ```bash
  cd examples/android-app
  ./amper build
  ```

### 5.3 実行とテスト

#### 5.3.1 基本動作確認

- [ ] エミュレータまたは実機でアプリを起動
- [ ] アプリが正常に起動することを確認
- [ ] クラッシュしないことを確認

#### 5.3.2 Todo一覧表示

- [ ] アプリ起動時にローディング表示が出る
- [ ] サーバーからTodo一覧が取得できる
- [ ] 取得したTodoが画面に表示される
- [ ] 空の場合は「Todoがありません」と表示される

#### 5.3.3 Todo作成

- [ ] FABボタンをタップしてダイアログが開く
- [ ] タイトルと説明を入力できる
- [ ] 「作成」ボタンでTodoが作成される
- [ ] 作成後、一覧に新しいTodoが表示される
- [ ] バリデーションエラーが適切に表示される

#### 5.3.4 Todo完了切替

- [ ] チェックボックスをタップして完了状態を切り替えられる
- [ ] サーバー側の状態が更新される
- [ ] 画面上の表示が更新される

#### 5.3.5 エラーハンドリング

- [ ] サーバーを停止してエラー表示を確認
- [ ] 「再試行」ボタンで再読み込みできる
- [ ] エラーメッセージがユーザーフレンドリー

### 5.4 ログ確認

- [ ] Logcatでネットワーク通信ログを確認
- [ ] APIリクエスト/レスポンスが正しい
- [ ] エラー時に適切なログが出力される

---

## Phase 6: ドキュメント作成

### 6.1 実装ドキュメント

- [ ] `ai-docs/android-todo-app-integration/implementation.md` 作成
- [ ] 実装したクラス一覧をまとめる
- [ ] 各クラスの役割を説明
- [ ] コードスニペットと解説を追加

### 6.2 学習メモ

- [ ] `ai-docs/android-todo-app-integration/learning-notes.md` 作成
- [ ] 学んだKotlin文法をまとめる
- [ ] つまずいたポイントと解決方法を記録
- [ ] 参考になった公式ドキュメントのリンク集

### 6.3 今後の改善案

- [ ] `ai-docs/android-todo-app-integration/future-improvements.md` 作成
- [ ] Hilt導入案
- [ ] Room Database統合案
- [ ] テストコード追加案

---

## 完了条件

以下がすべて満たされた場合、タスク完了とする：

1. ✅ すべてのコードが正しく動作する
2. ✅ サーバーAPIとの通信が正常に行える
3. ✅ Todoの閲覧・登録・完了切替ができる
4. ✅ エラーが適切にハンドリングされる
5. ✅ コードにKDocコメントが記載されている
6. ✅ design.md、task.md、implementation.md が完成している
7. ✅ ビルドエラー、警告がない

---

**最終更新:** 2025-01-19
