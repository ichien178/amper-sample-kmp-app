package com.example.api

import com.example.api.dto.*
import com.example.repository.TodoRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.UUID

/**
 * Todo API ルーティング
 *
 * TodoのCRUD操作を提供するREST APIエンドポイント。
 * すべてのエンドポイントは `/api/todos` 配下に配置される。
 *
 * エンドポイント一覧:
 * - GET    /api/todos          - Todo一覧取得
 * - POST   /api/todos          - Todo作成
 * - GET    /api/todos/{id}     - 個別Todo取得
 * - PUT    /api/todos/{id}     - Todo更新
 * - DELETE /api/todos/{id}     - Todo削除
 *
 * レスポンス形式:
 * - 成功時: 200/201 + JSONレスポンス
 * - エラー時: 4xx/5xx + ErrorResponse
 *
 * CORS設定:
 * Application.kt で設定される CORS により、
 * クロスオリジンリクエストが許可される。
 *
 * 参考:
 * - [Ktor Routing](https://ktor.io/docs/routing-in-ktor.html)
 * - [REST API Design Best Practices](https://restfulapi.net/)
 *
 * @receiver Route ルーティング設定
 */
fun Route.todoRoutes() {
    route("/api/todos") {

        /**
         * GET /api/todos
         * Todo一覧を取得
         *
         * クエリパラメータ:
         * - (将来的に) completed: Boolean - 完了状態でフィルタリング
         * - (将来的に) createdBy: String - 作成者でフィルタリング
         * - (将来的に) page: Int - ページ番号
         * - (将来的に) pageSize: Int - 1ページあたりの件数
         *
         * レスポンス:
         * 200 OK + TodoListResponse
         *
         * 使用例:
         * ```
         * GET /api/todos
         * → {
         *     "todos": [...],
         *     "count": 10
         *   }
         * ```
         *
         * エラーケース:
         * - 500 Internal Server Error: データベースエラー
         */
        get {
            try {
                val todos = TodoRepository.getAllTodos()
            val response = TodoListResponse.fromEntities(todos)
                call.respond(HttpStatusCode.OK, response)
            } catch (e: Exception) {
                call.application.log.error("Failed to fetch todos", e)
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse.internalError("Failed to fetch todos")
                )
            }
        }

        /**
         * POST /api/todos
         * 新しいTodoを作成
         *
         * リクエストボディ:
         * CreateTodoRequest (JSON)
         * - title: String (必須、最大255文字)
         * - description: String? (オプション、最大10000文字)
         * - createdBy: String (必須、最大100文字)
         *
         * レスポンス:
         * 201 Created + TodoResponse
         *
         * 使用例:
         * ```
         * POST /api/todos
         * Content-Type: application/json
         *
         * {
         *   "title": "Kotlinを学ぶ",
         *   "description": "Compose for Webの使い方",
         *   "createdBy": "ichien"
         * }
         *
         * → 201 Created
         *   {
         *     "id": "550e8400-e29b-41d4-a716-446655440000",
         *     "title": "Kotlinを学ぶ",
         *     ...
         *   }
         * ```
         *
         * エラーケース:
         * - 400 Bad Request: バリデーションエラー
         * - 500 Internal Server Error: データベースエラー
         */
        post {
            try {
                val request = call.receive<CreateTodoRequest>()

                val todoId = TodoRepository.createTodo(
                    title = request.title,
                    description = request.description,
                    createdBy = request.createdBy
                )

                val createdTodo = TodoRepository.getTodoById(todoId)
                    ?: throw Exception("Failed to retrieve created todo")

                val response = TodoResponse.fromEntity(createdTodo)
                call.respond(HttpStatusCode.Created, response)
            } catch (e: IllegalArgumentException) {
                // バリデーションエラー（init block での require）
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse.badRequest(e.message ?: "Invalid request")
                )
            } catch (e: Exception) {
                call.application.log.error("Failed to create todo", e)
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse.internalError("Failed to create todo")
                )
            }
        }

        /**
         * GET /api/todos/{id}
         * 指定されたIDのTodoを取得
         *
         * パスパラメータ:
         * - id: String (UUID形式)
         *
         * レスポンス:
         * 200 OK + TodoResponse
         *
         * 使用例:
         * ```
         * GET /api/todos/550e8400-e29b-41d4-a716-446655440000
         * → {
         *     "id": "550e8400-e29b-41d4-a716-446655440000",
         *     "title": "Kotlinを学ぶ",
         *     ...
         *   }
         * ```
         *
         * エラーケース:
         * - 400 Bad Request: 無効なUUID形式
         * - 404 Not Found: Todoが見つからない
         * - 500 Internal Server Error: データベースエラー
         */
        get("/{id}") {
            try {
                val id = call.parameters["id"]
                    ?: return@get call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse.badRequest("ID is required")
                    )

                val uuid = try {
                    UUID.fromString(id)
                } catch (e: IllegalArgumentException) {
                    return@get call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse.badRequest("Invalid UUID format")
                    )
                }

                val todo = TodoRepository.getTodoById(uuid)
                if (todo == null) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse.notFound("Todo with id $id not found")
                    )
                } else {
                    val response = TodoResponse.fromEntity(todo)
                    call.respond(HttpStatusCode.OK, response)
                }
            } catch (e: Exception) {
                call.application.log.error("Failed to fetch todo", e)
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse.internalError("Failed to fetch todo")
                )
            }
        }

        /**
         * PUT /api/todos/{id}
         * 指定されたIDのTodoを更新
         *
         * パスパラメータ:
         * - id: String (UUID形式)
         *
         * リクエストボディ:
         * UpdateTodoRequest (JSON)
         * - title: String? (オプション)
         * - description: String? (オプション)
         * - isCompleted: Boolean? (オプション)
         *
         * レスポンス:
         * 200 OK + TodoResponse
         *
         * 使用例:
         * ```
         * PUT /api/todos/550e8400-e29b-41d4-a716-446655440000
         * Content-Type: application/json
         *
         * {
         *   "title": "更新されたタイトル",
         *   "isCompleted": true
         * }
         *
         * → 200 OK
         *   {
         *     "id": "550e8400-e29b-41d4-a716-446655440000",
         *     "title": "更新されたタイトル",
         *     "isCompleted": true,
         *     ...
         *   }
         * ```
         *
         * エラーケース:
         * - 400 Bad Request: 無効なUUID形式、バリデーションエラー
         * - 404 Not Found: Todoが見つからない
         * - 500 Internal Server Error: データベースエラー
         */
        put("/{id}") {
            try {
                val id = call.parameters["id"]
                    ?: return@put call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse.badRequest("ID is required")
                    )

                val uuid = try {
                    UUID.fromString(id)
                } catch (e: IllegalArgumentException) {
                    return@put call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse.badRequest("Invalid UUID format")
                    )
                }

                val request = call.receive<UpdateTodoRequest>()

                val updated = TodoRepository.updateTodo(
                    id = uuid,
                    title = request.title,
                    description = request.description,
                    isCompleted = request.isCompleted
                )

                if (!updated) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse.notFound("Todo with id $id not found")
                    )
                } else {
                    val updatedTodo = TodoRepository.getTodoById(uuid)!!
                    val response = TodoResponse.fromEntity(updatedTodo)
                    call.respond(HttpStatusCode.OK, response)
                }
            } catch (e: IllegalArgumentException) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse.badRequest(e.message ?: "Invalid request")
                )
            } catch (e: Exception) {
                call.application.log.error("Failed to update todo", e)
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse.internalError("Failed to update todo")
                )
            }
        }

        /**
         * DELETE /api/todos/{id}
         * 指定されたIDのTodoを削除
         *
         * パスパラメータ:
         * - id: String (UUID形式)
         *
         * レスポンス:
         * 200 OK + DeleteResponse
         *
         * 使用例:
         * ```
         * DELETE /api/todos/550e8400-e29b-41d4-a716-446655440000
         * → {
         *     "success": true,
         *     "message": "Todo deleted successfully"
         *   }
         * ```
         *
         * エラーケース:
         * - 400 Bad Request: 無効なUUID形式
         * - 404 Not Found: Todoが見つからない
         * - 500 Internal Server Error: データベースエラー
         *
         * 注意:
         * この操作は元に戻せません。
         * 関連するアサイン情報も CASCADE により自動削除されます。
         */
        delete("/{id}") {
            try {
                val id = call.parameters["id"]
                    ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse.badRequest("ID is required")
                    )

                val uuid = try {
                    UUID.fromString(id)
                } catch (e: IllegalArgumentException) {
                    return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        ErrorResponse.badRequest("Invalid UUID format")
                    )
                }

                val deleted = TodoRepository.deleteTodo(uuid)

                if (!deleted) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse.notFound("Todo with id $id not found")
                    )
                } else {
                    val response = DeleteResponse(
                        success = true,
                        message = "Todo deleted successfully"
                    )
                    call.respond(HttpStatusCode.OK, response)
                }
            } catch (e: Exception) {
                call.application.log.error("Failed to delete todo", e)
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse.internalError("Failed to delete todo")
                )
            }
        }
    }
}
