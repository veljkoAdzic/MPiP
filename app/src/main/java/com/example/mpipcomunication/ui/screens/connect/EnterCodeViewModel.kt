package com.example.mpipcomunication.ui.screens.connect

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Го проверува внесениот код и го поврзува негувателот или лекарот со лицето. */
class EnterCodeViewModel : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)

    /** Порака под полето, или null ако нема грешка. */
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /** Само цифрите, без празното место. Не е StateFlow, за цифрите да не доцнат додека се пишува. */
    var code by mutableStateOf("")
        private set

    /** Прифаќа и залепен код со празно место, на пр. „482 719“. */
    fun onCodeChange(text: String) {
        code = text.filter { it in '0'..'9' }.take(CODE_LENGTH)
        _errorMessage.value = null
    }

    /** Враќа true ако поврзувањето успеа, па екранот може да се затвори. */
    fun onConnectClick(): Boolean {
        val error = if (code.length < CODE_LENGTH) {
            "Внесете ги сите 6 цифри."
        } else {
            MockPeopleRepository.connect(code)
        }
        if (error != null) {
            _errorMessage.value = error
            return false
        }
        clear()
        return true
    }

    /** При затворање на екранот, за следниот пат полето да е празно. */
    fun clear() {
        code = ""
        _errorMessage.value = null
    }
}
