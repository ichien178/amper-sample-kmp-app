# Compose for Web + Ktor Todo アプリケーション タスクリスト

## 🎯 プロジェクト概要

Compose for WebとKtorを使用したTodoアプリケーションの開発タスク管理

ブランチ: `ichien/compose-web-todo-app`

## ✅ 進捗状況

- [x] Phase 0: Research（調査）
- [x] Phase 0: Specify（設計）
- [ ] Phase 1: Ktor REST API開発
- [ ] Phase 2: Compose for Web フロントエンド開発
- [ ] Phase 3: 統合・テスト
- [ ] Phase 4: ドキュメント作成

---

## Phase 0: Research & Specify ✅

### ✅ 調査（Research）

- [x] Compose for Web の技術調査
- [x] Amper の wasmJs/app サポート状況確認
- [x] Amper 公式サンプルの分析
- [x] Ktor 静的ファイル配信の調査

### ✅ 設計（Specify）

- [x] アーキテクチャ設計
- [x] REST API 仕様策定
- [x] UI設計
- [x] ディレクトリ構造設計
- [x] 設計ドキュメント作成（design.md）
- [x] タスクリスト作成（task.md）

---

## Phase 1: Ktor REST API開発 🔄

### 1.1 依存関係の追加

- [ ] module.yaml に以下を追加：
  - [ ] `$ktor.server.contentNegotiation` (JSON処理)
  - [ ] `$ktor.serialization.kotlinxJson` (Serialization)
  - [ ] `$ktor.server.cors` (CORS設定)
  - [ ] `$ktor.server.statusPages` (エラーハンドリング)

### 1.2 DTOクラスの作成

- [ ] `src/api/dto/TodoDto.kt` を作成
  - [ ] `TodoResponse` データクラス
  - [ ] `CreateTodoRequest` データクラス
  - [ ] `UpdateTodoRequest` データクラス
  - [ ] `TodoListResponse` データクラス
  - [ ] すべてに `@Serializable` アノテーション付与

- [ ] `src/api/dto/ErrorResponse.kt` を作成
  - [ ] `ErrorResponse` データクラス
  - [ ] エラーコード定義

### 1.3 API Routingの実装

- [ ] `src/api/TodoRoutes.kt` を作成
  - [ ] `GET /api/todos` - Todo一覧取得
  - [ ] `POST /api/todos` - Todo作成
  - [ ] `GET /api/todos/{id}` - 個別Todo取得
  - [ ] `PUT /api/todos/{id}` - Todo更新
  - [ ] `DELETE /api/todos/{id}` - Todo削除

### 1.4 Application設定の更新

- [ ] `src/Application.kt` の更新
  - [ ] `install(ContentNegotiation)` 追加
  - [ ] `install(CORS)` 追加
  - [ ] `install(StatusPages)` 追加
  - [ ] API routing 登録

- [ ] `src/Routing.kt` の更新
  - [ ] `configureApiRouting()` 関数追加
  - [ ] Todo API を `/api/*` にマウント

### 1.5 エラーハンドリング

- [ ] 例外ハンドラーの実装
  - [ ] 404 Not Found
  - [ ] 400 Bad Request
  - [ ] 500 Internal Server Error
  - [ ] カスタム例外クラス

### 1.6 APIテスト

- [ ] `test/api/TodoRoutesTest.kt` を作成
  - [ ] Todo一覧取得のテスト
  - [ ] Todo作成のテスト
  - [ ] Todo更新のテスト
  - [ ] Todo削除のテスト
  - [ ] エラーケースのテスト

- [ ] テスト実行と修正
  - [ ] `./amper test` でテスト実行
  - [ ] 失敗したテストの修正

---

## Phase 2: Compose for Web フロントエンド開発 🔄

### 2.1 web-appモジュールの作成

- [ ] `web-app/` ディレクトリ作成
- [ ] `web-app/module.yaml` 作成
  - [ ] `product: wasmJs/app` 設定
  - [ ] Compose依存関係追加
  - [ ] Ktor Client依存関係追加

### 2.2 基本構造の作成

- [ ] `web-app/src/` ディレクトリ作成
- [ ] `web-app/src/Main.kt` 作成
  - [ ] エントリーポイント実装
  - [ ] `renderComposable` で App コンポーネント呼び出し

- [ ] `web-app/src/App.kt` 作成
  - [ ] ルートComposable関数
  - [ ] Material Theme設定

### 2.3 データモデルの作成

- [ ] `web-app/src/model/Todo.kt` 作成
  - [ ] `Todo` データクラス
  - [ ] `@Serializable` アノテーション
  - [ ] バックエンドのTodoEntityと互換性確保

