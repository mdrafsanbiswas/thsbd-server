import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.http.ContentType
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.module() {
    val cfg = environment.config.config("ktor.database")

    val dataSource = HikariDataSource(HikariConfig().apply {
        jdbcUrl = cfg.property("url").getString()
        username = cfg.property("user").getString()
        password = cfg.property("password").getString()
        maximumPoolSize = 3
    })

    routing {
        get("/") {
            call.respondText("✅ Server is running")
        }
        get("/check-db") {
            try {
                dataSource.connection.use { conn ->
                    val rs = conn.createStatement().executeQuery("SELECT version()")
                    rs.next()
                    call.respondText("✅ Connected!\n\n${rs.getString(1)}")
                }
            } catch (e: Exception) {
                call.respondText("❌ Connection failed:\n${e.message}")
            }
        }

        get("/products") {
            dataSource.connection.use { c ->
                // Return raw JSON directly from Postgres — no Kotlin data class needed
                c.createStatement()
                    .executeQuery("select coalesce(json_agg(p), '[]'::json) as data from products p")
                    .use { rs ->
                        rs.next()
                        val json = rs.getString("data") ?: "[]"
                        call.respondText(json, ContentType.Application.Json)
                    }
            }
        }
    }
}

