package com.moltobene.app.ui.recipe

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.icu.text.MeasureFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moltobene.app.R
import com.moltobene.app.data.cooking.CookingTimer
import com.moltobene.app.data.cooking.CookingTimers
import com.moltobene.app.ui.schedule.strongBorder
import com.moltobene.app.ui.theme.Spacing
import java.util.Locale
import kotlinx.coroutines.delay

/** Dauer eines Timers mit den Abkürzungen der Sprache, z. B. „20 Min.“ oder „1 Std., 30 Min.“. */
internal fun formatTimer(seconds: Int, locale: Locale): String {
    val parts = listOf(seconds / 3600 to MeasureUnit.HOUR, seconds % 3600 / 60 to MeasureUnit.MINUTE, seconds % 60 to MeasureUnit.SECOND)
        .filter { it.first > 0 }
        .map { (count, unit) -> Measure(count, unit) }
    return MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.SHORT).formatMeasures(*parts.toTypedArray())
}

/** Restzeit eines Timers als „12:05“; nur wer sie zeigt, wird jede Sekunde neu gezeichnet. */
@Composable
private fun remainingTime(timer: CookingTimer, timers: CookingTimers): String {
    var remaining by remember(timer) { mutableStateOf(timer.remainingSeconds(timers.now())) }
    LaunchedEffect(timer) {
        while (remaining > 0) {
            delay(TICK_MILLIS)
            remaining = timer.remainingSeconds(timers.now())
        }
    }
    return CookingTimer.clock(remaining)
}

/**
 * Unter einem Schritt mit einer Zeitangabe: „Timer 20 Min.“ startet ihn, ein laufender zeigt die Restzeit und öffnet beim
 * Antippen [TimerDialog]. Dass er nur bei geöffneter App klingelt, steht dabei, solange einer läuft.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StepTimerButtons(
    durations: List<Int>,
    running: List<CookingTimer>,
    timers: CookingTimers,
    onStart: (seconds: Int) -> Unit,
    onOpen: (CookingTimer) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            durations.forEach { seconds ->
                val timer = running.firstOrNull { it.seconds == seconds }
                val modifier = Modifier.heightIn(min = 48.dp)
                val padding = PaddingValues(horizontal = Spacing.m, vertical = Spacing.s)
                if (timer == null) {
                    OutlinedButton(onClick = { onStart(seconds) }, border = strongBorder(), contentPadding = padding, modifier = modifier) {
                        Icon(painterResource(R.drawable.ic_timer), contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(Spacing.s))
                        Text(stringResource(R.string.timer_start, formatTimer(seconds, locale)))
                    }
                } else {
                    Button(onClick = { onOpen(timer) }, contentPadding = padding, modifier = modifier) {
                        Icon(painterResource(R.drawable.ic_timer), contentDescription = stringResource(R.string.timer_running), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(Spacing.s))
                        Text(remainingTime(timer, timers), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        if (running.isNotEmpty()) Text(stringResource(R.string.timer_hint), style = MaterialTheme.typography.bodySmall)
    }
}

/** Alle laufenden Timer in der Kochleiste: „Schritt 2 · 12:05“, bei einem anderen Rezept mit dessen Titel. */
@Composable
internal fun RunningTimers(running: List<CookingTimer>, recipeId: String, timers: CookingTimers, onOpen: (CookingTimer) -> Unit) {
    running.forEach { timer ->
        FilledTonalButton(
            onClick = { onOpen(timer) },
            contentPadding = PaddingValues(horizontal = Spacing.m, vertical = Spacing.xs),
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(painterResource(R.drawable.ic_timer), contentDescription = stringResource(R.string.timer_running), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Spacing.s))
            val name = if (timer.recipeId == recipeId) stringResource(R.string.timer_step, timer.step) else recipeName(timer)
            Text(
                stringResource(R.string.timer_name_and_time, name, remainingTime(timer, timers)),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Ein laufender Timer zum Ändern oder ein abgelaufener: Rezept, Schritt, Restzeit, „+1 Min.“ und „Beenden“. */
@Composable
internal fun TimerDialog(timer: CookingTimer, timers: CookingTimers, onClose: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    AlertDialog(
        onDismissRequest = onClose,
        icon = { Icon(painterResource(R.drawable.ic_timer), contentDescription = null) },
        title = { Text(stringResource(if (timer.finished) R.string.timer_finished else R.string.timer_title), textAlign = TextAlign.Center) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            ) {
                Text(recipeName(timer), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                Text(
                    stringResource(R.string.timer_name_and_time, stringResource(R.string.timer_step, timer.step), formatTimer(timer.seconds, locale)),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                if (!timer.finished) {
                    Text(
                        remainingTime(timer, timers),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(stringResource(R.string.timer_hint), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                timers.stop(timer.id)
                onClose()
            }) { Text(stringResource(R.string.timer_stop)) }
        },
        dismissButton = {
            TextButton(onClick = {
                timers.extend(timer.id, EXTEND_SECONDS)
                onClose()
            }) { Text(stringResource(R.string.timer_extend, formatTimer(EXTEND_SECONDS, locale))) }
        },
    )
}

/**
 * Für die ganze App: meldet einen abgelaufenen Timer auf jedem Bildschirm und lässt den Bildschirm an, solange einer
 * läuft – sonst schläft das Gerät ein und der Timer klingelt zu spät. Ohne Berechtigung.
 */
@Composable
internal fun CookingTimerHost(timers: CookingTimers) {
    val all by timers.timers.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val window = remember(context) { context.findActivity()?.window }
    val running = all.any { !it.finished }
    DisposableEffect(window, running) {
        if (running) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { if (running) window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
    all.firstOrNull { it.finished }?.let { finished ->
        // Schließen (auch „Zurück“ oder daneben tippen) beendet den Timer und den Ton; nach „+1 Min.“ läuft er weiter.
        TimerDialog(finished, timers, onClose = { if (timers.isFinished(finished.id)) timers.stop(finished.id) })
    }
}

@Composable
private fun recipeName(timer: CookingTimer): String = timer.recipeTitle.ifBlank { stringResource(R.string.untitled_recipe) }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private const val TICK_MILLIS = 250L
private const val EXTEND_SECONDS = 60
