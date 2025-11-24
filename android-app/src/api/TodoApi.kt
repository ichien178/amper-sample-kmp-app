package api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import model.*

/**
 * Todo API クライアント
 *
 * Ktor Clientを使用してバックエンドAPIと通信するクラス。
 * すべてのAPIエンドポイントへのアクセスを提供する。
 *
 * 使用例:
 * ```kotlin
 * val api = TodoApi()
 * val todos = api.fetchTodos()
 * val newTodo = api.createTodo("タイトル", "説明", "ichien")
 * ```
 *
 * 参考:
 * - [Ktor Client](https://ktor.io/docs/client.html)
 * - [Content Negotiation](https://ktor.io/docs/client-serialization.html)
 */
class TodoApi(
    private val baseUrl: String = "http://localhost:8080"
) {
    /**
     * HttpClient インスタンス
     *
     * Content Negotiationプラグインを使用してJSONの自動変換を行う。
     */
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    /**
     * Todo一覧を取得
     *
     * @return Todoのリスト
     * @throws Exception ネットワークエラーやサーバーエラーの場合
     *
     * APIエンドポイント: GET /api/todos
     */
    suspend fun fetchTodos(): List<Todo> {
        return try {
            val response: TodoListResponse = client.get("$baseUrl/api/todos").body()
            response.todos
        } catch (e: Exception) {
//            console.error("Failed to fetch todos", e)
            throw e
        }
    }

    /**
     * 新しいTodoを作成
     *
     * @param title Todoのタイトル
     * @param description Todoの詳細説明（オプション）
     * @param createdBy 作成者のユーザー名
     * @return 作成されたTodo
     * @throws Exception ネットワークエラーやサーバーエラーの場合
     *
     * APIエンドポイント: POST /api/todos
     */
    suspend fun createTodo(
        title: String,
        description: String?,
        createdBy: String
    ): Todo {
        return try {
            val request = CreateTodoRequest(
                title = title,
                description = description,
                createdBy = createdBy
            )
            client.post("$baseUrl/api/todos") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
        } catch (e: Exception) {
//            console.error("Failed to create todo", e)
            throw e
        }
    }

    /**
     * 指定されたIDのTodoを取得
     *
     * @param id TodoのUUID
     * @return 取得されたTodo、存在しない場合はnull
     * @throws Exception ネットワークエラーやサーバーエラーの場合
     *
     * APIエンドポイント: GET /api/todos/{id}
     */
    suspend fun getTodoById(id: String): Todo? {
        return try {
            client.get("$baseUrl/api/todos/$id").body()
        } catch (e: Exception) {
//            console.error("Failed to get todo by id", e)
            null
        }
    }

    /**
     * Todoを更新
     *
     * @param id TodoのUUID
     * @param title 新しいタイトル（オプション）
     * @param description 新しい説明（オプション）
     * @param isCompleted 新しい完了状態（オプション）
     * @return 更新されたTodo
     * @throws Exception ネットワークエラーやサーバーエラーの場合
     *
     * APIエンドポイント: PUT /api/todos/{id}
     */
    suspend fun updateTodo(
        id: String,
        title: String? = null,
        description: String? = null,
        isCompleted: Boolean? = null
    ): Todo {
        return try {
            val request = UpdateTodoRequest(
                title = title,
                description = description,
                isCompleted = isCompleted
            )
            client.put("$baseUrl/api/todos/$id") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()
        } catch (e: Exception) {
//            console.error("Failed to update todo", e)
            throw e
        }
    }

    /**
     * Todoの完了状態をトグル
     *
     * 便利メソッド。現在の完了状態を反転させる。
     *
     * @param todo 対象のTodo
     * @return 更新されたTodo
     */
    suspend fun toggleTodoCompletion(todo: Todo): Todo {
        return updateTodo(
            id = todo.id,
            isCompleted = !todo.isCompleted
        )
    }

    /**
     * Todoを削除
     *
     * @param id TodoのUUID
     * @return 削除が成功した場合true
     * @throws Exception ネットワークエラーやサーバーエラーの場合
     *
     * APIエンドポイント: DELETE /api/todos/{id}
     */
    suspend fun deleteTodo(id: String): Boolean {
        return try {
            val response: DeleteResponse = client.delete("$baseUrl/api/todos/$id").body()
            response.success
        } catch (e: Exception) {
//            console.error("Failed to delete todo", e)
            throw e
        }
    }

    /**
     * リソースのクリーンアップ
     *
     * HttpClientをクローズする。
     * アプリケーション終了時に呼び出すこと。
     */
    fun close() {
        client.close()
    }
}
