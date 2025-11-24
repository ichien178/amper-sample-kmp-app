package jp.ichien178.sample.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import jp.ichien178.sample.app.data.dto.CreateTodoRequest
import jp.ichien178.sample.app.data.dto.UpdateTodoRequest
import jp.ichien178.sample.app.data.repository.TodoRepository
import kotlinx.coroutines.launch

/**
 * Todo ViewModel
 *
 * Todo画面のビジネスロジックと状態管理を担当するViewModel。
 * UIイベントを受け取り、Repositoryと通信してデータを取得・更新し、
 * UI状態を更新する。
 *
 * 主な責務:
 * 1. Todo一覧の取得と管理
 * 2. Todo作成処理
 * 3. Todo完了状態の切り替え
 * 4. エラーハンドリング
 * 5. ローディング状態の管理
 *
 * @property repository Todoリポジトリ
 *
 * 使用例:
 * ```kotlin
 * @Composable
 * fun TodoScreen(viewModel: TodoViewModel = viewModel()) {
 *     val uiState = viewModel.uiState
 *
 *     LaunchedEffect(Unit) {
 *         viewModel.loadTodos()
 *     }
 *
 *     // UIの実装...
 * }
 * ```
 *
 * 参考:
 * - [ViewModel Overview](https://developer.android.com/topic/libraries/architecture/viewmodel)
 * - [ViewModelScope](https://developer.android.com/topic/libraries/architecture/coroutines#viewmodelscope)
 * - [State in Compose](https://developer.android.com/jetpack/compose/state)
 */
class TodoViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    /**
     * UI状態
     *
     * mutableStateOf により、この値が変更されるとComposeが自動的に再描画される。
     * private set により、外部からは読み取り専用となり、
     * ViewModelのメソッドを通じてのみ更新できる。
     */
    var uiState by mutableStateOf(TodoUiState())
        private set

    /**
     * Todo一覧を読み込む
     *
     * サーバーからTodo一覧を取得し、UI状態を更新する。
     * viewModelScope を使用することで、ViewModelが破棄されたときに
     * 自動的にコルーチンがキャンセルされる。
     *
     * 処理の流れ:
     * 1. isLoading = true に設定
     * 2. repositoryからTodo一覧を取得
     * 3. 成功時: todos を更新、isLoading = false
     * 4. 失敗時: error メッセージを設定、isLoading = false
     */
    fun loadTodos() {
        viewModelScope.launch {
            // ローディング開始
            uiState = uiState.copy(isLoading = true)

            // APIからTodo一覧を取得
            repository.getAllTodos()
                .onSuccess { response ->
                    // 成功時: Todo一覧を更新
                    uiState = uiState.copy(
                        todos = response.todos,
                        isLoading = false,
                        error = null
                    )
                }
                .onFailure { error ->
                    // 失敗時: エラーメッセージを設定
                    uiState = uiState.copy(
                        isLoading = false,
                        error = error.message ?: "Unknown error occurred"
                    )
                }
        }
    }

    /**
     * 新しいTodoを作成
     *
     * サーバーに新しいTodoを作成するリクエストを送信し、
     * 成功した場合はTodo一覧を再読み込みする。
     *
     * @param title Todoのタイトル
     * @param description Todoの説明（オプション）
     * @param createdBy 作成者のユーザー名
     *
     * 処理の流れ:
     * 1. CreateTodoRequestを作成
     * 2. repositoryにTodo作成をリクエスト
     * 3. 成功時: loadTodos() を呼び出して一覧を再読み込み
     * 4. 失敗時: error メッセージを設定
     */
    fun createTodo(title: String, description: String?, createdBy: String) {
        viewModelScope.launch {
            val request = CreateTodoRequest(
                title = title,
                description = description,
                createdBy = createdBy
            )

            repository.createTodo(request)
                .onSuccess {
                    // 成功時: Todo一覧を再読み込み
                    loadTodos()
                }
                .onFailure { error ->
                    // 失敗時: エラーメッセージを設定
                    uiState = uiState.copy(
                        error = error.message ?: "Failed to create todo"
                    )
                }
        }
    }

    /**
     * Todoの完了状態を切り替える
     *
     * 指定されたIDのTodoの完了状態を反転させる。
     *
     * @param todoId 完了状態を切り替えるTodoのUUID
     *
     * 処理の流れ:
     * 1. 現在のTodoリストから対象のTodoを検索
     * 2. UpdateTodoRequestを作成（isCompletedを反転）
     * 3. repositoryに更新をリクエスト
     * 4. 成功時: loadTodos() を呼び出して一覧を再読み込み
     * 5. 失敗時: error メッセージを設定
     */
    fun toggleTodoComplete(todoId: String) {
        viewModelScope.launch {
            // 対象のTodoを検索
            val todo = uiState.todos.find { it.id == todoId } ?: run {
                uiState = uiState.copy(error = "Todo not found")
                return@launch
            }

            // UpdateTodoRequestを作成（完了状態を反転）
            val request = UpdateTodoRequest(isCompleted = !todo.isCompleted)

            repository.updateTodo(todoId, request)
                .onSuccess {
                    // 成功時: Todo一覧を再読み込み
                    loadTodos()
                }
                .onFailure { error ->
                    // 失敗時: エラーメッセージを設定
                    uiState = uiState.copy(
                        error = error.message ?: "Failed to update todo"
                    )
                }
        }
    }

    /**
     * エラーメッセージをクリア
     *
     * UIでエラーメッセージを表示した後、ユーザーがエラーを確認したら
     * このメソッドを呼び出してエラー状態をクリアする。
     */
    fun clearError() {
        uiState = uiState.copy(error = null)
    }
}
