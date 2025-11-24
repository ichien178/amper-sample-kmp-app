/*
 * Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

package com.example.com

import com.example.api.todoRoutes
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        // ヘルスチェック用エンドポイント
        get("/health") {
            call.respondText("OK")
        }

        // Todo API ルート
        todoRoutes()

        // 静的ファイル（JSファイル）を配信
        get("/static/web-app.mjs") {
            val jsFile = java.io.File("build/tasks/_ktor_compileJvm/static/web-app.mjs")
            if (jsFile.exists()) {
                call.respondFile(jsFile)
            } else {
                call.respond(HttpStatusCode.NotFound, "JS file not found")
            }
        }

        // ルートパス "/" で index.html を配信（最後に配置して他のルートを優先）
        get("/") {
            val indexHtml = this::class.java.classLoader.getResource("index.html")
            if (indexHtml != null) {
                call.respondText(indexHtml.readText(), ContentType.Text.Html)
            } else {
                call.respond(HttpStatusCode.NotFound, "index.html not found")
            }
        }
    }
}
