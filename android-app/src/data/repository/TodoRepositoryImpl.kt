package jp.ichien178.sample.app.data.repository

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import jp.ichien178.sample.app.data.dto.CreateTodoRequest
import jp.ichien178.sample.app.data.dto.TodoListResponse
import jp.ichien178.sample.app.data.dto.TodoResponse
import jp.ichien178.sample.app.data.dto.UpdateTodoRequest
import jp.ichien178.sample.app.util.ApiConstants

/**
 * Todoリポジトリ実装
 *
 * Ktor HttpClientを使用してTodo APIと通信するリポジトリ実装。
 * すべてのネットワークエラーはResult型でラップされて返される。
 *
 * エラーハンドリング:
 * - ネットワークエラー: 接続タイムアウト、サーバーエラーなど
 * - パースエラー: JSONデシリアライゼーションエラー
 * - HTTPエラー: 4xx, 5xxステータスコード
 *
 * @property client Ktor HttpClientインスタンス
 *
 * 参考:
 * - [Ktor Client Requests](https://ktor.io/docs/request.html)
 * - [Ktor Client Response](https://ktor.io/docs/response.html)
 * - [Result type](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin/-result/)
 */
class TodoRepositoryImpl(
    private val client: HttpClient
) : TodoRepository {

    /**
     * Todo一覧を取得
     *
     * GET /api/todos エンドポイントを呼び出す。
     * runCatching を使用してすべての例外をResultにキャッチする。
     *
     * @return Result<TodoListResponse> 成功時はTodo一覧、失敗時は例外
     */
    override suspend fun getAllTodos(): Result<TodoListResponse> = runCatching {
        client.get("${ApiConstants.BASE_URL}${ApiConstants.TODOS_ENDPOINT}")
            .body()
    }

    /**
     * 新しいTodoを作成
     *
     * POST /api/todos エンドポイントを呼び出す。
     * リクエストボディにCreateTodoRequestをJSONとして送信する。
     *
     * ContentNegotiationプラグインにより、自動的に以下が行われる:
     * 1. CreateTodoRequestオブジェクトをJSONにシリアライズ
     * 2. Content-Type: application/json ヘッダーを設定
     * 3. レスポンスをTodoResponseにデシリアライズ
     *
     * @param request 作成するTodoの情報
     * @return Result<TodoResponse> 成功時は作成されたTodo、失敗時は例外
     */
    override suspend fun createTodo(request: CreateTodoRequest): Result<TodoResponse> = runCatching {
        client.post("${ApiConstants.BASE_URL}${ApiConstants.TODOS_ENDPOINT}") {
            // Content-Typeをapplication/jsonに設定
            contentType(ContentType.Application.Json)

            // リクエストボディにCreateTodoRequestを設定
            // ContentNegotiationプラグインが自動的にJSONにシリアライズ
            setBody(request)
        }.body()
    }

    /**
     * 既存のTodoを更新
     *
     * PUT /api/todos/{id} エンドポイントを呼び出す。
     * リクエストボディにUpdateTodoRequestをJSONとして送信する。
     *
     * @param id 更新するTodoのUUID
     * @param request 更新内容（部分更新可能）
     * @return Result<TodoResponse> 成功時は更新後のTodo、失敗時は例外
     */
    override suspend fun updateTodo(id: String, request: UpdateTodoRequest): Result<TodoResponse> = runCatching {
        client.put("${ApiConstants.BASE_URL}${ApiConstants.TODOS_ENDPOINT}/$id") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }
}
