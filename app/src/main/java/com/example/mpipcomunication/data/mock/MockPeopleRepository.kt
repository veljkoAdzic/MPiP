package com.example.mpipcomunication.data.mock

import com.example.mpipcomunication.ui.screens.auth.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Лице поврзано со најавениот корисник, во мок податоците. */
data class MockPerson(
    /** Различно за секој пар корисник и лице, бидејќи според него се бараат и пораките. */
    val id: String,
    val fullName: String,
    val role: UserRole,
    /** Текст на копчето за повик, бидејќи „ја/го“ зависи од лицето. */
    val callLabel: String,
)

/**
 * Привремени листи на поврзани луѓе во меморија, по една за секој корисник. Подоцна ќе доаѓаат од серверот и од Room.
 * Промените се губат кога апликацијата ќе се затвори.
 */
object MockPeopleRepository {

    /** Мок код што го гледа постарото лице на „Поврзете се“. Вистинскиот ќе го дава серверот. */
    const val ELDER_CODE = "482719"

    private val elderPeople = listOf(
        MockPerson("1", "Ана Петрова", UserRole.Caregiver, "Повикај ја Ана"),
        MockPerson("2", "Д-р Елена Костова", UserRole.Doctor, "Повикај ја Елена"),
        MockPerson("3", "Иван Илиев", UserRole.Caregiver, "Повикај го Иван"),
        // Со Марија сè уште нема пораки, за да се види и таков ред во „Пораки“.
        MockPerson("4", "Марија Николова", UserRole.Caregiver, "Повикај ја Марија"),
    )

    private val caregiverPeople = listOf(
        MockPerson("c1", "Марија Илиева", UserRole.Elder, "Повикај ја Марија"),
        MockPerson("c2", "Петар Стојанов", UserRole.Elder, "Повикај го Петар"),
        MockPerson("c3", "Д-р Елена Костова", UserRole.Doctor, "Повикај ја Елена"),
    )

    private val doctorPeople = listOf(
        MockPerson("d1", "Стојан Ристов", UserRole.Elder, "Повикај го Стојан"),
        MockPerson("d2", "Марија Илиева", UserRole.Elder, "Повикај ја Марија"),
        MockPerson("d3", "Ана Петрова", UserRole.Caregiver, "Повикај ја Ана"),
    )

    /** Листите на корисниците што моментално не се најавени, според е-пошта. */
    private val savedPeople = mutableMapOf<String, List<MockPerson>>()
    private var ownerEmail = ""

    private val _people = MutableStateFlow(elderPeople)

    /** Луѓето на најавениот корисник. Секој ViewModel што ја следи листата веднаш ја добива промената. */
    val people: StateFlow<List<MockPerson>> = _people.asStateFlow()

    /** Ја отвора листата на корисникот. Се повикува при најава и по регистрација. */
    fun openFor(user: MockUser) {
        savedPeople[ownerEmail] = _people.value
        ownerEmail = user.email
        _people.value = savedPeople[user.email] ?: when {
            user.role == UserRole.Elder -> elderPeople
            user.email == "ana@blizu.mk" -> caregiverPeople
            user.email == "marko@blizu.mk" -> doctorPeople
            else -> emptyList() // нов негувател или лекар сè уште нема внесено код
        }
    }

    fun remove(id: String) {
        _people.update { list -> list.filterNot { it.id == id } }
    }

    /**
     * Го поврзува најавениот негувател или лекар со лицето што го дало кодот.
     * Враќа порака за грешка, или null ако поврзувањето успеа.
     */
    fun connect(code: String): String? {
        if (code != ELDER_CODE) return "Кодот не е точен. Проверете го со лицето."
        val elder = MockPerson("$ownerEmail-mara", "Мара Петровска", UserRole.Elder, "Повикај ја Мара")
        if (_people.value.any { it.id == elder.id }) return "Веќе сте поврзани со ${elder.fullName}."
        _people.update { it + elder }
        return null
    }
}
