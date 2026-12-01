package com.morion.dashboard.core.database

import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.common.SessionHolder
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Температурные профили / интервалы.
 * SQL по PSI_Specification/Temperature_profile/Temp_profile_data.py
 */
@Singleton
class TempProfileRepository @Inject constructor(
    private val sql: SqlExecutor,
) {
    suspend fun ensureLogTables(): AppResult<Unit> {
        val ddlLog = """
            CREATE TABLE IF NOT EXISTS `temperatureprofile_log` (
              `ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
              `Action` VARCHAR(20) NOT NULL,
              `ProfileName` VARCHAR(255) NOT NULL,
              `Changes` MEDIUMTEXT,
              `UserLogin` VARCHAR(255),
              `DateTime` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              PRIMARY KEY (`ID`),
              KEY `idx_name` (`ProfileName`),
              KEY `idx_dt` (`DateTime`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """.trimIndent()
        val ddlTrash = """
            CREATE TABLE IF NOT EXISTS `temperatureprofile_trash` (
              `ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
              `ProfileName` VARCHAR(255) NOT NULL,
              `OriginalData` LONGTEXT NOT NULL,
              `DeletedBy` VARCHAR(255),
              `DeletedAt` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
              `RestoredAt` DATETIME NULL,
              `RestoredBy` VARCHAR(255),
              PRIMARY KEY (`ID`),
              KEY `idx_name` (`ProfileName`)
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
        """.trimIndent()
        return when (val r1 = sql.execute(ddlLog)) {
            is AppResult.Error -> r1
            else -> when (val r2 = sql.execute(ddlTrash)) {
                is AppResult.Error -> r2
                else -> AppResult.Success(Unit)
            }
        }
    }

    suspend fun getProfileNames(): AppResult<List<String>> {
        // Имя таблицы профилей — как в оригинале (temperatureprofile / temp_profiles)
        val q = "SELECT DISTINCT `Name` FROM `temperatureprofile` ORDER BY `Name`"
        return when (val r = sql.query(q)) {
            is AppResult.Success -> AppResult.Success(r.data.mapNotNull { it["Name"]?.toString() })
            is AppResult.Error -> {
                // fallback
                val q2 = "SELECT DISTINCT `ProfileName` FROM `temperatureprofile` ORDER BY `ProfileName`"
                when (val r2 = sql.query(q2)) {
                    is AppResult.Success -> AppResult.Success(
                        r2.data.mapNotNull { it["ProfileName"]?.toString() }
                    )
                    is AppResult.Error -> r2
                    else -> AppResult.Error("Ошибка")
                }
            }
            else -> AppResult.Error("Ошибка")
        }
    }

    suspend fun getProfile(name: String): AppResult<List<Map<String, Any?>>> {
        val q = "SELECT * FROM `temperatureprofile` WHERE `Name` = ? OR `ProfileName` = ? ORDER BY `ID`"
        return sql.query(q, listOf(name, name))
    }

    suspend fun logAction(action: String, profileName: String, changes: String) {
        ensureLogTables()
        val user = SessionHolder.current.login.ifBlank { "unknown" }
        sql.execute(
            """
            INSERT INTO `temperatureprofile_log`
              (`Action`, `ProfileName`, `Changes`, `UserLogin`)
            VALUES (?, ?, ?, ?)
            """.trimIndent(),
            listOf(action, profileName, changes, user),
        )
    }

    suspend fun getLog(profileName: String? = null, limit: Int = 100): AppResult<List<Map<String, Any?>>> {
        ensureLogTables()
        return if (profileName.isNullOrBlank()) {
            sql.query(
                "SELECT * FROM `temperatureprofile_log` ORDER BY `DateTime` DESC LIMIT $limit"
            )
        } else {
            sql.query(
                "SELECT * FROM `temperatureprofile_log` WHERE `ProfileName` = ? ORDER BY `DateTime` DESC LIMIT $limit",
                listOf(profileName),
            )
        }
    }
}
