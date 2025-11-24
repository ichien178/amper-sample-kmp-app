package com.example.api.dto

import kotlinx.serialization.Serializable
import java.time.Instant

/**
 * API エラーレスポンス
 *
 * すべてのAPIエラーで使用される統一されたレスポンス形式。
 * クライアントが一貫した方法でエラーを処理できるようにする。
 *
 * @property error エラー詳細情報
 *
 * 使用例:
 * ```kotlin
 * call.respond(
 *     HttpStatusCode.NotFound,
 *     ErrorResponse.notFound("Todo with id $id not found")
 * )
 * ```
 *
 * レスポンス例:
 * ```json
 * {
 *   "error": {
 *     "code": "TODO_NOT_FOUND",
 *     "message": "Todo with id xxx not found",
 *     "timestamp": "2025-01-15T10:30:00Z"
 *   }
 * }
 * ```
 *
 * 参考: [Ktor Status Pages](https://ktor.io/docs/status-pages.html)
 */
@Serializable
data class ErrorResponse(
    val error: ErrorDetail
) {
    /**
     * エラー詳細情報
     *
     * @property code エラーコード（アプリケーション固有）
     * @property message ユーザーに表示されるエラーメッセージ
     * @property timestamp エラー発生時刻（ISO 8601形式）
     * @property details 追加の詳細情報（オプション）
     */
    @Serializable
    data class ErrorDetail(
        val code: String,
        val message: String,
        val timestamp: String = Instant.now().toString(),
        val details: Map<String, String>? = null
    )

    companion object {
        /**
         * 404 Not Found エラーレスポンスを作成
         *
         * リソースが見つからない場合に使用。
         *
         * @param message エラーメッセージ
         * @return ErrorResponse
         *
         * HTTPステータス: 404 Not Found
         */
        fun notFound(message: String): ErrorResponse {
            return ErrorResponse(
                ErrorDetail(
                    code = ErrorCode.RESOURCE_NOT_FOUND,
                    message = message
                )
            )
        }

        /**
         * 400 Bad Request エラーレスポンスを作成
         *
         * リクエストが無効な場合に使用（バリデーションエラーなど）。
         *
         * @param message エラーメッセージ
         * @param details 詳細情報（フィールドごとのエラーなど）
         * @return ErrorResponse
         *
         * HTTPステータス: 400 Bad Request
         */
        fun badRequest(message: String, details: Map<String, String>? = null): ErrorResponse {
            return ErrorResponse(
                ErrorDetail(
                    code = ErrorCode.INVALID_REQUEST,
                    message = message,
                    details = details
                )
            )
        }

        /**
         * 500 Internal Server Error エラーレスポンスを作成
         *
         * サーバー内部エラーが発生した場合に使用。
         *
         * @param message エラーメッセージ（本番環境では詳細を隠す）
         * @return ErrorResponse
         *
         * HTTPステータス: 500 Internal Server Error
         *
         * 注意: 本番環境では詳細なエラーメッセージを返さないこと
         */
        fun internalError(message: String = "Internal server error occurred"): ErrorResponse {
            return ErrorResponse(
                ErrorDetail(
                    code = ErrorCode.INTERNAL_ERROR,
                    message = message
                )
            )
        }

        /**
         * バリデーションエラーレスポンスを作成
         *
         * 入力値のバリデーションが失敗した場合に使用。
         *
         * @param fieldErrors フィールドごとのエラーメッセージ
         * @return ErrorResponse
         *
         * 使用例:
         * ```kotlin
         * val errors = mapOf(
         *     "title" to "タイトルは必須です",
         *     "description" to "説明は10000文字以内で入力してください"
         * )
         * call.respond(
         *     HttpStatusCode.BadRequest,
         *     ErrorResponse.validationError(errors)
         * )
         * ```
         *
         * HTTPステータス: 400 Bad Request
         */
        fun validationError(fieldErrors: Map<String, String>): ErrorResponse {
            return ErrorResponse(
                ErrorDetail(
                    code = ErrorCode.VALIDATION_ERROR,
                    message = "入力値が無効です",
                    details = fieldErrors
                )
            )
        }
    }
}

/**
 * エラーコード定数
 *
 * アプリケーション全体で使用されるエラーコードの定義。
 * クライアント側でエラーの種類を識別するために使用される。
 *
 * 命名規則:
 * - 大文字スネークケース
 * - ドメイン固有のプレフィックス（例: TODO_）
 *
 * 参考: [REST API Error Codes Best Practices](https://www.baeldung.com/rest-api-error-handling-best-practices)
 */
object ErrorCode {
    /**
     * リソースが見つからない
     *
     * HTTPステータス: 404 Not Found
     * 使用例: 指定されたIDのTodoが存在しない
     */
    const val RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND"

    /**
     * 無効なリクエスト
     *
     * HTTPステータス: 400 Bad Request
     * 使用例: JSONのパース失敗、必須パラメータの欠落
     */
    const val INVALID_REQUEST = "INVALID_REQUEST"

    /**
     * バリデーションエラー
     *
     * HTTPステータス: 400 Bad Request
     * 使用例: 入力値が制約に違反している
     */
    const val VALIDATION_ERROR = "VALIDATION_ERROR"

    /**
     * 内部サーバーエラー
     *
     * HTTPステータス: 500 Internal Server Error
     * 使用例: データベース接続エラー、予期しない例外
     */
    const val INTERNAL_ERROR = "INTERNAL_ERROR"

    /**
     * Todoが見つからない（リソース固有）
     *
     * HTTPステータス: 404 Not Found
     * 使用例: 指定されたIDのTodoが存在しない
     */
    const val TODO_NOT_FOUND = "TODO_NOT_FOUND"

    /**
     * Todo作成失敗
     *
     * HTTPステータス: 500 Internal Server Error
     * 使用例: データベース書き込みエラー
     */
    const val TODO_CREATE_FAILED = "TODO_CREATE_FAILED"

    /**
     * Todo更新失敗
     *
     * HTTPステータス: 500 Internal Server Error
     * 使用例: データベース更新エラー
     */
    const val TODO_UPDATE_FAILED = "TODO_UPDATE_FAILED"

    /**
     * Todo削除失敗
     *
     * HTTPステータス: 500 Internal Server Error
     * 使用例: データベース削除エラー
     */
    const val TODO_DELETE_FAILED = "TODO_DELETE_FAILED"
}

/**
 * カスタム例外: TodoNotFoundException
 *
 * 指定されたTodoが見つからない場合にスローされる。
 *
 * @property id 見つからなかったTodoのID
 *
 * 使用例:
 * ```kotlin
 * val todo = TodoRepository.getTodoById(id)
 *     ?: throw TodoNotFoundException(id.toString())
 * ```
 *
 * ハンドリング:
 * StatusPages プラグインで自動的に404レスポンスに変換される
 */
class TodoNotFoundException(val id: String) : Exception("Todo with id $id not found")

/**
 * カスタム例外: ValidationException
 *
 * バリデーションエラーが発生した場合にスローされる。
 *
 * @property fieldErrors フィールドごとのエラーメッセージ
 *
 * 使用例:
 * ```kotlin
 * if (request.title.isBlank()) {
 *     throw ValidationException(mapOf("title" to "タイトルは必須です"))
 * }
 * ```
 *
 * ハンドリング:
 * StatusPages プラグインで自動的に400レスポンスに変換される
 */
class ValidationException(val fieldErrors: Map<String, String>) : Exception("Validation failed")
