package models

import kotlinx.serialization.Serializable

/**
 * TODO アイテムを表すデータクラス
 *
 * @property id TODO の一意識別子（UUID）
 * @property title TODO のタイトル
 * @property description TODO の詳細説明
 * @property isCompleted 完了状態（true: 完了, false: 未完了）
 * @property createdAt 作成日時（ISO 8601形式）
 * @property updatedAt 更新日時（ISO 8601形式）
 * @property createdBy 作成者のユーザー名
 */
@Serializable
data class Todo(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val createdBy: String
)

/**
 * TODO API のレスポンスを表すデータクラス
 *
 * @property todos TODO アイテムのリスト
 * @property count TODO の総数
 */
@Serializable
data class TodoResponse(
    val todos: List<Todo>,
    val count: Int
)
