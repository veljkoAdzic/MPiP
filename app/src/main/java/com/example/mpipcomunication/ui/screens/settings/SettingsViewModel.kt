package com.example.mpipcomunication.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.data.mock.MockAuthRepository
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import com.example.mpipcomunication.data.mock.MockPerson
import com.example.mpipcomunication.data.mock.MockUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Ја составува состојбата на „Поставки“ од најавеното лице, „Мои луѓе“ и дозволите на телефонот. */
class SettingsViewModel : ViewModel() {

    private val permissions = MutableStateFlow(PermissionStatus())
    private val isLogoutAsked = MutableStateFlow(false)

    val state: StateFlow<SettingsUiState> =
        combine(MockAuthRepository.currentUser, MockPeopleRepository.people, permissions, isLogoutAsked, ::buildState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = buildState(
                    MockAuthRepository.currentUser.value,
                    MockPeopleRepository.people.value,
                    permissions.value,
                    isLogoutAsked.value,
                ),
            )

    /** Се повикува секогаш кога екранот станува активен, бидејќи дозволите се менуваат надвор од апликацијата. */
    fun onPermissionsChecked(status: PermissionStatus) {
        permissions.value = status
    }

    fun onLogoutClick() {
        isLogoutAsked.value = true
    }

    fun onLogoutConfirm() {
        isLogoutAsked.value = false
        MockAuthRepository.logout()
    }

    fun onLogoutDismiss() {
        isLogoutAsked.value = false
    }
}

private fun buildState(
    user: MockUser?,
    people: List<MockPerson>,
    permissions: PermissionStatus,
    isLogoutAsked: Boolean,
) =
    SettingsUiState(
        fullName = user?.fullName.orEmpty(),
        phone = formatPhone(user?.phone.orEmpty()),
        peopleCount = people.size,
        permissions = permissions,
        isLogoutAsked = isLogoutAsked,
    )

/** „070111222“ → „070 111 222“. Друг облик на број останува како што е внесен. */
private fun formatPhone(phone: String): String {
    val trimmed = phone.trim()
    return if (trimmed.length == 9 && trimmed.all { it.isDigit() }) trimmed.chunked(3).joinToString(" ") else trimmed
}
