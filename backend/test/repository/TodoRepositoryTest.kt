package com.example.repository

import com.example.database.DatabaseFactory
import com.example.database.TodosTable
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

/**
 * TodoRepositoryのテスト
 *
 * Kotestの FunSpec スタイルを使用して、TodoRepository の
 * CRUD操作を包括的にテストします。
 *
 * テスト前提条件:
 * - PostgreSQLが localhost:5432 で起動していること
 * - データベース 'main' が存在すること
 * - ユーザー 'ichien' / パスワード 'password' で接続できること
 *
 * セットアップ:
 * ```bash
 * cd examples/ktor
 * docker-compose up -d
 * ```
 *
 * 参考:
 * - Kotest FunSpec: https://kotest.io/docs/framework/testing-styles.html#fun-spec
 * - Kotest Matchers: https://kotest.io/docs/assertions/matchers.html
 */
class TodoRepositoryTest : FunSpec({

    // テストスイート全体の前に一度だけ実行
    beforeSpec {
        // データベースの初期化
        // localhost代わりに127.0.0.1を使用（IPv6の問題を回避）
        DatabaseFactory.init(
            jdbcUrl = "jdbc:postgresql://127.0.0.1:5433/main",
            username = "ichien",
            password = "password"
        )
    }

    // 各テストの前に実行（テストデータのクリーンアップ）
    beforeEach {
        transaction {
            TodosTable.deleteAll()
        }
    }

    // ==================== CREATE操作のテスト ====================

    test("新しいTODOを作成できる") {
        // Given: テストデータの準備
        val title = "Exposedの学習"
        val description = "DSL APIを理解する"
        val createdBy = "alice"

        // When: TODOを作成
        val todoId = TodoRepository.createTodo(
            title = title,
            description = description,
            createdBy = createdBy
        )

        // Then: 正しく作成されたことを確認
        todoId shouldNotBe null

        val created = TodoRepository.getTodoById(todoId)
        created shouldNotBe null
        created!!.title shouldBe title
        created.description shouldBe description
        created.createdBy shouldBe createdBy
        created.isCompleted shouldBe false
    }

    test("descriptionがnullのTODOを作成できる") {
        // Given
        val title = "シンプルなタスク"

        // When
        val todoId = TodoRepository.createTodo(
            title = title,
            description = null,
            createdBy = "bob"
        )

        // Then
        val created = TodoRepository.getTodoById(todoId)
        created shouldNotBe null
        created!!.description shouldBe null
    }

    // ==================== READ操作のテスト ====================

    test("全てのTODOを取得できる") {
        // Given: 複数のTODOを作成
        TodoRepository.createTodo("タスク1", "説明1", "alice")
        TodoRepository.createTodo("タスク2", "説明2", "bob")
        TodoRepository.createTodo("タスク3", "説明3", "charlie")

        // When: 全件取得
        val todos = TodoRepository.getAllTodos()

        // Then: 3件取得できる
        todos shouldHaveSize 3
    }

    test("TODOが存在しない場合、空のリストが返る") {
        // Given: データなし

        // When
        val todos = TodoRepository.getAllTodos()

        // Then
        todos.shouldBeEmpty()
    }

    test("IDを指定してTODOを取得できる") {
        // Given
        val todoId = TodoRepository.createTodo(
            title = "特定のタスク",
            description = "これを取得する",
            createdBy = "alice"
        )

        // When
        val todo = TodoRepository.getTodoById(todoId)

        // Then
        todo shouldNotBe null
        todo!!.id shouldBe todoId
        todo.title shouldBe "特定のタスク"
    }

    test("存在しないIDを指定した場合、nullが返る") {
        // Given: ランダムなUUID
        val nonExistentId = UUID.randomUUID()

        // When
        val todo = TodoRepository.getTodoById(nonExistentId)

        // Then
        todo shouldBe null
    }

    test("作成者でTODOをフィルタリングできる") {
        // Given: 異なるユーザーのTODOを作成
        TodoRepository.createTodo("Aliceのタスク1", null, "alice")
        TodoRepository.createTodo("Aliceのタスク2", null, "alice")
        TodoRepository.createTodo("Bobのタスク", null, "bob")

        // When
        val aliceTodos = TodoRepository.getTodosByCreatedBy("alice")

        // Then
        aliceTodos shouldHaveSize 2
        aliceTodos.all { it.createdBy == "alice" } shouldBe true
    }

    test("完了状態でTODOをフィルタリングできる") {
        // Given: 完了と未完了のTODOを作成
        val todo1Id = TodoRepository.createTodo("未完了タスク", null, "alice")
        val todo2Id = TodoRepository.createTodo("完了タスク", null, "alice")

        // 1つを完了にする
        TodoRepository.updateTodo(todo2Id, isCompleted = true)

        // When
        val completedTodos = TodoRepository.getTodosByCompletionStatus(true)
        val incompleteTodos = TodoRepository.getTodosByCompletionStatus(false)

        // Then
        completedTodos shouldHaveSize 1
        incompleteTodos shouldHaveSize 1
        completedTodos[0].isCompleted shouldBe true
        incompleteTodos[0].isCompleted shouldBe false
    }

    // ==================== UPDATE操作のテスト ====================

    test("TODOのタイトルを更新できる") {
        // Given
        val todoId = TodoRepository.createTodo(
            title = "古いタイトル",
            description = "説明",
            createdBy = "alice"
        )

        // When
        val updated = TodoRepository.updateTodo(
            id = todoId,
            title = "新しいタイトル"
        )

        // Then
        updated shouldBe true

        val todo = TodoRepository.getTodoById(todoId)
        todo!!.title shouldBe "新しいタイトル"
        todo.description shouldBe "説明" // 他のフィールドは変更されない
    }

    test("TODOの説明を更新できる") {
        // Given
        val todoId = TodoRepository.createTodo(
            title = "タイトル",
            description = "古い説明",
            createdBy = "alice"
        )

        // When
        val updated = TodoRepository.updateTodo(
            id = todoId,
            description = "新しい説明"
        )

        // Then
        updated shouldBe true

        val todo = TodoRepository.getTodoById(todoId)
        todo!!.description shouldBe "新しい説明"
    }

    test("TODOの完了状態を更新できる") {
        // Given
        val todoId = TodoRepository.createTodo(
            title = "タスク",
            description = null,
            createdBy = "alice"
        )

        // When
        val updated = TodoRepository.updateTodo(
            id = todoId,
            isCompleted = true
        )

        // Then
        updated shouldBe true

        val todo = TodoRepository.getTodoById(todoId)
        todo!!.isCompleted shouldBe true
    }

    test("複数のフィールドを同時に更新できる") {
        // Given
        val todoId = TodoRepository.createTodo(
            title = "古いタイトル",
            description = "古い説明",
            createdBy = "alice"
        )

        // When
        val updated = TodoRepository.updateTodo(
            id = todoId,
            title = "新しいタイトル",
            description = "新しい説明",
            isCompleted = true
        )

        // Then
        updated shouldBe true

        val todo = TodoRepository.getTodoById(todoId)
        todo!!.title shouldBe "新しいタイトル"
        todo.description shouldBe "新しい説明"
        todo.isCompleted shouldBe true
    }

    test("存在しないTODOを更新しようとするとfalseが返る") {
        // Given: 存在しないUUID
        val nonExistentId = UUID.randomUUID()

        // When
        val updated = TodoRepository.updateTodo(
            id = nonExistentId,
            title = "新しいタイトル"
        )

        // Then
        updated shouldBe false
    }

    // ==================== DELETE操作のテスト ====================

    test("TODOを削除できる") {
        // Given
        val todoId = TodoRepository.createTodo(
            title = "削除するタスク",
            description = null,
            createdBy = "alice"
        )

        // When
        val deleted = TodoRepository.deleteTodo(todoId)

        // Then
        deleted shouldBe true

        val todo = TodoRepository.getTodoById(todoId)
        todo shouldBe null
    }

    test("存在しないTODOを削除しようとするとfalseが返る") {
        // Given: 存在しないUUID
        val nonExistentId = UUID.randomUUID()

        // When
        val deleted = TodoRepository.deleteTodo(nonExistentId)

        // Then
        deleted shouldBe false
    }

    test("すべてのTODOを削除できる") {
        // Given: 複数のTODOを作成
        TodoRepository.createTodo("タスク1", null, "alice")
        TodoRepository.createTodo("タスク2", null, "bob")
        TodoRepository.createTodo("タスク3", null, "charlie")

        // When
        val deletedCount = TodoRepository.deleteAllTodos()

        // Then
        deletedCount shouldBe 3

        val todos = TodoRepository.getAllTodos()
        todos.shouldBeEmpty()
    }

    // ==================== 統合テスト ====================

    test("CRUD操作の統合テスト") {
        // Create
        val todoId = TodoRepository.createTodo(
            title = "統合テスト",
            description = "全操作を確認",
            createdBy = "alice"
        )

        // Read
        var todo = TodoRepository.getTodoById(todoId)
        todo shouldNotBe null
        todo!!.title shouldBe "統合テスト"
        todo.isCompleted shouldBe false

        // Update
        TodoRepository.updateTodo(
            id = todoId,
            title = "更新されたタイトル",
            isCompleted = true
        )

        todo = TodoRepository.getTodoById(todoId)
        todo!!.title shouldBe "更新されたタイトル"
        todo.isCompleted shouldBe true

        // Delete
        val deleted = TodoRepository.deleteTodo(todoId)
        deleted shouldBe true

        todo = TodoRepository.getTodoById(todoId)
        todo shouldBe null
    }
})
