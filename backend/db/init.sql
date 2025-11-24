-- ============================================
-- データベース初期化スクリプト
-- ============================================
--
-- 注意:
-- このスクリプトはDockerコンテナの初回起動時に実行されます。
-- テーブル、インデックス、トリガーの作成はFlywayで管理されます。
-- ここではデータベースユーザーの作成と権限付与のみを行います。
--
-- スキーマ管理: Flyway (db/migration/配下のSQLファイル)
-- ============================================

-- PostgreSQL拡張機能の有効化（UUID生成用）
-- FlywayマイグレーションとExposedで使用されます
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

GRANT ALL PRIVILEGES ON DATABASE main TO main;
GRANT ALL PRIVILEGES ON SCHEMA public TO main;

-- 将来作成されるテーブルとシーケンスにも権限を付与
-- これにより、Flywayでテーブルが作成された際に自動的に権限が付与されます
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO main;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON SEQUENCES TO main;

-- Flyway管理テーブルへのアクセス権限（マイグレーション実行時に必要）
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO main;

-- ============================================
-- 初期化完了
-- ============================================

DO $$
BEGIN
    RAISE NOTICE '==============================================';
    RAISE NOTICE 'Database initialization completed!';
    RAISE NOTICE '==============================================';
    RAISE NOTICE 'Database: main';
    RAISE NOTICE 'UUID extension: enabled';
    RAISE NOTICE 'Permissions: granted for future tables/sequences';
    RAISE NOTICE '';
    RAISE NOTICE 'Next step: Start the application';
    RAISE NOTICE 'Schema will be managed by Flyway migrations';
    RAISE NOTICE '==============================================';
END $$;
