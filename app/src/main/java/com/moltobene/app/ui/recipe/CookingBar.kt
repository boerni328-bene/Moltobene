package com.moltobene.app.ui.recipe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.moltobene.app.R
import com.moltobene.app.ui.components.isLargeText
import com.moltobene.app.ui.theme.Spacing

/** Alles, was die Kochleiste zeigt und tut; unten als [CookingBar], im niedrigen Querformat oben als [CookingBarTop]. */
internal class CookingBarData(
    val hasSteps: Boolean,
    val speaking: Boolean,
    val stepNumber: Int?,
    val stepCount: Int,
    val message: String?,
    val voiceHint: String?,
    val microphoneOn: Boolean,
    val onMicrophone: () -> Unit,
    val onPrevious: () -> Unit,
    val onRead: () -> Unit,
    val onNext: () -> Unit,
    /** Laufende Timer neben dem Status; null, wenn keiner läuft. Oben in der Leiste (Handy quer) ist dafür kein Platz. */
    val timers: (@Composable () -> Unit)? = null,
) {
    /** „Zurück“ und „Weiter“ sind nur bedienbar, wenn es einen Schritt davor bzw. danach gibt. */
    val canGoBack: Boolean get() = hasSteps && stepNumber != null && stepNumber > 1
    val canGoOn: Boolean get() = hasSteps && (stepNumber == null || stepNumber < stepCount)
}

/**
 * Übergabe der Kochleiste an die obere Leiste: Nur diese liest [data]. Eine Änderung baut deshalb nur die Leiste neu
 * auf, nicht das Rezept. Umgekehrt erfährt der Bildschirm so, wie hoch die Leiste unten ist.
 */
internal class CookingBarHolder {
    var data by mutableStateOf<CookingBarData?>(null)

    /** Höhe der Kochleiste unten in Pixeln, 0 ohne Leiste: Meldungen erscheinen darüber und verdecken keine Knöpfe. */
    var bottomHeight by mutableIntStateOf(0)
}

/** Status der Kochleiste als Text: eine Kurzmeldung, sonst „Schritt 2 von 5“, vor dem Kochen „5 Schritte“. */
@Composable
internal fun CookingBarData.statusText(): String? = message
    ?: stepNumber?.let { stringResource(R.string.cook_step_of, it, stepCount) }
    ?: if (hasSteps) pluralStringResource(R.plurals.cook_step_count, stepCount, stepCount) else null

/** Kochleiste in der oberen Leiste (Handy quer): „Zurück“, „Weiter“, Mikrofon und Vorlesen als Symbole. */
@Composable
internal fun CookingBarTop(bar: CookingBarData) {
    val microphoneIcon = if (bar.microphoneOn) R.drawable.ic_mic_off else R.drawable.ic_mic
    val microphoneDescription = stringResource(
        if (bar.microphoneOn) R.string.cook_bar_mic_off_description else R.string.cook_bar_mic_on_description,
    )
    val readIcon = if (bar.speaking) R.drawable.ic_stop else R.drawable.ic_volume_up
    val readDescription = stringResource(if (bar.speaking) R.string.cook_bar_stop_description else R.string.cook_bar_read_description)
    FilledTonalIconButton(onClick = bar.onPrevious, enabled = bar.canGoBack) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.cook_bar_previous_description))
    }
    FilledIconButton(onClick = bar.onNext, enabled = bar.canGoOn) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.cook_bar_next_description))
    }
    val micModifier = Modifier.semantics { contentDescription = microphoneDescription }
    if (bar.microphoneOn) {
        FilledIconButton(onClick = bar.onMicrophone, modifier = micModifier) {
            Icon(painterResource(microphoneIcon), contentDescription = null)
        }
    } else {
        FilledTonalIconButton(onClick = bar.onMicrophone, modifier = micModifier) {
            Icon(painterResource(microphoneIcon), contentDescription = null)
        }
    }
    FilledTonalIconButton(onClick = bar.onRead, enabled = bar.hasSteps) {
        Icon(painterResource(readIcon), contentDescription = readDescription)
    }
}

