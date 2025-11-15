package com.app

import com.app.db.Database
import com.app.routes.productRoutes
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.netty.EngineMain
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun main(args: Array<String>) = EngineMain.main(args)

@Suppress("unused")
fun Application.module() {
    Database.init(environment)

    install(CallLogging)
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            val msg = cause.message ?: "Internal server error"
            call.respondText(
                """{"success":false,"data":null,"error":"$msg"}""",
                ContentType.Application.Json,
                HttpStatusCode.InternalServerError
            )
        }
    }

    routing {
        get("/") { call.respondText("""{"ok":true}""", ContentType.Application.Json) }
        productRoutes()
    }
}
