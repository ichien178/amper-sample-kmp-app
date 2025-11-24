package model

import kotlinx.serialization.Serializable

/**
 * Todoデータモデル（フロントエンド用）
 *
 * バックエンドのTodoResponseと互換性があるデータクラス。
 * kotlinx.serializationを使用してJSONとの相互変換を行う。
 *
 * @property id TodoのUUID（文字列形式）
 * @property title Todoのタイトル
 * @property description Todoの詳細説明
 * @property isCompleted 完了状態
 * @property createdAt 作成日時（ISO 8601形式）
 * @property updatedAt 更新日時（ISO 8601形式）
 * @property createdBy 作成者のユーザー名
 *
 * 参考:
 * - [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
 */
@Serializable
data class Todo(
    val id: String,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val createdBy: String
)

/**
 * Todo一覧レスポンス
 *
 * バックエンドからの一覧取得レスポンス形式。
 *
 * @property todos Todoのリスト
 * @property count Todoの総数
 */
@Serializable
data class TodoListResponse(
    val todos: List<Todo>,
    val count: Int
)

/**
 * Todo作成リクエスト
 *
 * @property title Todoのタイトル
 * @property description Todoの詳細説明（オプション）
 * @property createdBy 作成者のユーザー名
 */
@Serializable
data class CreateTodoRequest(
    val title: String,
    val description: String? = null,
    val createdBy: String
)

/**
 * Todo更新リクエスト
 *
 * @property title 新しいタイトル（オプション）
 * @property description 新しい説明（オプション）
 * @property isCompleted 新しい完了状態（オプション）
 */
@Serializable
data class UpdateTodoRequest(
    val title: String? = null,
    val description: String? = null,
    val isCompleted: Boolean? = null
)

/**
 * 削除成功レスポンス
 *
 * @property success 成功フラグ
 * @property message 成功メッセージ
 */
@Serializable
data class DeleteResponse(
    val success: Boolean,
    val message: String
)

/**
 * エラーレスポンス
 *
 * @property error エラー詳細
 */
@Serializable
data class ErrorResponse(
    val error: ErrorDetail
) {
    @Serializable
    data class ErrorDetail(
        val code: String,
        val message: String,
        val timestamp: String,
        val details: Map<String, String>? = null
    )
}