### 2.4 API Clientの実装

- [ ] `web-app/src/api/TodoApi.kt` 作成
  - [ ] HttpClientの設定
  - [ ] `fetchTodos(): List<Todo>` 関数
  - [ ] `createTodo(title, description): Todo` 関数
  - [ ] `updateTodo(id, updates): Todo` 関数
  - [ ] `deleteTodo(id): Boolean` 関数
  - [ ] エラーハンドリング

### 2.5 UIコンポーネントの実装

#### TodoFormコンポーネント

- [ ] `web-app/src/ui/TodoForm.kt` 作成
  - [ ] タイトル入力フィールド（TextField）
  - [ ] 説明入力フィールド（TextField）
  - [ ] 追加ボタン（Button）
  - [ ] フォーム状態管理（remember）
  - [ ] バリデーション
  - [ ] 送信ハンドラー

#### TodoItemコンポーネント

- [ ] `web-app/src/ui/TodoItem.kt` 作成
  - [ ] チェックボックス（Checkbox）
  - [ ] タイトル・説明表示（Text）
  - [ ] 削除ボタン（IconButton）
  - [ ] 完了状態のスタイリング
  - [ ] 作成者・日時表示

#### TodoListコンポーネント

- [ ] `web-app/src/ui/TodoList.kt` 作成
  - [ ] Todo項目のリスト表示（LazyColumn）
  - [ ] ローディング状態表示
  - [ ] エラー表示
  - [ ] 空状態表示（Todoがない場合）

### 2.6 状態管理の実装

- [ ] `App.kt` で状態管理
  - [ ] `todoList: List<Todo>` 状態
  - [ ] `isLoading: Boolean` 状態
  - [ ] `errorMessage: String?` 状態
  - [ ] Todo一覧読み込み処理
  - [ ] Todo追加処理
  - [ ] Todo更新処理
  - [ ] Todo削除処理

### 2.7 ビルドとテスト

- [ ] web-appのビルド
  - [ ] Amperでwasmファイルを生成
  - [ ] 生成物の確認（.wasm, .js, index.html）
  - [ ] ビルドエラーの修正

---

## Phase 3: 統合・テスト 🔄

### 3.1 Ktor側の静的ファイル配信設定

- [ ] `src/Application.kt` の更新
  - [ ] `install(StaticResources)` 追加
  - [ ] web-appのビルド成果物をリソースとして配信
  - [ ] `/` → `index.html`
  - [ ] `/static/*` → wasmファイル等

- [ ] `resources/application.yaml` の更新
  - [ ] CORS設定（開発環境用）
  - [ ] 静的ファイルパス設定

### 3.2 ビルドスクリプトの作成（オプション）

- [ ] `scripts/build-web.sh` 作成
  - [ ] web-appのビルド
  - [ ] 生成物のKtor resourcesディレクトリへのコピー

### 3.3 動作確認

- [ ] PostgreSQLの起動確認
- [ ] Ktorサーバーの起動
  - [ ] `./amper run`
  - [ ] ログ確認

- [ ] ブラウザでアクセス
  - [ ] `http://localhost:8080/` にアクセス
  - [ ] Compose for Webアプリが表示されることを確認

- [ ] 機能テスト
  - [ ] Todo一覧表示が動作するか
  - [ ] Todo追加が動作するか
  - [ ] Todoの完了/未完了切り替えが動作するか
  - [ ] Todo削除が動作するか

- [ ] エラーハンドリングテスト
  - [ ] 無効な入力の処理
  - [ ] ネットワークエラーの処理
  - [ ] サーバーエラーの処理

### 3.4 ブラウザ互換性確認

- [ ] Chrome での動作確認
- [ ] Firefox での動作確認
- [ ] Safari での動作確認

### 3.5 パフォーマンス確認

- [ ] 初期ロード時間の確認
- [ ] ファイルサイズの確認
- [ ] 必要に応じて最適化

---

## Phase 4: ドキュメント作成 🔄

### 4.1 READMEの作成

- [ ] `ai-docs/ichien-compose-web-todo-app/README.md` 作成
  - [ ] プロジェクト概要
  - [ ] 技術スタック
  - [ ] セットアップ手順
  - [ ] 開発・ビルド・実行方法
  - [ ] APIドキュメントへのリンク
  - [ ] スクリーンショット

### 4.2 コードコメントの整備

- [ ] すべてのファイルにKDocコメント追加
  - [ ] クラス・関数の説明
  - [ ] パラメータの説明
  - [ ] 戻り値の説明
  - [ ] 使用例

### 4.3 学習メモの作成

