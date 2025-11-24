package jp.ichien178.sample.app.data.dto

import kotlinx.serialization.Serializable

/**
 * Todoレスポンス
 *
 * サーバーから取得するTodoデータを表現するデータクラス。
 * kotlinx.serializationを使用してJSONから自動的にデシリアライズされる。
 *
 * @property id TodoのUUID（文字列形式）
 * @property title Todoのタイトル
 * @property description Todoの詳細説明（オプション）
 * @property isCompleted 完了状態
 * @property createdAt 作成日時（ISO 8601形式の文字列）
 * @property updatedAt 更新日時（ISO 8601形式の文字列）
 * @property createdBy 作成者のユーザー名
 *
 * JSON例:
 * ```json
 * {
 *   "id": "550e8400-e29b-41d4-a716-446655440000",
 *   "title": "Kotlinを学ぶ",
 *   "description": "Compose for Webの使い方",
 *   "isCompleted": false,
 *   "createdAt": "2025-01-15T10:30:00Z",
 *   "updatedAt": "2025-01-15T10:30:00Z",
 *   "createdBy": "ichien"
 * }
 * ```
 *
 * 参考:
 * - [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
 * - [Data Classes](https://kotlinlang.org/docs/data-classes.html)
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
)
