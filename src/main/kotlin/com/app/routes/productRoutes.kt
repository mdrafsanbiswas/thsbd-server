package com.app.routes

import com.app.db.Database
import com.app.utils.error
import com.app.utils.okArray
import com.app.utils.okObject
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route

fun Route.productRoutes() {
    route("/products") {
        get {
            Database.use { conn ->
                conn.createStatement().use { st ->
                    st.executeQuery(
                        "SELECT COALESCE(json_agg(p ORDER BY p.id), '[]'::json) AS data FROM products p"
                    ).use { rs ->
                        rs.next()
                        val jsonArray = rs.getString("data") ?: "[]"
                        call.respondText(okArray(jsonArray), ContentType.Application.Json)
                    }
                }
            }
        }

        get("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respondText(
                    error("Invalid ID"),
                    ContentType.Application.Json,
                    HttpStatusCode.BadRequest
                )

            Database.use { conn ->
                conn.prepareStatement("SELECT row_to_json(p) AS data FROM products p WHERE p.id = ?")
                    .use { ps ->
                        ps.setInt(1, id)
                        ps.executeQuery().use { rs ->
                            if (rs.next() && rs.getString("data") != null) {
                                call.respondText(
                                    okObject(rs.getString("data")),
                                    ContentType.Application.Json
                                )
                            } else {
                                call.respondText(
                                    error("Product not found"),
                                    ContentType.Application.Json,
                                    HttpStatusCode.NotFound
                                )
                            }
                        }
                    }
            }
        }
    }
}