/**
 * Kochleiste (#79, #89): „Zurück“ und „Weiter“ nebeneinander – „Weiter“ ist der häufigste Knopf, deshalb betont –, davon
 * getrennt ganz rechts das Mikrofon (Spracheingabe, #80) und „Vorlesen“ als Lautsprecher-Symbol (beim Vorlesen als
 * „Anhalten“-Symbol, Wunsch vom 14.10.2026). Darüber steht, welcher Schritt gerade dran ist („Schritt 2 von 5“, als Text,
 * nicht nur Farbe), daneben laufende Timer. Mindestens 64 dp hoch. Bei großer Schrift werden „Zurück“ und „Weiter“ zu Pfeilen,
 * damit alles in eine Reihe passt und das Rezept mehr Platz behält. Das Vorlesen startet nur auf Antippen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CookingBar(bar: CookingBarData) {
    val hasSteps = bar.hasSteps
    val speaking = bar.speaking
    val voiceHint = bar.voiceHint
    val microphoneOn = bar.microphoneOn
    val onMicrophone = bar.onMicrophone
    val onPrevious = bar.onPrevious
    val onRead = bar.onRead
    val onNext = bar.onNext
    val previous = stringResource(R.string.cook_bar_previous)
    val previousDescription = stringResource(R.string.cook_bar_previous_description)
    val readIcon = if (speaking) R.drawable.ic_stop else R.drawable.ic_volume_up
    val readDescription = stringResource(if (speaking) R.string.cook_bar_stop_description else R.string.cook_bar_read_description)
    val next = stringResource(R.string.cook_bar_next)
    val nextDescription = stringResource(R.string.cook_bar_next_description)
    val microphoneIcon = if (microphoneOn) R.drawable.ic_mic_off else R.drawable.ic_mic
    val microphoneDescription = stringResource(if (microphoneOn) R.string.cook_bar_mic_off_description else R.string.cook_bar_mic_on_description)
    val compact = isLargeText()
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.s),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            val status = bar.statusText()
            if (status != null || bar.timers != null) {
                // Status und Timer teilen sich eine Reihe, damit dem Rezept nicht noch mehr Platz fehlt.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.m, Alignment.CenterHorizontally),
                    itemVerticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (status != null) {
                        Text(
                            text = status,
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            textAlign = TextAlign.Center,
                        )
                    }
                    bar.timers?.invoke()
                }
            }
            if (voiceHint != null) {
                Text(
                    text = voiceHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                    textAlign = TextAlign.Center,
                )
            }
            if (compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    FilledTonalButton(
                        onClick = onPrevious,
                        enabled = bar.canGoBack,
                        contentPadding = PaddingValues(Spacing.xs),
                        modifier = Modifier.width(64.dp).heightIn(min = 64.dp).semantics { contentDescription = previousDescription },
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(36.dp)) }
                    Button(
                        onClick = onNext,
                        enabled = bar.canGoOn,
                        contentPadding = PaddingValues(Spacing.xs),
                        modifier = Modifier.weight(1f).heightIn(min = 64.dp).semantics { contentDescription = nextDescription },
                    ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(36.dp)) }
                    BarIconButton(microphoneIcon, microphoneDescription, true, onMicrophone, active = microphoneOn)
                    BarIconButton(readIcon, readDescription, hasSteps, onRead)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    BarButton(previous, previousDescription, bar.canGoBack, onPrevious)
                    BarButton(next, nextDescription, bar.canGoOn, onNext, primary = true)
                    // Lücke, damit „Vorlesen“ getrennt von den beiden Schritt-Knöpfen ganz rechts steht.
                    Spacer(Modifier.width(Spacing.m))
                    BarIconButton(microphoneIcon, microphoneDescription, true, onMicrophone, active = microphoneOn)
                    BarIconButton(readIcon, readDescription, hasSteps, onRead)
                }
            }
        }
    }
}

@Composable
internal fun RowScope.BarButton(text: String, description: String, enabled: Boolean, onClick: () -> Unit, primary: Boolean = false) {
    val modifier = Modifier
        .weight(1f)
        .heightIn(min = 64.dp)
        .semantics { contentDescription = description }
    val padding = PaddingValues(horizontal = Spacing.xs, vertical = Spacing.xs)
    if (primary) {
        Button(onClick = onClick, enabled = enabled, modifier = modifier, contentPadding = padding) {
            Text(text, textAlign = TextAlign.Center)
        }
    } else {
        FilledTonalButton(onClick = onClick, enabled = enabled, modifier = modifier, contentPadding = padding) {
            Text(text, textAlign = TextAlign.Center)
        }
    }
}

/** Knopf nur mit Symbol (z. B. „Vorlesen“ als Lautsprecher); die Beschreibung für den Screenreader steht in strings.xml. */
@Composable
internal fun BarIconButton(icon: Int, description: String, enabled: Boolean, onClick: () -> Unit, active: Boolean = false) {
    val modifier = Modifier.width(64.dp).heightIn(min = 64.dp).semantics { contentDescription = description }
    val content: @Composable () -> Unit = { Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(28.dp)) }
    if (active) {
        // Eingeschaltet (z. B. das Mikrofon hört zu): betont und mit anderem Symbol, nicht nur durch die Farbe.
        Button(onClick = onClick, enabled = enabled, modifier = modifier, contentPadding = PaddingValues(Spacing.xs)) { content() }
    } else {
        FilledTonalButton(onClick = onClick, enabled = enabled, modifier = modifier, contentPadding = PaddingValues(Spacing.xs)) { content() }
    }
}

/** So lange steht eine Kurzmeldung („Letzter Schritt“) in der Kochleiste. */
internal const val BAR_MESSAGE_MILLIS = 3_000L

/** Deckkraft des Verlaufs oben auf dem Foto, damit Titel und Symbole der durchsichtigen Leiste lesbar bleiben. */
internal const val BAR_GRADIENT_ALPHA = 0.9f
internal val BAR_HEIGHT = 64.dp
