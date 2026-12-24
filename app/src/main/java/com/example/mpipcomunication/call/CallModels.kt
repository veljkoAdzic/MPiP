package com.example.mpipcomunication.call

import org.webrtc.VideoTrack

/** Соговорникот. Името и улогата доаѓаат од `users/{id}`. */
data class CallPeer(val id: String, val name: String, val role: String) {
    private val nameParts: List<String>
        get() = name.split(' ').filter { it.isNotBlank() && !it.equals("Д-р", ignoreCase = true) }

    /** „Ана Петрова“ → „Ана“, „Д-р Елена Костова“ → „Елена“. */
    val firstName: String get() = nameParts.firstOrNull() ?: name

    /** „Ана Петрова“ → „АП“. */
    val initials: String get() = nameParts.take(2).joinToString("") { it.take(1).uppercase() }
}

enum class EndReason { HungUp, Declined, Busy, NoAnswer, ConnectionLost, Failed }

sealed interface CallState {
    data object Idle : CallState

    data class Outgoing(val peer: CallPeer) : CallState

    data class Incoming(val peer: CallPeer) : CallState

    data class Active(
        val peer: CallPeer,
        /** SystemClock.elapsedRealtime() кога се воспоставила врската; null додека се поврзува. */
        val connectedAt: Long? = null,
        val reconnecting: Boolean = false,
        val micOn: Boolean = true,
        val speakerOn: Boolean = false,
        val localVideo: VideoTrack? = null,
        val remoteVideo: VideoTrack? = null,
    ) : CallState

    /** [durationSeconds] е null ако врската никогаш не се воспоставила. */
    data class Ended(
        val peer: CallPeer,
        val reason: EndReason,
        val durationSeconds: Long?,
    ) : CallState
}

/** 134 → „02:14“, 3725 → „1:02:05“. */
fun formatCallTime(seconds: Long): String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600 / 60).toString().padStart(2, '0')
    val rest = (seconds % 60).toString().padStart(2, '0')
    return if (hours > 0) "$hours:$minutes:$rest" else "$minutes:$rest"
}

/** „Траеше 2 минути“, „Траеше 1 минута“, „Траеше 40 секунди“. */
fun formatCallDuration(seconds: Long): String {
    fun isSingular(n: Long) = n % 10 == 1L && n % 100 != 11L
    if (seconds < 60) return "Траеше $seconds ${if (isSingular(seconds)) "секунда" else "секунди"}"
    val minutes = seconds / 60
    return "Траеше $minutes ${if (isSingular(minutes)) "минута" else "минути"}"
}
