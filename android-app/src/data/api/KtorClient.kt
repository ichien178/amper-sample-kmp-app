package jp.ichien178.sample.app.data.api

import io.ktor.client.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

/**
 * Ktor HttpClient ファクトリー
 *
 * アプリケーション全体で使用するHttpClientインスタンスを生成するファクトリーオブジェクト。
 * シングルトンパターンで実装されており、アプリケーション内で1つのHttpClientインスタンスを
 * 共有する。
 *
 * 機能:
 * 1. ContentNegotiation - JSON自動シリアライゼーション/デシリアライゼーション
 * 2. Logging - HTTPリクエスト/レスポンスのログ出力（デバッグ用）
 *
 * 使用例:
 * ```kotlin
 * val client = KtorClientFactory.create()
 * val response: TodoListResponse = client.get("http://api.example.com/todos").body()
 * ```
 *
 * 参考:
 * - [Ktor Client](https://ktor.io/docs/client.html)
 * - [Content Negotiation](https://ktor.io/docs/serialization-client.html)
 * - [Ktor Client Logging](https://ktor.io/docs/client-logging.html)
 */
object KtorClientFactory {

    /**
     * HttpClientインスタンスを作成
     *
     * Androidエンジンを使用し、以下の機能を設定:
     * - ContentNegotiation: JSON自動変換
     * - Logging: リクエスト/レスポンスログ
     *
     * @return 設定済みのHttpClientインスタンス
     */
    fun create(): HttpClient {
        return HttpClient(Android) {
            // ContentNegotiation: JSONシリアライゼーション/デシリアライゼーション
            install(ContentNegotiation) {
                json(Json {
                    // 読みやすいフォーマットでJSONを出力（デバッグ用）
                    prettyPrint = true

                    // 厳密でないJSON形式を許容（フィールドの順序など）
                    isLenient = true

                    // DTOに定義されていないフィールドを無視
                    // サーバーが新しいフィールドを追加してもクラッシュしない
                    ignoreUnknownKeys = true
                })
            }

            // Logging: HTTPリクエスト/レスポンスのログ出力
            install(Logging) {
                // デフォルトのLoggerを使用（Logcatに出力）
                logger = Logger.DEFAULT

                // ログレベル: BODY（リクエスト/レスポンスの本文も出力）
                // 本番環境では NONE に変更すること
                level = LogLevel.BODY
            }
        }
    }
}

/**
 * Ktor HttpClient のシングルトンインスタンス
 *
 * アプリケーション全体で共有するHttpClientインスタンス。
 * 複数のHttpClientインスタンスを作成するとリソースを無駄に消費するため、
 * シングルトンパターンを使用する。
 *
 * 使用例:
 * ```kotlin
 * val response: TodoListResponse = httpClient.get("http://api.example.com/todos").body()
 * ```
 *
 * 注意:
 * - このインスタンスはアプリケーション終了時にクローズする必要がある
 * - 実際のプロダクションアプリではDI（Hiltなど）で管理することを推奨
 */
val httpClient: HttpClient by lazy {
    KtorClientFactory.create()
}
