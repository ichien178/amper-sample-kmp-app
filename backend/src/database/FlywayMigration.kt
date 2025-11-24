package com.example.database

import org.flywaydb.core.Flyway
import org.slf4j.LoggerFactory

/**
 * Flywayマイグレーション管理
 *
 * データベーススキーマのバージョン管理とマイグレーションを行います。
 *
 * Flywayは以下のマイグレーションファイルを自動検出します：
 * - 場所: src/main/resources/db/migration/
 * - 命名規則: V{バージョン}__{説明}.sql
 *
 * マイグレーション履歴はflyway_schema_historyテーブルで管理されます。
 *
 * 参考:
 * - Flyway Documentation: https://flywaydb.org/documentation/
 * - Flyway API Java: https://flywaydb.org/documentation/usage/api-java
 */
object FlywayMigration {
    private val logger = LoggerFactory.getLogger(FlywayMigration::class.java)

    /**
     * Flywayマイグレーションを実行
     *
     * @param jdbcUrl JDBC接続URL
     * @param username データベースユーザー名
     * @param password データベースパスワード
     * @param clean クリーンフラグ（開発環境のみtrueを許可）
     * @return 適用されたマイグレーション数
     */
    fun migrate(
        jdbcUrl: String,
        username: String,
        password: String,
        clean: Boolean = false
    ): Int {
        logger.info("Starting Flyway migration...")
        logger.info("JDBC URL: $jdbcUrl")
        logger.info("Username: $username")

        val flyway = Flyway.configure()
            .dataSource(jdbcUrl, username, password)
            .locations("classpath:db/migration")
            .baselineOnMigrate(true) // 既存DBの場合、ベースラインを作成
            .baselineVersion("0") // ベースラインバージョン
            .load()

        return try {
            // クリーンが要求された場合（開発環境のみ）
            if (clean) {
                logger.warn("Cleaning database (destructive operation)...")
                flyway.clean()
            }

            // マイグレーション実行
            val result = flyway.migrate()
            logger.info("Migration completed successfully")
            logger.info("Migrations executed: ${result.migrationsExecuted}")
            logger.info("Target schema version: ${result.targetSchemaVersion ?: "No version"}")

            result.migrationsExecuted
        } catch (e: Exception) {
            logger.error("Migration failed: ${e.message}", e)
            throw e
        }
    }

    /**
     * マイグレーション情報を取得
     *
     * flyway_schema_historyテーブルの内容をログに出力します。
     *
     * @param jdbcUrl JDBC接続URL
     * @param username データベースユーザー名
     * @param password データベースパスワード
     */
    fun info(jdbcUrl: String, username: String, password: String) {
        val flyway = Flyway.configure()
            .dataSource(jdbcUrl, username, password)
            .locations("classpath:db/migration")
            .load()

        val info = flyway.info()
        logger.info("=== Flyway Migration Info ===")
        logger.info("Schema version: ${info.current()?.version ?: "No migrations applied"}")
        logger.info("Pending migrations: ${info.pending().size}")
        logger.info("Applied migrations: ${info.applied().size}")

        info.all().forEach { migration ->
            logger.info(
                "  - ${migration.version}: ${migration.description} " +
                        "(${migration.state}, installed: ${migration.installedOn ?: "N/A"})"
            )
        }
    }

    /**
     * マイグレーション検証
     *
     * チェックサムを検証し、適用済みマイグレーションが変更されていないか確認します。
     * 変更が検出された場合は例外をスローします。
     *
     * @param jdbcUrl JDBC接続URL
     * @param username データベースユーザー名
     * @param password データベースパスワード
     * @throws org.flywaydb.core.api.exception.FlywayValidateException マイグレーションの検証に失敗した場合
     */
    fun validate(jdbcUrl: String, username: String, password: String) {
        val flyway = Flyway.configure()
            .dataSource(jdbcUrl, username, password)
            .locations("classpath:db/migration")
            .load()

        try {
            flyway.validate()
            logger.info("Migration validation successful")
        } catch (e: Exception) {
            logger.error("Migration validation failed: ${e.message}", e)
            throw e
        }
    }
}
