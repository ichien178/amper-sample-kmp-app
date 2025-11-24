package com.example.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * データベースファクトリー
 *
 * HikariCPを使用したデータベース接続プールの管理と、
 * Flywayによるスキーママイグレーション、
 * Ktorの非同期処理との統合を提供します。
 *
 * Exposedは同期的なJDBCベースのライブラリですが、
 * このファクトリーを通じてKtorの非同期ランタイムと
 * 安全に統合することができます。
 *
 * 参考:
 * - Ktor Database Integration: https://ktor.io/docs/server-integrate-database.html
 * - HikariCP Configuration: https://github.com/brettwooldridge/HikariCP
 * - Flyway Documentation: https://flywaydb.org/documentation/
 * - Exposed Transactions: https://github.com/JetBrains/Exposed/wiki/Transactions
 */
object DatabaseFactory {

    /**
     * データベースを初期化します
     *
     * 1. Flywayでマイグレーションを実行（スキーマのバージョン管理）
     * 2. HikariCPで接続プールを作成
     * 3. Exposedでデータベース接続を確立
     *
     * スキーマの作成・変更はFlywayが管理します（db/migration/配下のSQLファイル）。
     * Exposedはスキーマを前提としてデータ操作のみを行います。
     *
     * この関数は、アプリケーション起動時に一度だけ呼び出されるべきです。
     *
     * @param jdbcUrl JDBC接続URL（デフォルト: ローカルのPostgreSQL）
     * @param username データベースユーザー名
     * @param password データベースパスワード
     * @param runMigration マイグレーション実行フラグ（デフォルト: true）
     *
     * 環境変数での上書き例:
     * ```
     * DB_URL=jdbc:postgresql://production-host:5432/main
     * DB_USER=prod_user
     * DB_PASSWORD=secure_password
     * ```
     */
    fun init(
        jdbcUrl: String = System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5434/main",
        username: String = System.getenv("DB_USER") ?: "main",
        password: String = System.getenv("DB_PASSWORD") ?: "password",
        runMigration: Boolean = true
    ) {
        // Flywayでマイグレーション実行
        if (runMigration) {
            FlywayMigration.migrate(jdbcUrl, username, password)
        }

        // Exposedでデータベース接続
        Database.connect(createHikariDataSource(jdbcUrl, username, password))
    }

    /**
     * HikariCPデータソースを作成します
     *
     * 接続プールの設定:
     * - 最大接続数: 10
     * - 最小アイドル接続数: 2
     * - 接続タイムアウト: 30秒
     * - アイドルタイムアウト: 10分
     * - 最大ライフタイム: 30分
     *
     * これらの値は環境に応じて調整が必要です。
     *
     * @param jdbcUrl JDBC接続URL
     * @param username データベースユーザー名
     * @param password データベースパスワード
     * @return 設定されたHikariDataSource
     *
     * 参考: https://github.com/brettwooldridge/HikariCP#configuration-knobs-baby
     */
    private fun createHikariDataSource(
        jdbcUrl: String,
        username: String,
        password: String
    ): HikariDataSource {
        val config = HikariConfig().apply {
            this.jdbcUrl = jdbcUrl
            this.username = username
            this.password = password
            driverClassName = "org.postgresql.Driver"

            // 接続プール設定
            maximumPoolSize = 10
            minimumIdle = 2
            connectionTimeout = 30_000 // 30秒
            idleTimeout = 600_000 // 10分
            maxLifetime = 1_800_000 // 30分

            // 接続の検証設定
            connectionTestQuery = "SELECT 1"
            validationTimeout = 5_000 // 5秒

            // ロギング設定
            poolName = "KtorHikariPool"
        }

        return HikariDataSource(config)
    }

    /**
     * データベースクエリを非同期的に実行します
     *
     * Exposedのトランザクションは同期的（ブロッキング）ですが、
     * この関数を使用することでKtorの非同期ランタイムと統合できます。
     *
     * Dispatchers.IOを使用して、専用のスレッドプールで
     * データベース操作を実行することで、Ktorのメインイベントループを
     * ブロックしないようにします。
     *
     * 使用例:
     * ```kotlin
     * suspend fun getTodos(): List<TodoEntity> = dbQuery {
     *     TodosTable.selectAll().map { row ->
     *         TodoEntity(
     *             id = row[TodosTable.id],
     *             title = row[TodosTable.title],
     *             // ...
     *         )
     *     }
     * }
     * ```
     *
     * @param T クエリの戻り値の型
     * @param block 実行するトランザクションブロック
     * @return トランザクションの結果
     *
     * 参考:
     * - Coroutines Dispatchers: https://kotlinlang.org/docs/coroutine-context-and-dispatchers.html
     * - Exposed Transactions: https://github.com/JetBrains/Exposed/wiki/Transactions
     */
    suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}
