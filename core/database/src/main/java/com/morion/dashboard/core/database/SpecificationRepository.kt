package com.morion.dashboard.core.database

import com.morion.dashboard.core.common.AppResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Спецификации — прямые SQL из Temperature_Measure/Load_Data.py и SpecEditor.
 */
@Singleton
class SpecificationRepository @Inject constructor(
    private val sql: SqlExecutor,
) {
    suspend fun getResonatorTypes(): AppResult<List<String>> {
        val q = "SELECT `Type` FROM `resonatortype` ORDER BY `Type`"
        return when (val r = sql.query(q)) {
            is AppResult.Success -> AppResult.Success(r.data.mapNotNull { it["Type"]?.toString() })
            is AppResult.Error -> r
            else -> AppResult.Error("Ошибка")
        }
    }

    suspend fun getSpecsByType(typeRes: String): AppResult<List<Map<String, Any?>>> {
        val q = """
            SELECT `Name`, `ID`, `NameR`, `Nominal`, `Profile`, `LoadType`, `Loadvalue`, `Multy`
            FROM `specification`
            WHERE `NameR` = ?
            ORDER BY `Name`
        """.trimIndent()
        return sql.query(q, listOf(typeRes))
    }

    suspend fun getSpecByName(name: String): AppResult<Map<String, Any?>?> {
        val q = """
            SELECT `Name`, `ID`, `NameR`, `Nominal`, `Profile`, `LoadType`, `Loadvalue`, `Multy`
            FROM `specification`
            WHERE `Name` = ?
            LIMIT 1
        """.trimIndent()
        return sql.queryOne(q, listOf(name))
    }

    suspend fun getAllSpecs(): AppResult<List<Map<String, Any?>>> {
        val q = """
            SELECT `Name`, `ID`, `NameR`, `Nominal`, `Profile`, `LoadType`, `Loadvalue`, `Multy`
            FROM `specification`
            ORDER BY `Name`
        """.trimIndent()
        return sql.query(q)
    }

    suspend fun getNomenclatureLinks(spcId: Any): AppResult<List<Map<String, Any?>>> {
        val q = """
            SELECT * FROM `nomeklatura_rk_psi`
            WHERE `SpcID` = ?
            ORDER BY `SpcName`
        """.trimIndent()
        return sql.query(q, listOf(spcId))
    }

    suspend fun getNomenclatureRk(name: String): AppResult<Map<String, Any?>?> {
        val q = """
            SELECT `наименование`, `частота`, `РКНомер`, `Гармоника`
            FROM `nomeklatura_rk`
            WHERE `наименование` = ?
            LIMIT 1
        """.trimIndent()
        return sql.queryOne(q, listOf(name))
    }
}
