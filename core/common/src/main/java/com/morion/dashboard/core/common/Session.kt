package com.morion.dashboard.core.common

/**
 * Текущая сессия пользователя (аналог LoginUser в оригинале).
 */
data class UserSession(
    val login: String = "",
    val access: String = "",
    val role: String = "",
    val firstName: String = "",
    val patronymic: String = "",
    val lastName: String = "",
) {
    val displayName: String
        get() = listOf(firstName, lastName, access)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { login }

    val isLoggedIn: Boolean get() = login.isNotBlank()
}

object SessionHolder {
    @Volatile
    var current: UserSession = UserSession()
        private set

    fun set(session: UserSession) {
        current = session
    }

    fun clear() {
        current = UserSession()
    }
}
