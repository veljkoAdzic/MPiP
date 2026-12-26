package com.example.mpipcomunication.call.demo

import com.example.mpipcomunication.call.CallPeer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CallDemoViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val viewModel by lazy { CallDemoViewModel() }
    private val screen get() = viewModel.state.value.screen
    private val doctor = CallPeer("2", "Д-р Елена Костова", "Лекар")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun advance(millis: Long) {
        dispatcher.scheduler.advanceTimeBy(millis)
        dispatcher.scheduler.runCurrent()
    }

    @Test
    fun answeredCallCountsTimeAndTogglesVideo() {
        viewModel.start(doctor, microphoneAllowed = true)
        assertEquals(DemoScreen.Outgoing, screen)
        advance(4_000)
        assertEquals(DemoScreen.Voice, screen)
        advance(3_000)
        viewModel.toggleVideo()
        assertEquals(DemoScreen.Video, screen)
        viewModel.toggleVideo()
        assertEquals(DemoScreen.Voice, screen)
        viewModel.hangUp()
        assertEquals(DemoScreen.Ended, screen)
        assertEquals(doctor, viewModel.state.value.ended.peer)
        assertEquals(3L, viewModel.state.value.ended.durationSeconds)
    }

    @Test
    fun hangingUpBeforeAnswerEndsWithoutDuration() {
        viewModel.start(doctor, microphoneAllowed = true)
        advance(1_000)
        viewModel.hangUp()
        advance(10_000)
        assertEquals(DemoScreen.Ended, screen)
        assertNull(viewModel.state.value.ended.durationSeconds)
    }

    @Test
    fun waitsForMicrophonePermission() {
        viewModel.start(doctor, microphoneAllowed = false)
        assertEquals(DemoScreen.Permission, screen)
        viewModel.onMicrophoneAllowed()
        assertEquals(DemoScreen.Outgoing, screen)
        viewModel.hangUp()
    }
}
