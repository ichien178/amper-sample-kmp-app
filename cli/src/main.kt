import client.TodoClient
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import kotlinx.coroutines.runBlocking
import models.Todo

/**
 * todos-ssk CLI コマンド
 *
 * サーバーから TODO リストを取得して表示する CLI アプリケーション。
 * Clikt ライブラリを使用してコマンドライン引数を解析します。
 */
class TodosCommand : CliktCommand(
    name = "todos-ssk",
) {
    /**
     * サーバーの URL オプション
     *
     * デフォルト値: http://0.0.0.0:8080/api/todos
     * 使用例: todos-ssk --url http://localhost:8080/api/todos
     */
    private val url by option(
        "-u", "--url",
        help = "Server URL to fetch todos from"
    ).default("http://0.0.0.0:8080/api/todos")

    /**
     * コマンドの実行処理
     *
     * TodoClient を使って TODO を取得し、整形して表示します。
     * エラーが発生した場合は、分かりやすいメッセージを表示して終了します。
     */
    override fun run() = runBlocking {
        val client = TodoClient()

        try {
            // サーバーから TODO を取得
            echo("Fetching todos from $url...")
            val response = client.fetchTodos(url)

            // 結果を表示
            displayTodos(response.todos, response.count)
        } catch (e: Exception) {
            // エラーメッセージを表示
            echo(e.message ?: "An unknown error occurred", err = true)
        } finally {
            // リソースをクリーンアップ
            client.close()
        }
    }

    /**
     * TODO リストを整形して表示します
     *
     * @param todos TODO アイテムのリスト
     * @param count TODO の総数
     */
    private fun displayTodos(todos: List<Todo>, count: Int) {
        echo()
        echo("═══════════════════════════════════════════")
        echo("  Total TODOs: $count")
        echo("═══════════════════════════════════════════")
        echo()

        if (todos.isEmpty()) {
            echo("No todos found.")
            return
        }

        todos.forEachIndexed { index, todo ->
            // 完了ステータスの表示
            val statusIcon = if (todo.isCompleted) "✅" else "⬜"
            val statusText = if (todo.isCompleted) "Completed" else "Not completed"

            echo("[${ index + 1 }] ${todo.title}")
            echo("    Description: ${todo.description}")
            echo("    Status: $statusIcon $statusText")
            echo("    Created by: ${todo.createdBy}")
            echo("    Created at: ${todo.createdAt}")
            echo()
        }
    }
}

/**
 * エントリーポイント
 *
 * TodosCommand を実行します。
 */
fun main(args: Array<String>) = TodosCommand().main(args)
