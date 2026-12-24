package com.example.mpipcomunication.call.demo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CallDemoViewModelTest {
    private val viewModel by lazy { CallDemoViewModel() }
    private val screen get() = viewModel.state.value.screen

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun videoTogglesBackToVoice() {
        viewModel.open(DemoScreen.Voice)
        viewModel.toggleVideo()
        assertEquals(DemoScreen.Video, screen)
        viewModel.toggleVideo()
        assertEquals(DemoScreen.Voice, screen)
        viewModel.hangUp()
        assertEquals(DemoScreen.Ended, screen)
    }

    @Test
    fun answeringOpensVoiceCall() {
        viewModel.open(DemoScreen.Incoming)
        viewModel.answer()
        assertEquals(DemoScreen.Voice, screen)
        viewModel.hangUp()
    }
}
