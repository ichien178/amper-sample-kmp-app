package jp.ichien178.sample.app.ui.viewmodel

import jp.ichien178.sample.app.data.dto.TodoResponse

/**
 * Todo画面のUI状態
 *
 * Composeで表示するTodo画面の状態を表現するデータクラス。
 * ViewModelがこの状態を管理し、UIはこの状態を監視して描画する。
 *
 * @property todos 表示するTodoのリスト
 * @property isLoading データ読み込み中かどうか
 * @property error エラーメッセージ（エラーがない場合はnull）
 *
 * UI状態の遷移:
 * 1. 初期状態: todos=[], isLoading=false, error=null
 * 2. 読み込み中: todos=[], isLoading=true, error=null
 * 3. 読み込み成功: todos=[...], isLoading=false, error=null
 * 4. 読み込み失敗: todos=[], isLoading=false, error="エラーメッセージ"
 *
 * 使用例:
 * ```kotlin
 * // ViewModelで状態を更新
 * uiState = uiState.copy(isLoading = true)
 *
 * // UIで状態を監視
 * when {
 *     uiState.isLoading -> LoadingIndicator()
 *     uiState.error != null -> ErrorMessage(uiState.error)
 *     else -> TodoList(uiState.todos)
 * }
 * ```
 *
 * 参考:
 * - [State and Jetpack Compose](https://developer.android.com/jetpack/compose/state)
 * - [Data Classes](https://kotlinlang.org/docs/data-classes.html)
 */
data class TodoUiState(
    val todos: List<TodoResponse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
