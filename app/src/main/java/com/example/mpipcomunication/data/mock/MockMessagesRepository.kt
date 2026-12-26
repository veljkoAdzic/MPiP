package com.example.mpipcomunication.data.mock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.Date
import java.util.UUID

/** Една текстуална порака меѓу најавениот корисник и некој од неговите луѓе. */
data class MockMessage(
    val id: String,
    /** Со кого е разговорот: [MockPerson.id]. */
    val personId: String,
    val text: String,
    /** true ако ја напишал најавениот корисник, false ако ја добил. */
    val fromMe: Boolean,
    val sentAt: Date,
    val isRead: Boolean = true,
    /** false додека моја порака чека интернет. */
    val isSent: Boolean = true,
)

/**
 * Привремени пораки во меморија. Подоцна ќе доаѓаат од серверот и од Room.
 * Промените се губат кога апликацијата ќе се затвори.
 */
object MockMessagesRepository {

    // Пред 09:24 часот „денешните“ пораки би биле во иднина, па тогаш сите се поместуваат еден ден наназад.
    private val shiftDays: Int = Calendar.getInstance().let {
        if (it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) <= 9 * 60 + 24) 1 else 0
    }

    private val _messages = MutableStateFlow(
        listOf(
            MockMessage("1", "3", "Се слушаме во недела", fromMe = false, sentAt = at(daysAgo = 12, 18, 5)),
            MockMessage("2", "2", "Не заборавајте на контролата во петок.", fromMe = false, sentAt = at(daysAgo = 1, 16, 30)),
            MockMessage("3", "2", "Ви благодарам", fromMe = true, sentAt = at(daysAgo = 1, 16, 42)),
            MockMessage("7", "1", "Добро утро! Како спиевте?", fromMe = false, sentAt = at(daysAgo = 0, 9, 12)),
            MockMessage("4", "1", "Добро утро, Ана. Спиев убаво.", fromMe = true, sentAt = at(daysAgo = 0, 9, 14)),
            MockMessage("5", "1", "Одлично.", fromMe = false, sentAt = at(daysAgo = 0, 9, 19), isRead = false),
            MockMessage("6", "1", "Доаѓам во 11 часот.", fromMe = false, sentAt = at(daysAgo = 0, 9, 20), isRead = false),
            // Разговорите на негувателот (c1–c3).
            MockMessage("c1", "c1", "Добро утро, Марија. Како сте?", fromMe = true, sentAt = at(daysAgo = 0, 9, 10)),
            MockMessage("c2", "c1", "Ќе дојдеш ли денес?", fromMe = false, sentAt = at(daysAgo = 0, 9, 24), isRead = false),
            MockMessage("c3", "c2", "Кога ќе се видиме?", fromMe = false, sentAt = at(daysAgo = 0, 8, 32)),
            MockMessage("c4", "c2", "Се гледаме утре", fromMe = true, sentAt = at(daysAgo = 0, 8, 40)),
            MockMessage("c5", "c3", "Се гледаме на контрола", fromMe = false, sentAt = at(daysAgo = 1, 15, 10)),
            // Разговорите на лекарот (d1, d2). Со d3 сè уште нема пораки.
            MockMessage("d1", "d1", "Колкав ви е притисокот утрово?", fromMe = true, sentAt = at(daysAgo = 0, 8, 50)),
            MockMessage("d2", "d1", "Притисокот ми е 140 со 85.", fromMe = false, sentAt = at(daysAgo = 0, 9, 5), isRead = false),
            MockMessage("d3", "d2", "Кога да дојдам?", fromMe = false, sentAt = at(daysAgo = 1, 14, 20)),
            MockMessage("d4", "d2", "Се гледаме на контрола во петок.", fromMe = true, sentAt = at(daysAgo = 1, 14, 35)),
        ),
    )

    /** Сите пораки од сите разговори. */
    val messages: StateFlow<List<MockMessage>> = _messages.asStateFlow()

    /** Додава моја порака. Без интернет се зачувува со [isSent] = false и чека. */
    fun add(personId: String, text: String, isSent: Boolean) {
        _messages.update {
            it + MockMessage(UUID.randomUUID().toString(), personId, text, fromMe = true, sentAt = Date(), isSent = isSent)
        }
    }

    /** Ги „испраќа“ сите пораки што чекале интернет. */
    fun sendWaiting() {
        _messages.update { list -> list.map { if (it.isSent) it else it.copy(isSent = true) } }
    }

    fun markRead(personId: String) {
        _messages.update { list ->
            list.map { if (it.personId == personId && !it.isRead) it.copy(isRead = true) else it }
        }
    }

    private fun at(daysAgo: Int, hour: Int, minute: Int): Date = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -daysAgo - shiftDays)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.time
}

/** Непрочитани се само добиените пораки што сè уште не се отворени. */
fun List<MockMessage>.unreadCount(): Int = count { !it.fromMe && !it.isRead }
