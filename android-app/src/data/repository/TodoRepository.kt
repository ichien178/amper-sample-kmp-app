package jp.ichien178.sample.app.data.repository

import jp.ichien178.sample.app.data.dto.CreateTodoRequest
import jp.ichien178.sample.app.data.dto.TodoListResponse
import jp.ichien178.sample.app.data.dto.TodoResponse
import jp.ichien178.sample.app.data.dto.UpdateTodoRequest

/**
 * Todoリポジトリインターフェース
 *
 * TodoのCRUD操作を定義するインターフェース。
 * Repository パターンを使用することで、データソース（API, Database など）の
 * 実装詳細を隠蔽し、ビジネスロジック層から独立させる。
 *
 * すべての関数は suspend 関数であり、コルーチンコンテキストで実行される。
 * Result型を使用することで、成功/失敗を型安全に処理できる。
 *
 * 使用例:
 * ```kotlin
 * val repository: TodoRepository = TodoRepositoryImpl(httpClient)
 *
 * repository.getAllTodos()
 *     .onSuccess { response ->
 *         println("取得成功: ${response.count}件のTodo")
 *     }
 *     .onFailure { error ->
 *         println("取得失敗: ${error.message}")
 *     }
 * ```
 *
 * 参考:
 * - [Repository Pattern](https://developer.android.com/topic/architecture/data-layer)
 * - [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
 * - [Result type](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin/-result/)
 */
interface TodoRepository {

    /**
     * Todo一覧を取得
     *
     * サーバーから全てのTodoを取得する。
     *
     * @return Result<TodoListResponse> 成功時はTodo一覧、失敗時は例外
     *
     * 使用例:
     * ```kotlin
     * repository.getAllTodos()
     *     .onSuccess { response ->
     *         println("${response.count}件のTodoを取得")
     *     }
     *     .onFailure { error ->
     *         println("エラー: ${error.message}")
     *     }
     * ```
     */
    suspend fun getAllTodos(): Result<TodoListResponse>

    /**
     * 新しいTodoを作成
     *
     * サーバーに新しいTodoを作成するリクエストを送信する。
     *
     * @param request 作成するTodoの情報
     * @return Result<TodoResponse> 成功時は作成されたTodo、失敗時は例外
     *
     * 使用例:
     * ```kotlin
     * val request = CreateTodoRequest(
     *     title = "Kotlinを学ぶ",
     *     description = "Compose for Webの使い方",
     *     createdBy = "android-user"
     * )
     * repository.createTodo(request)
     *     .onSuccess { todo ->
     *         println("Todo作成成功: ${todo.id}")
     *     }
     *     .onFailure { error ->
     *         println("Todo作成失敗: ${error.message}")
     *     }
     * ```
     */
    suspend fun createTodo(request: CreateTodoRequest): Result<TodoResponse>

    /**
     * 既存のTodoを更新
     *
     * 指定されたIDのTodoを更新する。
     * UpdateTodoRequestのフィールドのうち、非nullのフィールドのみ更新される。
     *
     * @param id 更新するTodoのUUID
     * @param request 更新内容（部分更新可能）
     * @return Result<TodoResponse> 成功時は更新後のTodo、失敗時は例外
     *
     * 使用例:
     * ```kotlin
     * // 完了状態のみ更新
     * val request = UpdateTodoRequest(isCompleted = true)
     * repository.updateTodo("550e8400-e29b-41d4-a716-446655440000", request)
     *     .onSuccess { todo ->
     *         println("Todo更新成功: ${todo.title}")
     *     }
     *     .onFailure { error ->
     *         println("Todo更新失敗: ${error.message}")
     *     }
     * ```
     */
    suspend fun updateTodo(id: String, request: UpdateTodoRequest): Result<TodoResponse>
}
