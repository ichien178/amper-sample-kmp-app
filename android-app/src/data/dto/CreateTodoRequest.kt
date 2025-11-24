package jp.ichien178.sample.app.data.dto

import kotlinx.serialization.Serializable

/**
 * Todo作成リクエスト
 *
 * 新しいTodoを作成する際にサーバーに送信するデータ。
 *
 * @property title Todoのタイトル（必須、最大255文字）
 * @property description Todoの詳細説明（オプション、最大10000文字）
 * @property createdBy 作成者のユーザー名（必須、最大100文字）
 *
 * JSON例:
 * ```json
 * {
 *   "title": "Kotlinを学ぶ",
 *   "description": "Compose for Webの使い方を理解する",
 *   "createdBy": "android-user"
 * }
 * ```
 *
 * 使用例:
 * ```kotlin
 * val request = CreateTodoRequest(
 *     title = "Kotlinを学ぶ",
 *     description = "Compose for Webの使い方",
 *     createdBy = "android-user"
 * )
 * ```
 *
 * 参考:
 * - [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
 * - [Data Classes](https://kotlinlang.org/docs/data-classes.html)
 */
@Serializable
data class CreateTodoRequest(
    val title: String,
    val description: String? = null,
    val createdBy: String
)
