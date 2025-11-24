package jp.ichien178.sample.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Todo追加ダイアログ
 *
 * 新しいTodoを作成するためのダイアログコンポーネント。
 * タイトルと説明を入力し、作成ボタンで新しいTodoを作成する。
 *
 * @param onDismiss ダイアログを閉じる時のコールバック
 * @param onConfirm 作成ボタンが押された時のコールバック（タイトル、説明）
 * @param createdBy 作成者のユーザー名（デフォルト: "android-user"）
 *
 * UI構成:
 * - TextField（タイトル）: 必須入力
 * - TextField（説明）: オプション入力
 * - ボタン:
 *   - 作成: タイトルが空でない場合のみ有効
 *   - キャンセル: ダイアログを閉じる
 *
 * バリデーション:
 * - タイトルが空白の場合、作成ボタンは無効化される
 *
 * 使用例:
 * ```kotlin
 * var showDialog by remember { mutableStateOf(false) }
 *
 * if (showDialog) {
 *     AddTodoDialog(
 *         onDismiss = { showDialog = false },
 *         onConfirm = { title, description ->
 *             viewModel.createTodo(title, description, "android-user")
 *         }
 *     )
 * }
 * ```
 *
 * 参考:
 * - [Dialogs](https://developer.android.com/jetpack/compose/components/dialog)
 * - [State in Compose](https://developer.android.com/jetpack/compose/state)
 */
@Composable
fun AddTodoDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, description: String?) -> Unit,
    createdBy: String = "android-user"
) {
    // タイトルと説明の入力状態を管理
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("新しいTodoを作成")
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // タイトル入力フィールド
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("タイトル *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    // タイトルが空の場合はエラー表示
                    isError = title.isBlank() && title.isNotEmpty()
                )

                // 説明入力フィールド
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("説明（任意）") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 5
                )

                // 作成者情報の表示
                Text(
                    text = "作成者: $createdBy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // タイトルが空でない場合のみ作成
                    if (title.isNotBlank()) {
                        val desc = description.takeIf { it.isNotBlank() }
                        onConfirm(title, desc)
                        onDismiss()
                    }
                },
                // タイトルが空の場合はボタンを無効化
                enabled = title.isNotBlank()
            ) {
                Text("作成")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("キャンセル")
            }
        }
    )
}
