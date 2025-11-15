package com.app.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import javax.sql.DataSource
import java.sql.Connection

object Database {
    lateinit var dataSource: DataSource
        private set

    fun init(env: ApplicationEnvironment) {
        val cfg = env.config.config("ktor.database")
        val ds = HikariDataSource(HikariConfig().apply {
            jdbcUrl = cfg.property("url").getString()
            username = cfg.property("user").getString()
            password = cfg.property("password").getString()
            maximumPoolSize = 5
            addDataSourceProperty("preferQueryMode", "simple") // Required for Supabase PgBouncer
        })
        dataSource = ds
    }

    inline fun <T> use(block: (Connection) -> T): T =
        dataSource.connection.use(block)
}
