package jp.ichien178.sample.app.util

/**
 * API関連の定数
 *
 * アプリケーション全体で使用するAPI関連の定数を定義する。
 *
 * 注意事項:
 * - BASE_URLの `10.0.2.2` はAndroidエミュレータから開発マシンのlocalhostへ
 *   アクセスするための特別なIPアドレス
 * - 実機でテストする場合は、開発マシンのローカルIPアドレス
 *   （例: 192.168.1.100）に変更する必要がある
 *
 * 参考:
 * - [Android Emulator networking](https://developer.android.com/studio/run/emulator-networking)
 */
object ApiConstants {
    /**
     * APIのベースURL
     *
     * Androidエミュレータから開発マシン（localhost:8080）へアクセスするための
     * 特別なIPアドレスを使用。
     *
     * 環境別のURL:
     * - エミュレータ: http://10.0.2.2:8080
     * - 実機: http://[開発マシンのIP]:8080（例: http://192.168.1.100:8080）
     * - 本番環境: https://api.example.com
     */
    const val BASE_URL = "http://10.0.2.2:8080"

    /**
     * Todo APIのエンドポイントパス
     */
    const val TODOS_ENDPOINT = "/api/todos"

    /**
     * タイムアウト設定（ミリ秒）
     */
    const val REQUEST_TIMEOUT = 30_000L

    /**
     * 接続タイムアウト設定（ミリ秒）
     */
    const val CONNECT_TIMEOUT = 10_000L
}
