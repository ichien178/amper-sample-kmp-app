# タスク管理: テーブル作成のKotlin/Exposed移行

## Phase 1: Tables.ktの更新
- [ ] UsersTableにインデックス定義を追加（username, email - UNIQUE制約で自動作成されるため不要）
- [ ] TodosTableにインデックス定義を追加
  - [ ] created_byのインデックス
  - [ ] is_completedのインデックス
  - [ ] created_atのインデックス
- [ ] AssignsTableにインデックス定義を追加
  - [ ] todo_idのインデックス
  - [ ] user_idのインデックス

## Phase 2: DatabaseFactory.ktの更新
- [ ] トリガー関数作成のSQL文を準備
- [ ] Usersテーブル用トリガー作成のSQL文を準備
- [ ] Todosテーブル用トリガー作成のSQL文を準備
- [ ] SchemaUtils.create()後にトリガーSQL実行を実装
- [ ] エラーハンドリングを追加（トリガーが既に存在する場合など）

## Phase 3: init.sqlの更新
- [ ] CREATE TABLE文を削除（users, todos, assigns）
- [ ] CREATE INDEX文を削除
- [ ] CREATE TRIGGER文を削除
- [ ] トリガー関数定義（update_updated_at_column）を削除
- [ ] UUID拡張機能、ユーザー作成、権限付与、テストデータは維持

## Phase 4: 動作確認
- [ ] Dockerコンテナを再起動（clean start）
- [ ] アプリケーション起動時のログ確認
- [ ] テーブルが正しく作成されているか確認（psqlで確認）
- [ ] インデックスが作成されているか確認
- [ ] トリガーが作成されているか確認
- [ ] 既存のKotestテスト実行（17テスト全てパス）
- [ ] updated_at自動更新の動作確認

## Phase 5: ドキュメント更新
- [ ] 実装完了レポート作成
- [ ] 変更内容のサマリー作成
