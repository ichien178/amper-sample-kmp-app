# タスク管理: マイグレーションツール導入

## Phase 1: 調査（完了）

- [x] Atlasの機能・特徴調査
- [x] PostgreSQLサポート確認
- [x] ORM対応状況調査
- [x] ExposedとAtlasの統合可能性調査
- [x] 代替案（Exposed MigrationUtils、Flyway）調査
- [x] 調査レポート作成

## Phase 2: 設計（完了）

- [x] 統合方法の比較検討
- [x] 推奨アプローチの決定
- [x] アーキテクチャ設計
- [x] 運用フロー設計
- [x] 設計ドキュメント作成
- [x] ユーザーへの質問事項整理

## Phase 3: ユーザー確認（進行中）

- [ ] 調査結果の報告
- [ ] 選択肢の提示
  - 選択肢A: Exposed MigrationUtils
  - 選択肢B: Atlasカスタム統合
  - 選択肢C: Flyway
- [ ] ユーザーの意思決定待ち

## Phase 4: POC実装（ユーザー決定後）

### 選択肢Aの場合: Exposed MigrationUtils

- [ ] 依存関係の追加（exposed-migration）
- [ ] MigrationManagerクラス作成
  - [ ] checkMigration()実装
  - [ ] generateMigrationScript()実装
  - [ ] applyMigration()実装
- [ ] DatabaseFactory.kt更新
  - [ ] 環境別初期化ロジック追加
- [ ] migrationsディレクトリ作成
- [ ] マイグレーション生成スクリプト作成
- [ ] テスト作成
  - [ ] マイグレーション検出テスト
  - [ ] マイグレーション適用テスト
  - [ ] スキーマ整合性テスト

### 選択肢Bの場合: Atlasカスタム統合

- [ ] Atlasのインストール（`curl -sSf https://atlasgo.sh | sh`）
- [ ] DDL生成スクリプト作成
- [ ] スキーマファイル（schema.sql）生成
- [ ] atlas.hcl設定ファイル作成
- [ ] マイグレーションワークフローのPOC
  - [ ] Declarativeモード検証
  - [ ] Versionedモード検証
- [ ] CI/CD統合設計
- [ ] テスト作成

### 選択肢Cの場合: Flyway統合

- [ ] Flyway依存関係の追加
- [ ] Flyway設定ファイル作成
- [ ] マイグレーションディレクトリ構造作成
- [ ] Flyway初期化コード作成
- [ ] 初回マイグレーションファイル作成
- [ ] テスト作成

## Phase 5: 評価とドキュメント化

- [ ] POCの評価
  - [ ] 機能の十分性
  - [ ] 開発者体験
  - [ ] パフォーマンス
  - [ ] 本番環境適用可能性
- [ ] 運用ガイド作成
- [ ] トラブルシューティングガイド作成
- [ ] チーム共有ドキュメント作成

## Phase 6: 本番導入（評価後）

- [ ] 本番環境の準備
- [ ] CI/CDパイプライン構築
- [ ] モニタリング設定
- [ ] ロールバック手順確認
- [ ] チームトレーニング
- [ ] 段階的ロールアウト

## 進行状況

- **Phase 1**: ✅ 完了
- **Phase 2**: ✅ 完了
- **Phase 3**: 🔄 進行中（ユーザー確認待ち）
- **Phase 4**: ⏳ 待機中
- **Phase 5**: ⏳ 待機中
- **Phase 6**: ⏳ 待機中
