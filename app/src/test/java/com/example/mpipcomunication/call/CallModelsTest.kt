package com.example.mpipcomunication.call

import org.junit.Assert.assertEquals
import org.junit.Test

class CallModelsTest {
    @Test
    fun callTime() {
        assertEquals("00:00", formatCallTime(0))
        assertEquals("02:14", formatCallTime(134))
        assertEquals("1:02:05", formatCallTime(3725))
    }

    @Test
    fun callDuration() {
        assertEquals("Траеше 1 секунда", formatCallDuration(1))
        assertEquals("Траеше 40 секунди", formatCallDuration(40))
        assertEquals("Траеше 1 минута", formatCallDuration(60))
        assertEquals("Траеше 2 минути", formatCallDuration(134))
        assertEquals("Траеше 11 минути", formatCallDuration(11 * 60))
        assertEquals("Траеше 21 минута", formatCallDuration(21 * 60))
    }

    @Test
    fun peerNames() {
        val ana = CallPeer("1", "Ана Петрова", "Негувател")
        assertEquals("Ана", ana.firstName)
        assertEquals("АП", ana.initials)
        val elena = CallPeer("2", "Д-р Елена Костова", "Лекар")
        assertEquals("Елена", elena.firstName)
        assertEquals("ЕК", elena.initials)
    }
}
