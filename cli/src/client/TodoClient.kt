package client

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import models.TodoResponse

/**
 * TODO API とやり取りするための HTTP クライアント
 *
 * Ktor Client を使用して HTTP GET リクエストを送信し、
 * JSON レスポンスをデシリアライズします。
 */
class TodoClient {
    /**
     * Ktor HttpClient のインスタンス
     *
     * 設定:
     * - エンジン: CIO (Coroutine-based I/O)
     * - ContentNegotiation: JSON の自動シリアライズ/デシリアライズ
     * - Json設定: 不明なキーを無視、余白を許容
     */
    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                // API から予期しないフィールドが返されても無視する
                ignoreUnknownKeys = true
                // JSON の余白を許容する
                prettyPrint = true
                isLenient = true
            })
        }
    }

    /**
     * 指定された URL から TODO リストを取得します
     *
     * @param url TODO API のエンドポイント URL
     * @return TodoResponse オブジェクト（TODO リストと総数を含む）
     * @throws Exception ネットワークエラー、HTTP エラー、JSON パースエラーの場合
     */
    suspend fun fetchTodos(url: String): TodoResponse {
        return try {
            // HTTP GET リクエストを送信
            val response: HttpResponse = client.get(url)

            // ステータスコードのチェック
            if (response.status.value !in 200..299) {
                throw Exception("HTTP Error: ${response.status.value} ${response.status.description}")
            }

            // レスポンスボディを TodoResponse にデシリアライズ
            response.body<TodoResponse>()
        } catch (e: Exception) {
            // エラーメッセージを分かりやすくラップ
            when {
                e.message?.contains("Connection refused") == true ->
                    throw Exception("Error: Cannot connect to $url. Is the server running?", e)
                e.message?.contains("HTTP Error") == true ->
                    throw e
                else ->
                    throw Exception("Error: Failed to fetch todos from $url - ${e.message}", e)
            }
        }
    }

    /**
     * クライアントをクローズしてリソースを解放します
     */
    fun close() {
        client.close()
    }
}
