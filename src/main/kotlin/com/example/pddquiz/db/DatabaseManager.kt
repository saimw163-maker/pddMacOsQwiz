package com.example.pddquiz.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource

class DatabaseManager {
    private val dataSource: HikariDataSource

    init {
        val config = HikariConfig().apply {
            jdbcUrl = getEnvOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/pdd_bot")
            username = getEnvOrDefault("DB_USER", "postgres")
            password = getEnvOrDefault("DB_PASS", "")
            maximumPoolSize = 5
            minimumIdle = 1
            connectionTimeout = 5000
            idleTimeout = 600000
            maxLifetime = 1800000
        }
        dataSource = HikariDataSource(config)
    }

    fun close() {
        dataSource.close()
    }

    private fun getEnvOrDefault(key: String, default: String): String =
        System.getenv(key) ?: System.getProperty(key.lowercase()) ?: default

    fun createConnection(): java.sql.Connection = dataSource.connection
}
