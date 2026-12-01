package com.morion.dashboard.core.database

import com.morion.dashboard.core.common.AppResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Протоколы — прямые SQL по Protocol_Manager.
 */
@Singleton
class ProtocolRepository @Inject constructor(
    private val sql: SqlExecutor,
) {
    suspend fun listProtocols(limit: Int = 300): AppResult<List<Map<String, Any?>>> {
        // Типичные таблицы протоколов; при необходимости скорректировать имена
        val q = """
            SELECT *
            FROM `protocols`
            ORDER BY `DateTime` DESC
            LIMIT $limit
        """.trimIndent()
        return sql.query(q)
    }

    suspend fun searchProtocols(
        query: String?,
        dateFrom: String? = null,
        dateTo: String? = null,
        limit: Int = 200,
    ): AppResult<List<Map<String, Any?>>> {
        val conditions = mutableListOf<String>()
        val params = mutableListOf<Any?>()
        if (!query.isNullOrBlank()) {
            conditions += "(`MSK` LIKE ? OR `SpecName` LIKE ? OR `ProtocolNum` LIKE ?)"
            params += "%$query%"
            params += "%$query%"
            params += "%$query%"
        }
        if (!dateFrom.isNullOrBlank()) {
            conditions += "`DateTime` >= ?"
            params += dateFrom
        }
        if (!dateTo.isNullOrBlank()) {
            conditions += "`DateTime` <= ?"
            params += dateTo
        }
        val where = if (conditions.isEmpty()) "" else "WHERE " + conditions.joinToString(" AND ")
        val q = """
            SELECT *
            FROM `protocols`
            $where
            ORDER BY `DateTime` DESC
            LIMIT $limit
        """.trimIndent()
        return sql.query(q, params)
    }

    suspend fun getProtocolById(id: String): AppResult<Map<String, Any?>?> {
        val q = "SELECT * FROM `protocols` WHERE `ID` = ? LIMIT 1"
        return sql.queryOne(q, listOf(id))
    }

    /** Паспорт / связанные данные протокола */
    suspend fun getPassport(msk: String): AppResult<List<Map<String, Any?>>> {
        val q = "SELECT * FROM `psidata` WHERE `MSK` = ? ORDER BY `DateTime` DESC LIMIT 50"
        return sql.query(q, listOf(msk))
    }
}
