/*
 * Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

package jp.ichien178.sample.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import jp.ichien178.sample.app.ui.TodoScreen

/**
 * Todo アプリケーションのメインアクティビティ
 *
 * Androidアプリケーションのエントリーポイント。
 * Jetpack Composeを使用してUIを構築する。
 *
 * このアクティビティは以下を行う:
 * 1. setContentでCompose UIを設定
 * 2. MaterialThemeでMaterial Design 3のテーマを適用
 * 3. TodoScreenを表示
 *
 * アーキテクチャ:
 * - Presentation Layer: TodoScreen（Compose UI）
 * - Business Logic Layer: TodoViewModel（状態管理）
 * - Data Layer: TodoRepository（API通信）
 *
 * 参考:
 * - [Jetpack Compose](https://developer.android.com/jetpack/compose)
 * - [ComponentActivity](https://developer.android.com/reference/androidx/activity/ComponentActivity)
 * - [Material Design 3](https://m3.material.io/)
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TodoScreen()
            }
        }
    }
}