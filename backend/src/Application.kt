/*
 * Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

package com.example.com

import com.example.api.dto.ErrorResponse
import com.example.api.dto.TodoNotFoundException
import com.example.api.dto.ValidationException
import com.example.database.DatabaseFactory
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    // データベースの初期化
    DatabaseFactory.init()

    // Content Negotiation（JSON）の設定
    install(ContentNegotiation) {
        json()
    }

    // CORS設定
    install(CORS) {
        anyHost() // 開発環境用。本番環境では特定のホストのみ許可すること
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)
    }

    // エラーハンドリング（StatusPages）
    install(StatusPages) {
        // TodoNotFoundException → 404 Not Found
        exception<TodoNotFoundException> { call, cause ->
            call.respond(
                HttpStatusCode.NotFound,
                ErrorResponse.notFound(cause.message ?: "Todo not found")
            )
        }

        // ValidationException → 400 Bad Request
        exception<ValidationException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse.validationError(cause.fieldErrors)
            )
        }

        // IllegalArgumentException → 400 Bad Request
        exception<IllegalArgumentException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse.badRequest(cause.message ?: "Invalid request")
            )
        }

        // その他の例外 → 500 Internal Server Error
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse.internalError("An unexpected error occurred")
            )
        }
    }

    configureRouting()
}