- [ ] `ai-docs/ichien-compose-web-todo-app/learnings.md` 作成
  - [ ] 学んだこと
  - [ ] つまずいたポイントと解決策
  - [ ] 参考になった資料
  - [ ] 今後の改善点

---

## 🐛 バグ・問題のトラッキング

発見したバグや問題をここに記録します。

### 未解決

（現在なし）

### 解決済み

（現在なし）

---

## 🔮 今後の拡張アイデア

将来的に追加したい機能：

- [ ] ユーザー認証・認可
- [ ] Todo検索機能
- [ ] Todoカテゴリー・タグ機能
- [ ] Todoの優先度設定
- [ ] 期限設定とリマインダー
- [ ] ダークモード対応
- [ ] レスポンシブデザイン
- [ ] オフライン対応（PWA）
- [ ] リアルタイム同期（WebSocket）

---

## 📊 進捗メモ

### 2025-11-04（セッション1：REST API + フロントエンド実装）

#### ✅ 完了
- ✅ Research完了（Amper、Compose for Web調査）
- ✅ 設計ドキュメント作成（design.md）
- ✅ タスクリスト作成（task.md）
- ✅ REST API開発完了
  - DTOクラス実装（TodoDto, ErrorResponse）
  - API Routing実装（全CRUD操作）
  - エラーハンドリング実装
  - 動作確認完了（curlテスト成功）
- ✅ Compose for Web フロントエンド実装
  - web-appモジュール作成（js/app） ※wasm-jsではなくjs/appを使用
  - データモデル実装
  - API Client実装（TodoApi）
  - UIコンポーネント実装
    - Main.kt（エントリーポイント）
    - App.kt（状態管理）
    - TodoForm.kt（追加フォーム）
    - TodoList.kt（一覧表示）

#### コミット
- `edbfea1` - feat: Ktor REST API for Todo CRUD operations
- `78b8dde` - feat: Compose for Web フロントエンド実装（WIP）

### 2025-11-04（セッション2：統合・ビルド・デプロイ）

#### ✅ 完了
1. **web-appのビルド成功**
   - Compose for Web HTML DOM API の構文修正
     - `InputType` のimport追加
     - `CSSSizeValue.Auto` → `"auto"` に修正
     - `lineHeight()` → `property("line-height", "1.5")` に修正
     - `margin()` → `property("margin", "0 auto")` に修正
   - `./amper build` で web-app.mjs (3MB) 生成成功

2. **Ktor側の統合完了**
   - index.html 作成（resources/index.html）
   - 静的ファイル配信実装（Routing.kt）
     - JSファイルをファイルシステムから直接配信
     - `get("/static/web-app.mjs")` で web-app.mjs を配信
   - サーバー起動成功（http://localhost:8080）

3. **動作確認**
   - ✅ index.html が正常に配信される
   - ✅ web-app.mjs が正常に配信される
   - ✅ REST API が正常に動作（/api/todos）
   - ✅ ヘルスチェックエンドポイント動作（/health）

#### 技術的な学び
- Compose for Web は Kotlin/Wasm ではなく Kotlin/JS（IR）を使用
- `product: js/app` で ESモジュール（.mjs）が生成される
- Amper マルチモジュールプロジェクトでは `--module` 指定が必要
- 静的ファイル配信は `respondFile()` で直接ファイルシステムから可能

#### ⏳ 次回の課題
1. **ブラウザでの動作確認**
   - http://localhost:8080 にアクセス
   - Compose for Web アプリが表示されるか確認
   - Todo追加・一覧表示・削除の動作確認

2. **最適化**
   - ビルドスクリプトの作成（web-appビルド → Ktorリソースにコピー）
   - 本番環境用の設定（CORS制限、圧縮など）

3. **ドキュメント整備**
   - READMEの作成
   - セットアップ手順の記載
   - スクリーンショットの追加

### 技術メモ

#### Amper設定
- `product: wasm-js/app` （`wasmJs/app`ではない）
- Compose設定: `compose: enabled`
- Serialization: `kotlin.serialization: json`

#### 学んだこと
- Ktor Content Negotiation + kotlinx.serialization の統合
- Ktor CORS設定（開発環境用）
- Ktor StatusPages による統一エラーハンドリング
- Compose for Web での状態管理（remember, mutableStateOf）
- Ktor Client でのAPI通信

---

## 📚 参考リンク

- [設計書](design.md)
- [Amper Documentation](https://github.com/JetBrains/amper)
- [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)
- [Ktor Documentation](https://ktor.io/docs/)
- [Kotlin/Wasm](https://kotlinlang.org/docs/wasm-overview.html)
