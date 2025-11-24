# Android Todo アプリケーション - 実装まとめ

**ブランチ:** `ichien/android-todo-app-integration`
**作成日:** 2025-01-19

---

## 実装概要

KtorサーバーのTodo APIと連携するAndroidアプリケーションを実装しました。
Kotlin Multiplatform、Jetpack Compose、Ktor Client、ViewModelを活用した
現代的なAndroidアプリケーション開発のベストプラクティスに基づいています。

---

## 実装したファイル一覧

### 1. 依存関係設定

#### android-app/module.yaml
- Ktor Client Android依存を追加
- ViewModel Compose依存を追加
- Logging プラグイン依存を追加
- Coroutines Android依存を追加

**参考:**
- [Ktor Client Engines](https://ktor.io/docs/client-engines.html#android)

---

### 2. データ層（Data Layer）

#### 2.1 DTOs（Data Transfer Objects）

**android-app/src/data/dto/TodoResponse.kt**
- サーバーから受け取るTodoデータのモデル
- `@Serializable` アノテーションでJSON自動変換
- 7つのプロパティ: id, title, description, isCompleted, createdAt, updatedAt, createdBy

**android-app/src/data/dto/TodoListResponse.kt**
- Todo一覧レスポンスのラッパー
- todosリストとcountプロパティ

**android-app/src/data/dto/CreateTodoRequest.kt**
- Todo作成リクエストのモデル
- title, description, createdBy

**android-app/src/data/dto/UpdateTodoRequest.kt**
- Todo更新リクエストのモデル
- すべてのフィールドがオプショナル（部分更新対応）

**学習ポイント:**
- データクラスの自動生成メソッド（equals, hashCode, toString, copy）
- `@Serializable` によるJSONシリアライゼーション
- デフォルト引数によるオプショナルフィールドの表現

**参考:**
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)
- [Data Classes](https://kotlinlang.org/docs/data-classes.html)

#### 2.2 定数管理

**android-app/src/util/Constants.kt**
- API関連の定数を一元管理
- BASE_URL: `http://10.0.2.2:8080`（エミュレータ用）
- エンドポイント、タイムアウト設定

**学習ポイント:**
- `object` によるシングルトン
- Androidエミュレータから localhost へのアクセス方法（10.0.2.2）

**参考:**
- [Android Emulator networking](https://developer.android.com/studio/run/emulator-networking)

#### 2.3 HTTP Client

**android-app/src/data/api/KtorClient.kt**
- Ktor HttpClientのファクトリーとシングルトン
- ContentNegotiation プラグイン（JSON変換）
- Logging プラグイン（デバッグ用）
- Android Engine使用

**学習ポイント:**
- HttpClientの設定とプラグインのインストール
- `by lazy` による遅延初期化
- JSONシリアライゼーション設定（ignoreUnknownKeys など）

**参考:**
- [Ktor Client](https://ktor.io/docs/client.html)
- [Content Negotiation](https://ktor.io/docs/serialization-client.html)
- [Ktor Client Logging](https://ktor.io/docs/client-logging.html)

#### 2.4 Repository

**android-app/src/data/repository/TodoRepository.kt**
- Repositoryパターンのインターフェース
- 3つのメソッド: getAllTodos, createTodo, updateTodo
- すべて suspend 関数で Result 型を返す

**android-app/src/data/repository/TodoRepositoryImpl.kt**
- Repositoryの実装クラス
- Ktor HttpClientを使用してAPI通信
- `runCatching` で例外を Result にラップ

**学習ポイント:**
- Repository パターンによるデータソースの抽象化
- suspend 関数による非同期処理
- Result 型による関数型エラーハンドリング
- `runCatching` の使用方法

**参考:**
- [Repository Pattern](https://developer.android.com/topic/architecture/data-layer)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Result type](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin/-result/)

---

### 3. ビジネスロジック層（Business Logic Layer）

#### 3.1 UI State

**android-app/src/ui/viewmodel/TodoUiState.kt**
- Compose UIの状態を表現するデータクラス
- 3つのプロパティ: todos, isLoading, error

**学習ポイント:**
- イミュータブルな状態管理
- データクラスの `copy()` メソッド

**参考:**
- [State in Compose](https://developer.android.com/jetpack/compose/state)

#### 3.2 ViewModel

**android-app/src/ui/viewmodel/TodoViewModel.kt**
- UIロジックと状態管理を担当
- 4つのメソッド: loadTodos, createTodo, toggleTodoComplete, clearError
- viewModelScope でコルーチンを実行
- mutableStateOf で状態を管理

**学習ポイント:**
- ViewModelの役割と責務
- viewModelScope による自動的なライフサイクル管理
- mutableStateOf による Compose の状態管理
- onSuccess / onFailure による Result 型の処理

**参考:**
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [ViewModelScope](https://developer.android.com/topic/libraries/architecture/coroutines#viewmodelscope)
- [State and Jetpack Compose](https://developer.android.com/jetpack/compose/state)

---

### 4. プレゼンテーション層（Presentation Layer）

#### 4.1 UIコンポーネント

**android-app/src/ui/components/TodoItem.kt**
- 個々のTodo項目を表示
- Checkbox + タイトル + 説明 + 作成者
- 完了時は取り消し線とグレー表示

**学習ポイント:**
- Row と Column によるレイアウト構築
- Modifier によるスタイリング
- Material Design 3 コンポーネント

**参考:**
- [Compose Layouts](https://developer.android.com/jetpack/compose/layouts)
- [Material Design 3](https://developer.android.com/jetpack/compose/designsystems/material3)

**android-app/src/ui/components/AddTodoDialog.kt**
- Todo作成ダイアログ
- タイトルと説明の入力フィールド
- バリデーション（タイトルが空の場合は作成ボタン無効化）

**学習ポイント:**
- remember + mutableStateOf でローカル状態管理
- AlertDialog の実装
- OutlinedTextField の使用

**参考:**
- [Dialogs](https://developer.android.com/jetpack/compose/components/dialog)
- [State in Compose](https://developer.android.com/jetpack/compose/state)

#### 4.2 メイン画面

**android-app/src/ui/TodoScreen.kt**
- アプリのメイン画面
- Scaffold レイアウト（TopAppBar, FAB, Body）
- 状態に応じたUI切り替え:
  - ローディング: CircularProgressIndicator
  - エラー: エラーメッセージ + 再試行ボタン
  - 空: "Todoがありません" メッセージ
  - 一覧: LazyColumn でリスト表示

**学習ポイント:**
- Scaffold による Material Design レイアウト
- LaunchedEffect で初期化処理
- when 式による状態別UI分岐
- LazyColumn による効率的なリスト表示

**参考:**
- [Scaffold](https://developer.android.com/jetpack/compose/components/scaffold)
- [Side-effects in Compose](https://developer.android.com/jetpack/compose/side-effects)
- [LazyColumn](https://developer.android.com/jetpack/compose/lists)

#### 4.3 エントリーポイント

**android-app/src/MainActivity.kt**
- アプリケーションのエントリーポイント
- setContent で Compose UI を設定
- MaterialTheme + TodoScreen

**学習ポイント:**
- ComponentActivity の使用
- setContent による Compose UI の構築

**参考:**
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [ComponentActivity](https://developer.android.com/reference/androidx/activity/ComponentActivity)

---

## アーキテクチャ図

```
┌─────────────────────────────────────────┐
│       Presentation Layer                │
│                                          │
│  MainActivity.kt                        │
│       │                                  │
│       ├─ TodoScreen.kt                  │
│       │    ├─ TodoItem.kt               │
│       │    └─ AddTodoDialog.kt          │
│       │                                  │
│       └─ TodoViewModel.kt               │
│            └─ TodoUiState.kt            │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│         Business Logic Layer            │
│                                          │
│  TodoViewModel                          │
│   - loadTodos()                         │
│   - createTodo()                        │
│   - toggleTodoComplete()                │
└────────────────┬────────────────────────┘
                 │
┌────────────────▼────────────────────────┐
│            Data Layer                    │
│                                          │
│  TodoRepository (Interface)             │
│       │                                  │
│       └─ TodoRepositoryImpl             │
│            └─ KtorClient (httpClient)   │
│                                          │
│  DTOs:                                  │
│   - TodoResponse                        │
│   - TodoListResponse                    │
│   - CreateTodoRequest                   │
│   - UpdateTodoRequest                   │
└────────────────┬────────────────────────┘
                 │
                 │ HTTP/JSON
                 ▼
      ┌──────────────────┐
      │  Ktor Server API │
      │  localhost:8080  │
      └──────────────────┘
```

---

## 実装で学んだ技術

### 1. Kotlin言語

- ✅ データクラス（equals, hashCode, toString, copy の自動生成）
- ✅ オブジェクト式（シングルトン）
- ✅ 拡張関数
- ✅ デフォルト引数
- ✅ Null安全
- ✅ コルーチン（suspend 関数、viewModelScope）
- ✅ Result 型による関数型エラーハンドリング

**参考:**
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### 2. Jetpack Compose

- ✅ 宣言的UI（@Composable アノテーション）
- ✅ 状態管理（mutableStateOf, remember）
- ✅ LaunchedEffect による副作用の処理
- ✅ Scaffold レイアウト
- ✅ LazyColumn による効率的なリスト表示
- ✅ Material Design 3 コンポーネント

**参考:**
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [State and Jetpack Compose](https://developer.android.com/jetpack/compose/state)
- [Side-effects in Compose](https://developer.android.com/jetpack/compose/side-effects)

### 3. Android Architecture Components

- ✅ ViewModel によるUI状態管理
- ✅ viewModelScope による自動的なライフサイクル管理
- ✅ Repository パターンによるデータソースの抽象化

**参考:**
- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)

### 4. Ktor Client

- ✅ HttpClient の設定
- ✅ ContentNegotiation プラグイン（JSON変換）
- ✅ Logging プラグイン（デバッグ）
- ✅ Android Engine の使用
- ✅ GET, POST, PUT リクエスト

**参考:**
- [Ktor Client](https://ktor.io/docs/client.html)
- [Content Negotiation](https://ktor.io/docs/serialization-client.html)

### 5. kotlinx.serialization

- ✅ @Serializable アノテーション
- ✅ JSON自動シリアライゼーション/デシリアライゼーション
- ✅ ignoreUnknownKeys の設定

**参考:**
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)

---

## 動作確認方法

### 1. Ktorサーバーの起動

```bash
cd examples/ktor
./amper run
```

ブラウザで http://localhost:8080/api/todos にアクセスして動作確認。

### 2. Androidアプリのビルド

```bash
cd examples/android-app
./amper build
```

### 3. Androidアプリの実行

Android Studioでプロジェクトを開き、エミュレータまたは実機で実行。

### 4. 動作確認項目

- [ ] アプリ起動時にTodo一覧が表示される
- [ ] FABボタンで新しいTodoを作成できる
- [ ] チェックボックスでTodoの完了状態を切り替えられる
- [ ] サーバーとの通信エラーが適切に表示される

---

## トラブルシューティング

### ネットワーク接続エラー

**症状:** "Failed to connect" エラーが表示される

**原因と対策:**
1. Ktorサーバーが起動しているか確認
2. エミュレータの場合、BASE_URLが `10.0.2.2` になっているか確認
3. 実機の場合、開発マシンのローカルIPアドレスに変更

### コンパイルエラー

**症状:** ビルド時にエラーが発生する

**対策:**
1. 依存関係が正しく設定されているか確認（module.yaml）
2. kotlinx.serialization プラグインが有効になっているか確認

---

## 今後の改善案

### 機能追加

- [ ] Todo削除機能の実装
- [ ] Todo編集機能（詳細画面）
- [ ] フィルタリング機能（完了/未完了）
- [ ] ソート機能（作成日時順、タイトル順）
- [ ] 検索機能

### アーキテクチャ改善

- [ ] Hilt導入による依存性注入
- [ ] Room Database によるオフライン対応
- [ ] DataStore によるユーザー設定保存
- [ ] Navigation Compose による画面遷移

### テスト

- [ ] Unit Test（ViewModel, Repository）
- [ ] Integration Test（API通信）
- [ ] UI Test（Compose UI）

### UI/UX改善

- [ ] スワイプで削除
- [ ] Pull-to-refresh
- [ ] アニメーション追加
- [ ] ダークモード対応
- [ ] Material You カラースキーム

---

## 参考リンク集

### 公式ドキュメント

- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Android Developers](https://developer.android.com/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Ktor Documentation](https://ktor.io/docs/welcome.html)
- [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization)

### アーキテクチャ

- [Guide to app architecture](https://developer.android.com/topic/architecture)
- [Repository Pattern](https://developer.android.com/topic/architecture/data-layer)
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)

### Jetpack Compose

- [Compose Layouts](https://developer.android.com/jetpack/compose/layouts)
- [State and Jetpack Compose](https://developer.android.com/jetpack/compose/state)
- [Side-effects in Compose](https://developer.android.com/jetpack/compose/side-effects)
- [Material Design 3](https://developer.android.com/jetpack/compose/designsystems/material3)

---

**作成日:** 2025-01-19
**最終更新:** 2025-01-19
