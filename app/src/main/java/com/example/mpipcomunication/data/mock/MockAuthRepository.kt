package com.example.mpipcomunication.data.mock

import com.example.mpipcomunication.ui.screens.auth.UserRole

/** Корисник во мок податоците. */
data class MockUser(
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String,
    val role: UserRole,
)

/**
 * Привремена „база“ на корисници во меморија, само за проба на екраните.
 * Ќе се замени со вистинско HTTP вмрежување и Room во следните чекори.
 * Податоците се губат кога апликацијата ќе се затвори.
 */
@Deprecated("Use AuthRepository instead")
object MockAuthRepository {

    private val users = mutableListOf(
        MockUser("Мара Петровска", "mara@blizu.mk", "070111222", "1234", UserRole.Elder),
        MockUser("Ана Негувател", "ana@blizu.mk", "070333444", "1234", UserRole.Caregiver),
        MockUser("Д-р Марко Лекар", "marko@blizu.mk", "070555666", "1234", UserRole.Doctor),
    )

    /** Враќа корисник ако е-поштата и лозинката се точни, инаку null. */
    fun login(email: String, password: String): MockUser? =
        users.firstOrNull { it.email.equals(email.trim(), ignoreCase = true) && it.password == password }

    /** Враќа порака за грешка, или null ако регистрацијата успеа. */
    fun register(user: MockUser): String? {
        if (users.any { it.email.equals(user.email.trim(), ignoreCase = true) }) {
            return "Веќе постои сметка со оваа е-пошта."
        }
        users += user.copy(email = user.email.trim())
        return null
    }
}
