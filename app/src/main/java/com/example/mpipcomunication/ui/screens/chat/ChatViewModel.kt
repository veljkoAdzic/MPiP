package com.example.mpipcomunication.ui.screens.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpipcomunication.data.mock.MockAuthRepository
import com.example.mpipcomunication.data.mock.MockMessage
import com.example.mpipcomunication.data.mock.MockMessagesRepository
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import com.example.mpipcomunication.data.mock.MockPerson
import com.example.mpipcomunication.data.network.NetworkMonitor
import com.example.mpipcomunication.ui.screens.auth.UserRole
import com.example.mpipcomunication.ui.screens.messages.isSameDay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Брзите одговори се за постарото лице, за да не мора да пишува. */
internal val ElderQuickReplies = listOf("Добро сум", "Јави ми се")

/** Разговор со едно лице. Ги спојува пораките со состојбата на интернетот. */
class ChatViewModel(
    private val personId: String,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val isOnline: StateFlow<Boolean> =
        networkMonitor.isOnline.stateIn(viewModelScope, SharingStarted.Eagerly, networkMonitor.isOnlineNow())

    val state: StateFlow<ChatUiState> =
        combine(MockPeopleRepository.people, MockMessagesRepository.messages, isOnline) { people, messages, online ->
            buildState(personId, people, messages, online)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = buildState(
                personId,
                MockPeopleRepository.people.value,
                MockMessagesRepository.messages.value,
                isOnline.value,
            ),
        )

    /** Текстот во полето. Не е во [state], за буквите да не доцнат додека се пишува. */
    var draft by mutableStateOf("")
        private set

    init {
        // Штом интернетот ќе се врати, пораките што чекале се испраќаат сами.
        viewModelScope.launch {
            isOnline.collect { online -> if (online) MockMessagesRepository.sendWaiting() }
        }
    }

    /** Кога разговорот е отворен, добиените пораки стануваат прочитани. */
    fun onOpened() = MockMessagesRepository.markRead(personId)

    fun onDraftChange(text: String) {
        draft = text
    }

    fun onSendClick() {
        send(draft)
        draft = ""
    }

    /** „Добро сум“ и „Јави ми се“ се испраќаат веднаш, а напишаното во полето останува. */
    fun onQuickReplyClick(text: String) = send(text)

    private fun send(text: String) {
        if (text.isBlank()) return
        MockMessagesRepository.add(personId, text.trim(), isSent = isOnline.value)
    }
}

private fun buildState(
    personId: String,
    people: List<MockPerson>,
    messages: List<MockMessage>,
    isOnline: Boolean,
): ChatUiState {
    val now = Date()
    val person = people.firstOrNull { it.id == personId }
    val chat = messages.filter { it.personId == personId }.sortedBy { it.sentAt }
    return ChatUiState(
        fullName = person?.fullName.orEmpty(),
        role = person?.role?.label.orEmpty(),
        callLabel = person?.callLabel.orEmpty(),
        isOnline = isOnline,
        quickReplies = if (MockAuthRepository.currentUser.value?.role == UserRole.Elder) ElderQuickReplies else emptyList(),
        messages = chat.mapIndexed { index, message ->
            val previous = chat.getOrNull(index - 1)
            ChatMessageItem(
                id = message.id,
                text = message.text,
                fromMe = message.fromMe,
                time = SimpleDateFormat("HH:mm", Locale.forLanguageTag("mk")).format(message.sentAt),
                isSent = message.isSent,
                // Денот се пишува само над првата порака од тој ден.
                dayLabel = if (previous == null || !isSameDay(previous.sentAt, message.sentAt)) {
                    dayLabel(message.sentAt, now)
                } else {
                    null
                },
            )
        },
    )
}

/** „Денес“, „Вчера“, или датум како „12 декември“. */
private fun dayLabel(day: Date, now: Date): String {
    val yesterday = Calendar.getInstance().apply { time = now; add(Calendar.DAY_OF_YEAR, -1) }.time
    return when {
        isSameDay(day, now) -> "Денес"
        isSameDay(day, yesterday) -> "Вчера"
        else -> SimpleDateFormat("d MMMM", Locale.forLanguageTag("mk")).format(day)
    }
}
