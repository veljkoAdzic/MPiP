package com.example.mpipcomunication.data.mock

import com.example.mpipcomunication.ui.screens.auth.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

    private val _currentUser = MutableStateFlow<MockUser?>(null)

    /** Најавениот корисник, или null пред најава. */
    val currentUser: StateFlow<MockUser?> = _currentUser.asStateFlow()

    /** Враќа корисник ако е-поштата и лозинката се точни, инаку null. */
    fun login(email: String, password: String): MockUser? =
        users.firstOrNull { it.email.equals(email.trim(), ignoreCase = true) && it.password == password }
            ?.also(::setCurrentUser)

    fun logout() {
        _currentUser.value = null
    }

    /** Враќа порака за грешка, или null ако регистрацијата успеа. */
    fun register(user: MockUser): String? {
        if (users.any { it.email.equals(user.email.trim(), ignoreCase = true) }) {
            return "Веќе постои сметка со оваа е-пошта."
        }
        val saved = user.copy(email = user.email.trim())
        users += saved
        setCurrentUser(saved) // по регистрација корисникот е веднаш најавен
        return null
    }

    private fun setCurrentUser(user: MockUser) {
        MockPeopleRepository.openFor(user) // секој корисник има своја листа на луѓе
        _currentUser.value = user
    }
}
