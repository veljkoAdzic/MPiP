package com.example.mpipcomunication.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.data.mock.MockAuthRepository
import com.example.mpipcomunication.data.mock.MockMessage
import com.example.mpipcomunication.data.mock.MockMessagesRepository
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import com.example.mpipcomunication.data.mock.MockPerson
import com.example.mpipcomunication.data.mock.MockUser
import com.example.mpipcomunication.data.mock.unreadCount
import com.example.mpipcomunication.ui.screens.auth.UserRole
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Date

/** Ја составува состојбата на почетниот екран од најавеното лице, листата „Мои луѓе“ и пораките. */
class ElderHomeViewModel : ViewModel() {

    // Кога ќе се смени корисникот, листата или некоја порака, состојбата се пресметува одново.
    val state: StateFlow<ElderHomeUiState> =
        combine(
            MockAuthRepository.currentUser,
            MockPeopleRepository.people,
            MockMessagesRepository.messages,
            ::buildState,
        )
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = buildState(
                    MockAuthRepository.currentUser.value,
                    MockPeopleRepository.people.value,
                    MockMessagesRepository.messages.value,
                ),
            )

    /** Лицето на картичката „Повикај ја …“. */
    fun caregiver(): MockPerson? = MockPeopleRepository.people.value.firstWithRole(UserRole.Caregiver)

    /** Лицето за „Повикај лекар“: првиот лекар од „Мои луѓе“, или null ако нема поврзан лекар. */
    fun doctor(): MockPerson? = MockPeopleRepository.people.value.firstWithRole(UserRole.Doctor)
}

private fun List<MockPerson>.firstWithRole(role: UserRole) = firstOrNull { it.role == role }

private fun buildState(
    user: MockUser?,
    people: List<MockPerson>,
    messages: List<MockMessage>,
): ElderHomeUiState {
    val now = Date()
    val peopleIds = people.map { it.id }.toSet()
    return ElderHomeUiState(
        greeting = greetingFor(user?.fullName.orEmpty().trim().substringBefore(' '), now),
        date = homeDate(now),
        // Првиот негувател од „Мои луѓе“.
        caregiver = people.firstWithRole(UserRole.Caregiver)
            ?.let { HomeCaregiver(it.fullName, it.role.label, it.callLabel) },
        // Само од луѓе што се сè уште поврзани, исто како на екранот „Пораки“.
        unreadMessages = messages.filter { it.personId in peopleIds }.unreadCount(),
    )
}
