package com.morion.dashboard.core.database

import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.common.DbConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.sql.Statement
import java.util.Properties
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Прямое выполнение SQL через JDBC (MySQL Connector/J).
 * Запросы остаются строками, как в оригинальном Python-коде.
 * Подключение — через VPN к корпоративному серверу.
 */
@Singleton
class SqlExecutor @Inject constructor(
    private val configProvider: DbConfigProvider,
) {
    init {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver")
        } catch (e: ClassNotFoundException) {
            // Driver may be loaded by service loader
        }
    }

    private fun openConnection(): Connection {
        val cfg = configProvider.current()
        val props = Properties().apply {
            setProperty("user", cfg.user)
            setProperty("password", cfg.password)
            setProperty("connectTimeout", "15000")
            setProperty("socketTimeout", "60000")
        }
        return DriverManager.getConnection(cfg.jdbcUrl(), props)
    }

    suspend fun <T> withConnection(block: (Connection) -> T): AppResult<T> =
        withContext(Dispatchers.IO) {
            try {
                openConnection().use { conn ->
                    AppResult.Success(block(conn))
                }
            } catch (e: Exception) {
                AppResult.Error(
                    message = e.message ?: "Ошибка подключения к БД",
                    cause = e,
                )
            }
        }

    /**
     * SELECT → List<Map<String, Any?>>
     * Ключи — имена колонок как в БД.
     */
    suspend fun query(sql: String, params: List<Any?> = emptyList()): AppResult<List<Map<String, Any?>>> =
        withConnection { conn ->
            conn.prepareStatement(sql).use { ps ->
                params.forEachIndexed { i, v -> ps.setObject(i + 1, v) }
                ps.executeQuery().use { rs -> rs.toMaps() }
            }
        }

    /**
     * SELECT одной строки или null.
     */
    suspend fun queryOne(sql: String, params: List<Any?> = emptyList()): AppResult<Map<String, Any?>?> =
        withConnection { conn ->
            conn.prepareStatement(sql).use { ps ->
                params.forEachIndexed { i, v -> ps.setObject(i + 1, v) }
                ps.executeQuery().use { rs ->
                    if (rs.next()) rs.currentRowToMap() else null
                }
            }
        }

    /**
     * INSERT / UPDATE / DELETE. Возвращает количество затронутых строк.
     */
    suspend fun execute(sql: String, params: List<Any?> = emptyList()): AppResult<Int> =
        withConnection { conn ->
            conn.prepareStatement(sql).use { ps ->
                params.forEachIndexed { i, v -> ps.setObject(i + 1, v) }
                ps.executeUpdate()
            }
        }

    /**
     * Выполнить несколько statements в одной транзакции.
     */
    suspend fun executeInTransaction(block: (Connection) -> Unit): AppResult<Unit> =
        withConnection { conn ->
            val prev = conn.autoCommit
            try {
                conn.autoCommit = false
                block(conn)
                conn.commit()
            } catch (e: Exception) {
                conn.rollback()
                throw e
            } finally {
                conn.autoCommit = prev
            }
        }

    /**
     * Сырой ResultSet → список карт (удобно для UI-таблиц).
     */
    fun ResultSet.toMaps(): List<Map<String, Any?>> {
        val meta = metaData
        val cols = (1..meta.columnCount).map { meta.getColumnLabel(it) }
        val rows = mutableListOf<Map<String, Any?>>()
        while (next()) {
            rows += cols.associateWith { getObject(it) }
        }
        return rows
    }

    fun ResultSet.currentRowToMap(): Map<String, Any?> {
        val meta = metaData
        val cols = (1..meta.columnCount).map { meta.getColumnLabel(it) }
        return cols.associateWith { getObject(it) }
    }
}

/**
 * Поставщик текущей конфигурации БД (можно менять из экрана настроек).
 */
@Singleton
class DbConfigProvider @Inject constructor() {
    @Volatile
    private var config: DbConfig = DbConfig()

    fun current(): DbConfig = config

    fun update(newConfig: DbConfig) {
        config = newConfig
    }
}
