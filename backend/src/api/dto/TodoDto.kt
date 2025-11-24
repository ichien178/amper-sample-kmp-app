package com.example.api.dto

import com.example.database.TodoEntity
import kotlinx.serialization.Serializable
import java.time.Instant
import java.util.UUID

/**
 * Todo作成リクエスト
 *
 * クライアントからTodoを作成する際に送信されるデータ。
 *
 * @property title Todoのタイトル（必須、最大255文字）
 * @property description Todoの詳細説明（オプション）
 * @property createdBy 作成者のユーザー名（必須）
 *
 * バリデーション:
 * - title: 空文字列不可、255文字以内
 * - description: 10000文字以内
 * - createdBy: 空文字列不可、100文字以内
 *
 * 使用例:
 * ```kotlin
 * val request = CreateTodoRequest(
 *     title = "Kotlinを学ぶ",
 *     description = "Compose for Webの使い方を理解する",
 *     createdBy = "ichien"
 * )
 * ```
 *
 * 参考:
 * - [Ktor Content Negotiation](https://ktor.io/docs/serialization.html)
 * - [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
 */
@Serializable
data class CreateTodoRequest(
    val title: String,
    val description: String? = null,
    val createdBy: String
) {
    init {
        require(title.isNotBlank()) { "タイトルは必須です" }
        require(title.length <= 255) { "タイトルは255文字以内で入力してください" }
        description?.let {
            require(it.length <= 10000) { "説明は10000文字以内で入力してください" }
        }
        require(createdBy.isNotBlank()) { "作成者は必須です" }
        require(createdBy.length <= 100) { "作成者は100文字以内で入力してください" }
    }
}

/**
 * Todo更新リクエスト
 *
 * 既存のTodoを更新する際に送信されるデータ。
 * すべてのフィールドはオプションで、指定されたフィールドのみ更新される。
 *
 * @property title 新しいタイトル（オプション）
 * @property description 新しい説明（オプション）
 * @property isCompleted 新しい完了状態（オプション）
 *
 * 使用例:
 * ```kotlin
 * // タイトルのみ更新
 * val request = UpdateTodoRequest(title = "更新されたタイトル")
 *
 * // 完了状態のみ更新
 * val request = UpdateTodoRequest(isCompleted = true)
 * ```
 *
 * 参考: [Ktor Partial Content](https://ktor.io/docs/responses.html)
 */
@Serializable
data class UpdateTodoRequest(
    val title: String? = null,
    val description: String? = null,
    val isCompleted: Boolean? = null
) {
    init {
        title?.let {
            require(it.isNotBlank()) { "タイトルは空にできません" }
            require(it.length <= 255) { "タイトルは255文字以内で入力してください" }
        }
        description?.let {
            require(it.length <= 10000) { "説明は10000文字以内で入力してください" }
        }
    }
}

/**
 * Todoレスポンス
 *
 * サーバーからクライアントに返されるTodoデータ。
 * データベースの TodoEntity から変換される。
 *
 * @property id TodoのUUID（文字列形式）
 * @property title Todoのタイトル
 * @property description Todoの詳細説明
 * @property isCompleted 完了状態
 * @property createdAt 作成日時（ISO 8601形式）
 * @property updatedAt 更新日時（ISO 8601形式）
 * @property createdBy 作成者のユーザー名
 *
 * 注意:
 * - UUIDは文字列形式で送信される（JSON互換性のため）
 * - 日時はISO 8601形式の文字列（例: "2025-01-15T10:30:00Z"）
 *
 * 参考: [kotlinx.serialization with custom serializers](https://github.com/Kotlin/kotlinx.serialization/blob/master/docs/serializers.md)
 */
@Serializable
data class TodoResponse(
    val id: String,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val createdBy: String
) {
    companion object {
        /**
         * TodoEntity を TodoResponse に変換
         *
         * データベースエンティティをAPI応答形式に変換します。
         * UUIDと日時は文字列形式に変換されます。
         *
         * @param entity データベースから取得したTodoEntity
         * @return API応答用のTodoResponse
         *
         * 使用例:
         * ```kotlin
         * val entity = TodoRepository.getTodoById(id)
         * val response = TodoResponse.fromEntity(entity)
         * call.respond(response)
         * ```
         */
        fun fromEntity(entity: TodoEntity): TodoResponse {
            return TodoResponse(
                id = entity.id.toString(),
                title = entity.title,
                description = entity.description,
                isCompleted = entity.isCompleted,
                createdAt = entity.createdAt.toString(),
                updatedAt = entity.updatedAt.toString(),
                createdBy = entity.createdBy
            )
        }
    }
}

/**
 * Todo一覧レスポンス
 *
 * 複数のTodoを返す際のレスポンス形式。
 * 将来的にページネーション情報を追加することも可能。
 *
 * @property todos Todoのリスト
 * @property count Todoの総数
 *
 * 使用例:
 * ```kotlin
 * val entities = TodoRepository.getAllTodos()
 * val response = TodoListResponse.fromEntities(entities)
 * call.respond(response)
 * ```
 *
 * 将来的な拡張:
 * - ページネーション情報（page, pageSize, totalPages）
 * - フィルタ情報（completedOnly, searchQuery）
 * - ソート情報（sortBy, sortOrder）
 */
@Serializable
data class TodoListResponse(
    val todos: List<TodoResponse>,
    val count: Int
) {
    companion object {
        /**
         * TodoEntity のリストを TodoListResponse に変換
         *
         * @param entities データベースから取得したTodoEntityのリスト
         * @return API応答用のTodoListResponse
         */
        fun fromEntities(entities: List<TodoEntity>): TodoListResponse {
            return TodoListResponse(
                todos = entities.map { TodoResponse.fromEntity(it) },
                count = entities.size
            )
        }
    }
}

/**
 * 削除成功レスポンス
 *
 * Todo削除が成功した際のレスポンス。
 *
 * @property success 成功フラグ
 * @property message 成功メッセージ
 */
@Serializable
data class DeleteResponse(
    val success: Boolean,
    val message: String
)
