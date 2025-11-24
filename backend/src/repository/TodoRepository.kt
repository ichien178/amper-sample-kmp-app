package com.example.repository

import com.example.database.DatabaseFactory.dbQuery
import com.example.database.TodoEntity
import com.example.database.TodosTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import java.util.UUID

/**
 * TODOリポジトリ
 *
 * TODOテーブルに対するCRUD操作を提供します。
 * すべての操作は非同期（suspend関数）で実装されており、
 * Ktorのコルーチンランタイムと統合されています。
 *
 * 参考:
 * - Exposed DSL: https://github.com/JetBrains/Exposed/wiki/DSL
 * - SQL Operations: https://github.com/JetBrains/Exposed/wiki/DSL#read
 */
object TodoRepository {

    /**
     * 新しいTODOを作成します
     *
     * UUIDは自動生成され、作成日時と更新日時も自動的に設定されます。
     *
     * @param title TODOのタイトル（必須）
     * @param description TODOの詳細説明（オプション）
     * @param createdBy 作成者のユーザー名（必須）
     * @return 作成されたTODOのUUID
     *
     * 使用例:
     * ```kotlin
     * val todoId = TodoRepository.createTodo(
     *     title = "Exposedを学ぶ",
     *     description = "DSL APIの使い方を理解する",
     *     createdBy = "alice"
     * )
     * ```
     *
     * 参考: https://github.com/JetBrains/Exposed/wiki/DSL#insert
     */
    suspend fun createTodo(
        title: String,
        description: String?,
        createdBy: String
    ): UUID = dbQuery {
        TodosTable.insert {
            it[TodosTable.title] = title
            it[TodosTable.description] = description
            it[TodosTable.createdBy] = createdBy
            // id, createdAt, updatedAt, isCompleted はデフォルト値が使用される
        }[TodosTable.id]
    }

    /**
     * すべてのTODOを取得します
     *
     * @return すべてのTODOのリスト（作成日時の降順）
     *
     * 使用例:
     * ```kotlin
     * val allTodos = TodoRepository.getAllTodos()
     * allTodos.forEach { todo ->
     *     println("${todo.title}: ${if (todo.isCompleted) "完了" else "未完了"}")
     * }
     * ```
     *
     * パフォーマンス注意:
     * データが多い場合は、ページネーションの実装を検討してください。
     *
     * 参考: https://github.com/JetBrains/Exposed/wiki/DSL#select
     */
    suspend fun getAllTodos(): List<TodoEntity> = dbQuery {
        TodosTable.selectAll()
            .orderBy(TodosTable.createdAt to SortOrder.DESC)
            .map { rowToTodoEntity(it) }
    }

    /**
     * 指定されたIDのTODOを取得します
     *
     * @param id TODO の UUID
     * @return 該当するTODO、存在しない場合はnull
     *
     * 使用例:
     * ```kotlin
     * val todo = TodoRepository.getTodoById(someUuid)
     * if (todo != null) {
     *     println("Found: ${todo.title}")
     * } else {
     *     println("TODO not found")
     * }
     * ```
     *
     * 参考: https://github.com/JetBrains/Exposed/wiki/DSL#where
     */
    suspend fun getTodoById(id: UUID): TodoEntity? = dbQuery {
        TodosTable.selectAll()
            .where { TodosTable.id eq id }
            .map { rowToTodoEntity(it) }
            .singleOrNull()
    }

    /**
     * 指定されたユーザーが作成したTODOを取得します
     *
     * @param username 作成者のユーザー名
     * @return 該当するTODOのリスト（作成日時の降順）
     *
     * 使用例:
     * ```kotlin
     * val aliceTodos = TodoRepository.getTodosByCreatedBy("alice")
     * println("Aliceのタスク: ${aliceTodos.size}件")
     * ```
     *
     * 参考: https://github.com/JetBrains/Exposed/wiki/DSL#where
     */
    suspend fun getTodosByCreatedBy(username: String): List<TodoEntity> = dbQuery {
        TodosTable.selectAll()
            .where { TodosTable.createdBy eq username }
            .orderBy(TodosTable.createdAt to SortOrder.DESC)
            .map { rowToTodoEntity(it) }
    }

