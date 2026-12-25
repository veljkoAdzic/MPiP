package com.example.mpipcomunication.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.data.mock.MockAuthRepository
import com.example.mpipcomunication.data.mock.MockMessage
import com.example.mpipcomunication.data.mock.MockMessagesRepository
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import com.example.mpipcomunication.data.mock.MockPerson
import com.example.mpipcomunication.data.mock.MockUser
import com.example.mpipcomunication.ui.screens.messages.conversationsOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Почетен екран на негувателот и лекарот: кој е најавен и неговите разговори. */
class CareHomeViewModel : ViewModel() {

    val state: StateFlow<CareHomeUiState> =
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
}

private fun buildState(user: MockUser?, people: List<MockPerson>, messages: List<MockMessage>) =
    CareHomeUiState(
        fullName = user?.fullName.orEmpty(),
        role = user?.role?.label.orEmpty(),
        conversations = conversationsOf(people, messages),
    )
