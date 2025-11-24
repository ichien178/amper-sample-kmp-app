package jp.ichien178.sample.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import jp.ichien178.sample.app.data.api.httpClient
import jp.ichien178.sample.app.data.repository.TodoRepositoryImpl
import jp.ichien178.sample.app.ui.components.AddTodoDialog
import jp.ichien178.sample.app.ui.components.TodoItem
import jp.ichien178.sample.app.ui.viewmodel.TodoViewModel

/**
 * Todoメイン画面
 *
 * Todoアプリのメイン画面を構成するComposeコンポーネント。
 * ViewModelを介してTodoの取得・作成・更新を行い、状態に応じてUIを切り替える。
 *
 * UI構成:
 * - Scaffold: Material Design 3 のレイアウト構造
 *   - TopAppBar: アプリのタイトル
 *   - FloatingActionButton: Todo追加ボタン
 *   - Body: 状態に応じて以下を表示
 *     - ローディング: CircularProgressIndicator
 *     - エラー: エラーメッセージと再試行ボタン
 *     - 空: "Todoがありません"メッセージ
 *     - 一覧: LazyColumnでTodoリストを表示
 *
 * @param viewModel TodoViewModel（省略可能、デフォルトで生成）
 *
 * 状態管理:
 * - LaunchedEffect: 画面表示時に一度だけTodoを読み込む
 * - showAddDialog: ダイアログの表示/非表示を管理
 *
 * 使用例:
 * ```kotlin
 * class MainActivity : ComponentActivity() {
 *     override fun onCreate(savedInstanceState: Bundle?) {
 *         super.onCreate(savedInstanceState)
 *         setContent {
 *             MaterialTheme {
 *                 TodoScreen()
 *             }
 *         }
 *     }
 * }
 * ```
 *
 * 参考:
 * - [Scaffold](https://developer.android.com/jetpack/compose/components/scaffold)
 * - [LazyColumn](https://developer.android.com/jetpack/compose/lists)
 * - [Side-effects](https://developer.android.com/jetpack/compose/side-effects)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    viewModel: TodoViewModel = remember {
        TodoViewModel(TodoRepositoryImpl(httpClient))
    }
) {
    val uiState = viewModel.uiState
    var showAddDialog by remember { mutableStateOf(false) }

    // 画面表示時に一度だけTodoを読み込む
    LaunchedEffect(Unit) {
        viewModel.loadTodos()
    }

    // エラーがある場合はSnackbarを表示
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // エラーが表示されたら自動的にクリア（3秒後）
            kotlinx.coroutines.delay(3000)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Todo App") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Todo"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                // ローディング中
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // エラーが発生
                uiState.error != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "エラーが発生しました",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = uiState.error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { viewModel.loadTodos() }) {
                            Text("再試行")
                        }
                    }
                }

                // Todoが空
                uiState.todos.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📝",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = "Todoがありません",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "右下の + ボタンから追加できます",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                // Todo一覧を表示
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(
                            items = uiState.todos,
                            key = { todo -> todo.id }
                        ) { todo ->
                            TodoItem(
                                todo = todo,
                                onToggleComplete = { todoId ->
                                    viewModel.toggleTodoComplete(todoId)
                                }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }

    // Todo追加ダイアログ
    if (showAddDialog) {
        AddTodoDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, description ->
                viewModel.createTodo(
                    title = title,
                    description = description,
                    createdBy = "android-user"
                )
            }
        )
    }
}
