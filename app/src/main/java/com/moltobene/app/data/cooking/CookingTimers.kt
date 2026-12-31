package com.moltobene.app.data.cooking

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Ein Timer beim Kochen. [endsAt] ist die Zeit der gleichmäßig laufenden Uhr des Geräts (Millisekunden seit dem
 * Einschalten); eine geänderte Uhrzeit verschiebt ihn nicht.
 */
data class CookingTimer(
    val id: Long,
    val recipeId: String,
    val recipeTitle: String,
    /** Nummer des Schritts, ab 1. */
    val step: Int,
    val seconds: Int,
    val endsAt: Long,
    val finished: Boolean = false,
) {
    /** Restzeit in Sekunden, aufgerundet: „0:01“ steht bis zum Schluss, „0:00“ nie zu früh. */
    fun remainingSeconds(now: Long): Int = ((endsAt - now).coerceAtLeast(0) + 999).div(1000).toInt()

    companion object {
        /** „12:05“ oder „1:05:09“. */
        fun clock(seconds: Int): String {
            val hours = seconds / 3600
            val minutes = seconds % 3600 / 60
            val rest = (seconds % 60).toString().padStart(2, '0')
            return if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$rest" else "$minutes:$rest"
        }
    }
}

/** Der Ton, wenn ein Timer abgelaufen ist; im Rundgang stumm. */
interface TimerAlarm {
    fun start()
    fun stop()
}

/**
 * Timer beim Kochen: laufen weiter, wenn die Rezeptansicht verlassen wird, solange die App geöffnet ist. Ohne
 * Berechtigung, ohne Hintergrunddienst und ohne Wecker von Android; die Oberfläche sagt das ehrlich dazu. Nach dem
 * Beenden der App sind sie weg.
 */
class CookingTimers(
    private val scope: CoroutineScope,
    private val clock: () -> Long,
    private val alarm: () -> TimerAlarm,
) {
    private val state = MutableStateFlow<List<CookingTimer>>(emptyList())
    val timers: StateFlow<List<CookingTimer>> = state.asStateFlow()

    private var nextId = 1L
    private var waiting: Job? = null

    /** Zeit der Uhr, nach der die Timer laufen. */
    fun now(): Long = clock()

    /** Startet einen Timer; derselbe (gleiches Rezept, gleicher Schritt, gleiche Dauer) läuft nur einmal. */
    @Synchronized
    fun start(recipeId: String, recipeTitle: String, step: Int, seconds: Int) {
        val running = state.value
        if (seconds <= 0 || running.size >= MAX_TIMERS) return
        if (running.any { it.recipeId == recipeId && it.step == step && it.seconds == seconds && !it.finished }) return
        val timer = CookingTimer(nextId++, recipeId, recipeTitle, step, seconds, endsAt = clock() + seconds * 1000L)
        state.update { it + timer }
        schedule()
    }

    /** Beendet einen Timer, laufend oder abgelaufen; der Ton hört auf, wenn kein abgelaufener übrig ist. */
    @Synchronized
    fun stop(id: Long) {
        state.update { list -> list.filterNot { it.id == id } }
        if (state.value.none { it.finished }) alarm().stop()
        schedule()
    }

    /** Ob dieser Timer abgelaufen ist und noch gemeldet wird. */
    fun isFinished(id: Long): Boolean = state.value.any { it.id == id && it.finished }

    /** Verlängert einen laufenden Timer; ein abgelaufener läuft ab jetzt weiter. */
    @Synchronized
    fun extend(id: Long, seconds: Int) {
        val now = clock()
        state.update { list -> list.map { if (it.id == id) it.copy(endsAt = maxOf(it.endsAt, now) + seconds * 1000L, finished = false) else it } }
        if (state.value.none { it.finished }) alarm().stop()
        schedule()
    }

    /** Wartet bis zum nächsten Ablauf; die Uhr wird danach neu gelesen, auch wenn das Gerät geschlafen hat. */
    private fun schedule() {
        waiting?.cancel()
        val next = state.value.filterNot { it.finished }.minOfOrNull { it.endsAt } ?: return
        waiting = scope.launch {
            delay((next - clock()).coerceAtLeast(0))
            expire()
        }
    }

    @Synchronized
    private fun expire() {
        val before = state.value
        val after = expired(before, clock())
        if (after != before) {
            state.value = after
            alarm().start()
        }
        schedule()
    }

    companion object {
        const val MAX_TIMERS = 6

        /** Markiert alle Timer als abgelaufen, deren Zeit um ist. */
        internal fun expired(timers: List<CookingTimer>, now: Long): List<CookingTimer> =
            timers.map { if (!it.finished && it.endsAt <= now) it.copy(finished = true) else it }
    }
}
