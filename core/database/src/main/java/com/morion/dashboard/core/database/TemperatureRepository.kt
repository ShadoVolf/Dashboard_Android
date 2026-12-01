package com.morion.dashboard.core.database

import com.morion.dashboard.core.common.AppResult
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Temperature_Measure — только загрузка/анализ данных (без живого измерения приборов).
 * SQL из Load_Data.py, Analyze_Data.py.
 */
@Singleton
class TemperatureRepository @Inject constructor(
    private val sql: SqlExecutor,
    private val specRepo: SpecificationRepository,
) {
    suspend fun getResonatorTypes() = specRepo.getResonatorTypes()

    suspend fun getSpecsByType(typeRes: String) = specRepo.getSpecsByType(typeRes)

    suspend fun getSpecData(spcName: String) = specRepo.getSpecByName(spcName)

    /** Список МСК / партий для температурных замеров */
    suspend fun getMeasureBatches(
        specName: String? = null,
        limit: Int = 200,
    ): AppResult<List<Map<String, Any?>>> {
        val conditions = mutableListOf<String>()
        val params = mutableListOf<Any?>()
        if (!specName.isNullOrBlank()) {
            conditions += "`SpecName` = ?"
            params += specName
        }
        val where = if (conditions.isEmpty()) "" else "WHERE " + conditions.joinToString(" AND ")
        val q = """
            SELECT DISTINCT `MSK`, `SpecName`, `DateTime`, `Measure_ID`
            FROM `psidata`
            $where
            ORDER BY `DateTime` DESC
            LIMIT $limit
        """.trimIndent()
        return sql.query(q, params)
    }

    /** Данные одного замера / серии для анализа */
    suspend fun getMeasureData(msk: String): AppResult<List<Map<String, Any?>>> {
        val q = """
            SELECT *
            FROM `psidata`
            WHERE `MSK` = ?
            ORDER BY `DateTime`
        """.trimIndent()
        return sql.query(q, listOf(msk))
    }

    suspend fun getMeasureById(measureId: String): AppResult<List<Map<String, Any?>>> {
        val q = """
            SELECT *
            FROM `psidata`
            WHERE `Measure_ID` = ? OR `ID` = ?
            ORDER BY `DateTime`
        """.trimIndent()
        return sql.query(q, listOf(measureId, measureId))
    }

    /** Номинал + тип по номенклатуре (из Load_Data.get_resonator_spc_type_nominal) */
    suspend fun getNominalAndType(spcName: String): AppResult<Pair<String, String>> {
        return when (val nom = specRepo.getNomenclatureRk(spcName)) {
            is AppResult.Success -> {
                val row = nom.data ?: return AppResult.Error("Номенклатура не найдена")
                val freq = (row["частота"] as? Number)?.toDouble() ?: 0.0
                val harm = (row["Гармоника"] as? Number)?.toInt() ?: 1
                val rkId = row["РКНомер"]?.toString().orEmpty()
                val nominal = if (harm > 1) {
                    String.format("%.6fM", freq / 1000.0)
                } else {
                    String.format("%.6fK", freq)
                }
                when (val typeRes = sql.queryOne(
                    "SELECT `ID`, `Name` FROM `resonatortype_rq` WHERE `ID` = ?",
                    listOf(rkId),
                )) {
                    is AppResult.Success -> {
                        val typeName = typeRes.data?.get("Name")?.toString() ?: ""
                        AppResult.Success(nominal to typeName)
                    }
                    is AppResult.Error -> AppResult.Success(nominal to "")
                    else -> AppResult.Success(nominal to "")
                }
            }
            is AppResult.Error -> nom
            else -> AppResult.Error("Ошибка")
        }
    }
}
