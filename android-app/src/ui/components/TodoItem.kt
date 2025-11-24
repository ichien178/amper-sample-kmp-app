package jp.ichien178.sample.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import jp.ichien178.sample.app.data.dto.TodoResponse

/**
 * Todo項目コンポーネント
 *
 * 個々のTodoアイテムを表示するComposeコンポーネント。
 * チェックボックスとテキストを横並びに配置し、完了状態を切り替えられる。
 *
 * @param todo 表示するTodoデータ
 * @param onToggleComplete チェックボックスが押されたときのコールバック
 * @param modifier Modifierチェーン
 *
 * UI構成:
 * - Checkbox: 完了状態を表示・切り替え
 * - Column: タイトルと説明を縦に配置
 *   - タイトル: bodyLargeスタイル、完了時は取り消し線
 *   - 説明: bodySmallスタイル、グレー表示
 *
 * 使用例:
 * ```kotlin
 * TodoItem(
 *     todo = todoResponse,
 *     onToggleComplete = { todoId ->
 *         viewModel.toggleTodoComplete(todoId)
 *     }
 * )
 * ```
 *
 * 参考:
 * - [Compose Layouts](https://developer.android.com/jetpack/compose/layouts)
 * - [Material Design 3](https://developer.android.com/jetpack/compose/designsystems/material3)
 */
@Composable
fun TodoItem(
    todo: TodoResponse,
    onToggleComplete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // チェックボックス: 完了状態を表示・切り替え
        Checkbox(
            checked = todo.isCompleted,
            onCheckedChange = { onToggleComplete(todo.id) }
        )

        Spacer(modifier = Modifier.width(16.dp))

        // タイトルと説明を縦に配置
        Column(modifier = Modifier.weight(1f)) {
            // タイトル
            Text(
                text = todo.title,
                style = MaterialTheme.typography.bodyLarge,
                // 完了済みの場合は取り消し線を表示
                textDecoration = if (todo.isCompleted) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                },
                // 完了済みの場合は薄いグレーで表示
                color = if (todo.isCompleted) {
                    Color.Gray
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )

            // 説明（存在する場合のみ表示）
            todo.description?.let { desc ->
                if (desc.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            // 作成者を表示
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "作成者: ${todo.createdBy}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
