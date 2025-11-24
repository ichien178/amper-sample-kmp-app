package jp.ichien178.sample.app.data.dto

import kotlinx.serialization.Serializable

/**
 * Todo一覧レスポンス
 *
 * サーバーから複数のTodoを取得する際のレスポンス形式。
 * 将来的にページネーション情報を追加することも可能。
 *
 * @property todos Todoのリスト
 * @property count Todoの総数
 *
 * JSON例:
 * ```json
 * {
 *   "todos": [
 *     {
 *       "id": "550e8400-e29b-41d4-a716-446655440000",
 *       "title": "Kotlinを学ぶ",
 *       ...
 *     }
 *   ],
 *   "count": 1
 * }
 * ```
 *
 * 参考:
 * - [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
 */
@Serializable
data class TodoListResponse(
    val todos: List<TodoResponse>,
    val count: Int
)
