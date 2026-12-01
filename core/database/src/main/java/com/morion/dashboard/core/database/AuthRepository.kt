package com.morion.dashboard.core.database

import com.morion.dashboard.core.common.AppResult
import com.morion.dashboard.core.common.SessionHolder
import com.morion.dashboard.core.common.UserSession
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Авторизация — прямые SQL как в Authorization/Login.py
 */
@Singleton
class AuthRepository @Inject constructor(
    private val sql: SqlExecutor,
) {
    // SELECT Name, Password, Access, Fname, PName, NName, BarCodeData, eKey, Role, Допуск
    // FROM `пользователи`
    private val usersSql = """
        SELECT `Name`, `Password`, `Access`, `Fname`, `PName`, `NName`,
               `BarCodeData`, `eKey`, `Role`, `Допуск`
        FROM `пользователи`
    """.trimIndent()

    suspend fun loadUsers(): AppResult<List<Map<String, Any?>>> = sql.query(usersSql)

    suspend fun loginByPassword(login: String, password: String): AppResult<UserSession> {
        return when (val res = loadUsers()) {
            is AppResult.Success -> {
                val row = res.data.firstOrNull {
                    it["Name"]?.toString() == login && it["Password"]?.toString() == password
                }
                if (row != null) {
                    val session = row.toSession()
                    SessionHolder.set(session)
                    AppResult.Success(session)
                } else {
                    AppResult.Error("Неверный логин или пароль")
                }
            }
            is AppResult.Error -> res
            is AppResult.Loading -> AppResult.Error("Загрузка...")
        }
    }

    suspend fun loginByBarcode(barcode: String): AppResult<UserSession> {
        return when (val res = loadUsers()) {
            is AppResult.Success -> {
                val row = res.data.firstOrNull {
                    it["BarCodeData"]?.toString() == barcode
                }
                if (row != null) {
                    val session = row.toSession()
                    SessionHolder.set(session)
                    AppResult.Success(session)
                } else {
                    AppResult.Error("Идентификатор не найден")
                }
            }
            is AppResult.Error -> res
            is AppResult.Loading -> AppResult.Error("Загрузка...")
        }
    }

    suspend fun getLoginNames(): AppResult<List<String>> {
        return when (val res = loadUsers()) {
            is AppResult.Success -> AppResult.Success(
                res.data.mapNotNull { it["Name"]?.toString() }.sorted()
            )
            is AppResult.Error -> res
            is AppResult.Loading -> AppResult.Error("Загрузка...")
        }
    }

    private fun Map<String, Any?>.toSession() = UserSession(
        login = this["Name"]?.toString().orEmpty(),
        access = this["Допуск"]?.toString().orEmpty(),
        role = this["Role"]?.toString().orEmpty(),
        firstName = this["Fname"]?.toString().orEmpty(),
        patronymic = this["PName"]?.toString().orEmpty(),
        lastName = this["NName"]?.toString().orEmpty(),
    )
}
