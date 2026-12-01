package com.morion.dashboard.core.common

/**
 * Параметры подключения к БД.
 * По умолчанию — значения из Options.py оригинала.
 * На Android подключение идёт через VPN к MES1 / SQL-серверу.
 */
data class DbConfig(
    val host: String = "MES1",
    val port: Int = 3306,
    val database: String = "coordinator",
    val user: String = "xampp",
    val password: String = "43FPa!29S8HQeAW",
    val useSsl: Boolean = false,
) {
    fun jdbcUrl(): String {
        val ssl = if (useSsl) "true" else "false"
        return "jdbc:mysql://$host:$port/$database" +
            "?useSSL=$ssl" +
            "&allowPublicKeyRetrieval=true" +
            "&serverTimezone=UTC" +
            "&characterEncoding=utf8" +
            "&useUnicode=true"
    }
}
