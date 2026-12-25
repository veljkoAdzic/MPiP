package com.example.mpipcomunication.ui.screens.connect

import androidx.lifecycle.ViewModel
import com.example.mpipcomunication.data.mock.MockPeopleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Ја чува состојбата на екранот „Поврзете се“. */
class ConnectCodeViewModel : ViewModel() {

    // Мок код: вистинскиот код и времето ќе доаѓаат од серверот.
    private val _state = MutableStateFlow(ConnectCodeUiState(code = MockPeopleRepository.ELDER_CODE, minutesLeft = 10))
    val state: StateFlow<ConnectCodeUiState> = _state.asStateFlow()
}
