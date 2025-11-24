package com.example.database

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.CurrentTimestamp
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant
import java.util.UUID

/**
 * Todosテーブルのスキーマ定義
 *
 * TODOアプリケーションのメインテーブル。
 * タスクの情報（タイトル、説明、完了状態など）を管理します。
 *
 * インデックス:
 * - created_by: 作成者でのフィルタリングクエリを高速化
 * - is_completed: 完了状態でのフィルタリングクエリを高速化
 * - created_at: 日時ソートクエリを高速化
 *
 * 参考:
 * - https://github.com/JetBrains/Exposed/wiki/DSL
 * - https://github.com/JetBrains/Exposed/wiki/DataBase-and-DataSource#indices
 */
object TodosTable : Table("todos") {
    val id = uuid("id").autoGenerate()
    val title = varchar("title", 255)
    val description = text("description").nullable()
    val isCompleted = bool("is_completed").default(false)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
    val updatedAt = timestamp("updated_at").defaultExpression(CurrentTimestamp)
    val createdBy = varchar("created_by", 100)

    override val primaryKey = PrimaryKey(id)

    init {
        index(isUnique = false, createdBy)
        index(isUnique = false, isCompleted)
        index(isUnique = false, createdAt)
    }
}

/**
 * Usersテーブルのスキーマ定義
 *
 * ユーザー情報を管理するテーブル。
 * 認証情報とプロフィール情報を保持します。
 *
 * 参考: https://github.com/JetBrains/Exposed/wiki/DataTypes
 */
object UsersTable : Table("users") {
    val id = integer("id").autoIncrement()
    val username = varchar("username", 100).uniqueIndex()
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val createdAt = timestamp("created_at").defaultExpression(CurrentTimestamp)
    val updatedAt = timestamp("updated_at").defaultExpression(CurrentTimestamp)


    override val primaryKey = PrimaryKey(id)
}

/**
 * Assignsテーブルのスキーマ定義
 *
 * TODOとユーザーの関連を管理する中間テーブル。
 * 1つのTODOに複数のユーザーをアサインできます。
 *
 * インデックス:
 * - todo_id: TODOからアサイン情報を検索するクエリを高速化
 * - user_id: ユーザーからアサイン情報を検索するクエリを高速化
 *
 * 参考:
 * - https://github.com/JetBrains/Exposed/wiki/DSL#join
 * - https://github.com/JetBrains/Exposed/wiki/DataBase-and-DataSource#indices
 */
object AssignsTable : Table("assigns") {
    val id = integer("id").autoIncrement()
    val todoId = uuid("todo_id").references(TodosTable.id)
    val userId = integer("user_id").references(UsersTable.id)
    val assignedAt = timestamp("assigned_at").defaultExpression(CurrentTimestamp)

    override val primaryKey = PrimaryKey(id)

    init {
        index(isUnique = false, todoId)
        index(isUnique = false, userId)
    }
}

/**
 * TODOエンティティ
 *
 * データベースから取得したTODOのデータを表現するデータクラス。
 *
 * @property id TODO の一意識別子（UUID）
 * @property title TODO のタイトル
 * @property description TODO の詳細説明（オプション）
 * @property isCompleted 完了状態
 * @property createdAt 作成日時
 * @property updatedAt 更新日時
 * @property createdBy 作成者のユーザー名
 */
data class TodoEntity(
    val id: UUID,
    val title: String,
    val description: String?,
    val isCompleted: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
    val createdBy: String
)

/**
 * ユーザーエンティティ
 *
 * データベースから取得したユーザーのデータを表現するデータクラス。
 *
 * @property id ユーザーの一意識別子
 * @property username ユーザー名（一意）
 * @property email メールアドレス（一意）
 * @property passwordHash パスワードのハッシュ値
 * @property createdAt 作成日時
 * @property updatedAt 更新日時
 */
data class UserEntity(
    val id: Int,
    val username: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Instant,
    val updatedAt: Instant
)

/**
 * アサインエンティティ
 *
 * TODOとユーザーの関連を表現するデータクラス。
 *
 * @property id アサインの一意識別子
 * @property todoId 関連するTODOのID
 * @property userId 関連するユーザーのID
 * @property assignedAt アサインされた日時
 */
data class AssignEntity(
    val id: Int,
    val todoId: UUID,
    val userId: Int,
    val assignedAt: Instant
)
