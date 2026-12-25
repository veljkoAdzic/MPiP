package com.example.mpipcomunication.ui.screens.people

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import com.example.mpipcomunication.data.mock.MockPerson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Ја чува состојбата на „Мои луѓе“ и одлучува што се случува при отстранување. */
class PeopleViewModel : ViewModel() {

    // Лицето за кое е отворено прашањето „Да се отстрани?“, или null ако не е отворено.
    private val removingId = MutableStateFlow<String?>(null)

    val state: StateFlow<PeopleUiState> =
        combine(MockPeopleRepository.people, removingId, ::buildState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = buildState(MockPeopleRepository.people.value, null),
            )

    fun onRemoveClick(person: PersonItem) {
        removingId.value = person.id
    }

    fun onRemoveConfirm() {
        removingId.value?.let { MockPeopleRepository.remove(it) }
        removingId.value = null
    }

    fun onRemoveDismiss() {
        removingId.value = null
    }
}

private fun buildState(people: List<MockPerson>, removingId: String?): PeopleUiState {
    val items = people.map { PersonItem(it.id, it.fullName, it.role.label) }
    return PeopleUiState(people = items, personToRemove = items.firstOrNull { it.id == removingId })
}