    /**
     * 完了状態でTODOをフィルタリングして取得します
     *
     * @param isCompleted 完了状態（true: 完了済み、false: 未完了）
     * @return 該当するTODOのリスト
     *
     * 使用例:
     * ```kotlin
     * val completedTodos = TodoRepository.getTodosByCompletionStatus(true)
     * val incompleteTodos = TodoRepository.getTodosByCompletionStatus(false)
     * ```
     */
    suspend fun getTodosByCompletionStatus(isCompleted: Boolean): List<TodoEntity> = dbQuery {
        TodosTable.selectAll()
            .where { TodosTable.isCompleted eq isCompleted }
            .orderBy(TodosTable.createdAt to SortOrder.DESC)
            .map { rowToTodoEntity(it) }
    }

    /**
     * 指定されたIDのTODOを更新します
     *
     * null を渡したフィールドは更新されません。
     * updated_at は自動的に現在時刻に更新されます。
     *
     * @param id 更新するTODOのUUID
     * @param title 新しいタイトル（オプション）
     * @param description 新しい説明（オプション）
     * @param isCompleted 新しい完了状態（オプション）
     * @return 更新が成功した場合true、TODOが存在しない場合false
     *
     * 使用例:
     * ```kotlin
     * // タイトルのみ更新
     * TodoRepository.updateTodo(
     *     id = todoId,
     *     title = "新しいタイトル"
     * )
     *
     * // 完了状態のみ更新
     * TodoRepository.updateTodo(
     *     id = todoId,
     *     isCompleted = true
     * )
     * ```
     *
     * 参考: https://github.com/JetBrains/Exposed/wiki/DSL#update
     */
    suspend fun updateTodo(
        id: UUID,
        title: String? = null,
        description: String? = null,
        isCompleted: Boolean? = null
    ): Boolean = dbQuery {
        val updateCount = TodosTable.update({ TodosTable.id eq id }) {
            title?.let { newTitle -> it[TodosTable.title] = newTitle }
            description?.let { newDesc -> it[TodosTable.description] = newDesc }
            isCompleted?.let { newStatus -> it[TodosTable.isCompleted] = newStatus }
            // updated_at は PostgreSQL のトリガーで自動更新される
        }
        updateCount > 0
    }

    /**
     * 指定されたIDのTODOを削除します
     *
     * 関連するアサイン情報も CASCADE により自動削除されます。
     *
     * @param id 削除するTODOのUUID
     * @return 削除が成功した場合true、TODOが存在しない場合false
     *
     * 使用例:
     * ```kotlin
     * val deleted = TodoRepository.deleteTodo(todoId)
     * if (deleted) {
     *     println("TODO deleted successfully")
     * } else {
     *     println("TODO not found")
     * }
     * ```
     *
     * 注意: この操作は元に戻せません。
     *
     * 参考: https://github.com/JetBrains/Exposed/wiki/DSL#delete
     */
    suspend fun deleteTodo(id: UUID): Boolean = dbQuery {
        val deleteCount = TodosTable.deleteWhere { TodosTable.id eq id }
        deleteCount > 0
    }

    /**
     * すべてのTODOを削除します（テスト用）
     *
     * 注意: 本番環境では使用しないでください。
     * この関数は主にテストのクリーンアップに使用されます。
     *
     * @return 削除されたTODOの数
     */
    suspend fun deleteAllTodos(): Int = dbQuery {
        TodosTable.deleteAll()
    }

    /**
     * ResultRowをTodoEntityに変換します
     *
     * @param row データベースの行
     * @return TodoEntity
     */
    private fun rowToTodoEntity(row: ResultRow): TodoEntity {
        return TodoEntity(
            id = row[TodosTable.id],
            title = row[TodosTable.title],
            description = row[TodosTable.description],
            isCompleted = row[TodosTable.isCompleted],
            createdAt = row[TodosTable.createdAt],
            updatedAt = row[TodosTable.updatedAt],
            createdBy = row[TodosTable.createdBy]
        )
    }
}
