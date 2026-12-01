package com.morion.dashboard.core.database

import com.morion.dashboard.core.common.AppResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Архив — прямые SQL по мотивам Archive_View/*.
 * Каскад: Тип резонатора → Спецификация → МСК → Дата → Measure_ID.
 */
@Singleton
class ArchiveRepository @Inject constructor(
    private val sql: SqlExecutor,
) {
    suspend fun getResonatorTypes(): AppResult<List<String>> {
        val q = "SELECT DISTINCT `Type` FROM `resonatortype` ORDER BY `Type`"
        return when (val r = sql.query(q)) {
            is AppResult.Success -> AppResult.Success(r.data.mapNotNull { it["Type"]?.toString() })
            is AppResult.Error -> r
            else -> AppResult.Error("Ошибка")
        }
    }

    suspend fun getSpecifications(typeRes: String? = null): AppResult<List<Map<String, Any?>>> {
        val q = if (typeRes.isNullOrBlank()) {
            "SELECT `Name`, `ID`, `NameR`, `Nominal`, `Profile` FROM `specification` ORDER BY `Name`"
        } else {
            "SELECT `Name`, `ID`, `NameR`, `Nominal`, `Profile` FROM `specification` WHERE `NameR` = ? ORDER BY `Name`"
        }
        return if (typeRes.isNullOrBlank()) sql.query(q) else sql.query(q, listOf(typeRes))
    }

    suspend fun getMskList(specName: String? = null): AppResult<List<Map<String, Any?>>> {
        // psidata / основная таблица замеров — упрощённый список МСК
        val q = if (specName.isNullOrBlank()) {
            """
            SELECT DISTINCT `MSK`, `SpecName`, `DateTime`
            FROM `psidata`
            ORDER BY `DateTime` DESC
            LIMIT 500
            """.trimIndent()
        } else {
            """
            SELECT DISTINCT `MSK`, `SpecName`, `DateTime`
            FROM `psidata`
            WHERE `SpecName` = ?
            ORDER BY `DateTime` DESC
            LIMIT 500
            """.trimIndent()
        }
        return if (specName.isNullOrBlank()) sql.query(q) else sql.query(q, listOf(specName))
    }

    suspend fun searchArchive(
        msk: String? = null,
        specName: String? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        limit: Int = 200,
    ): AppResult<List<Map<String, Any?>>> {
        val conditions = mutableListOf<String>()
        val params = mutableListOf<Any?>()

        if (!msk.isNullOrBlank()) {
            conditions += "`MSK` LIKE ?"
            params += "%$msk%"
        }
        if (!specName.isNullOrBlank()) {
            conditions += "`SpecName` = ?"
            params += specName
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
            FROM `psidata`
            $where
            ORDER BY `DateTime` DESC
            LIMIT $limit
        """.trimIndent()
        return sql.query(q, params)
    }

    suspend fun getMeasureById(measureId: String): AppResult<Map<String, Any?>?> {
        val q = "SELECT * FROM `psidata` WHERE `Measure_ID` = ? OR `ID` = ? LIMIT 1"
        return sql.queryOne(q, listOf(measureId, measureId))
    }

    suspend fun getSpcMap(): AppResult<List<Map<String, Any?>>> {
        val q = "SELECT * FROM `spc_map_table` ORDER BY `ID`"
        return sql.query(q)
    }

    suspend fun getPsiDataMap(): AppResult<List<Map<String, Any?>>> {
        val q = "SELECT * FROM `psidata_map_table`"
        return sql.query(q)
    }
}
