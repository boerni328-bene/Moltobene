package com.moltobene.app.data.cooking

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ton für abgelaufene Timer: kurze Doppeltöne in der Lautstärke des Weckers, höchstens [MAX_BEEPS] Mal. Die Töne erzeugt
 * Android selbst; es braucht keine Datei und keine Berechtigung.
 */
class ToneAlarm(private val scope: CoroutineScope) : TimerAlarm {
    private var job: Job? = null

    @Synchronized
    override fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            val tone = try {
                ToneGenerator(AudioManager.STREAM_ALARM, ToneGenerator.MAX_VOLUME)
            } catch (e: RuntimeException) {
                // Kein Tonausgang frei: Die Meldung auf dem Bildschirm bleibt.
                return@launch
            }
            try {
                repeat(MAX_BEEPS) {
                    tone.startTone(ToneGenerator.TONE_PROP_BEEP2, TONE_MILLIS)
                    delay(PAUSE_MILLIS)
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                tone.release()
            }
        }
    }

    @Synchronized
    override fun stop() {
        job?.cancel()
        job = null
    }

    private companion object {
        const val MAX_BEEPS = 90
        const val TONE_MILLIS = 500
        const val PAUSE_MILLIS = 1_000L
    }
}
