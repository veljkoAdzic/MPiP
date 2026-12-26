package com.example.mpipcomunication.ui.screens.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.data.mock.MockMessage
import com.example.mpipcomunication.data.mock.MockMessagesRepository
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import com.example.mpipcomunication.data.mock.MockPerson
import com.example.mpipcomunication.data.mock.unreadCount
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Date

/** Ја чува состојбата на „Пораки“ за постарото лице. */
class MessagesViewModel : ViewModel() {

    val state: StateFlow<MessagesUiState> =
        combine(MockPeopleRepository.people, MockMessagesRepository.messages, ::buildState)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = buildState(
                    MockPeopleRepository.people.value,
                    MockMessagesRepository.messages.value,
                ),
            )
}

private fun buildState(people: List<MockPerson>, messages: List<MockMessage>) =
    MessagesUiState(conversationsOf(people, messages))

/**
 * Составува листа со по еден разговор за секое поврзано лице, и кога сè уште нема пораки.
 * Ја користи и почетниот екран на негувателот и лекарот.
 */
internal fun conversationsOf(people: List<MockPerson>, messages: List<MockMessage>): List<ConversationItem> {
    val now = Date()
    val byPerson = messages.groupBy { it.personId }
    return people
        .map { person -> person to byPerson[person.id].orEmpty() }
        // Најновиот разговор е прв, а луѓето без пораки (null) се најдолу.
        .sortedByDescending { (_, chat) -> chat.maxOfOrNull { it.sentAt } }
        .map { (person, chat) ->
            val last = chat.maxByOrNull { it.sentAt }
            ConversationItem(
                personId = person.id,
                fullName = person.fullName,
                role = person.role.label,
                time = last?.let { conversationTime(it.sentAt, now) },
                lastMessage = last?.let { if (it.fromMe) "Вие: ${it.text}" else it.text },
                unreadCount = chat.unreadCount(),
            )
        }
}
