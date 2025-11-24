package jp.ichien178.sample.app.data.dto

import kotlinx.serialization.Serializable

/**
 * Todo更新リクエスト
 *
 * 既存のTodoを更新する際にサーバーに送信するデータ。
 * すべてのフィールドはオプションで、指定されたフィールドのみ更新される。
 *
 * @property title 新しいタイトル（オプション）
 * @property description 新しい説明（オプション）
 * @property isCompleted 新しい完了状態（オプション）
 *
 * JSON例（タイトルのみ更新）:
 * ```json
 * {
 *   "title": "更新されたタイトル"
 * }
 * ```
 *
 * JSON例（完了状態のみ更新）:
 * ```json
 * {
 *   "isCompleted": true
 * }
 * ```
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
 * 参考:
 * - [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
 * - [Partial Updates in REST](https://restfulapi.net/http-methods/#patch)
 */
@Serializable
data class UpdateTodoRequest(
    val title: String? = null,
    val description: String? = null,
    val isCompleted: Boolean? = null
)
