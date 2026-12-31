package com.moltobene.app.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.moltobene.app.R
import com.moltobene.app.ui.theme.MoltobeneTheme
import com.moltobene.app.ui.theme.Spacing
import java.util.Locale

/**
 * Schriftzug „MOLTOBENE“ oben auf jedem Bildschirm (Wunsch des Projektinhabers vom 08.10.2026): fett, „M“ und „B“
 * in der Markenfarbe wie im Logo. Der Screenreader liest „Moltobene“ statt einzelner Buchstaben. Der Schriftzug ist ein
 * Logo: Er wächst mit großer Schrift nur bis [MAX_TITLE_SCALE] und wird schmaler, wenn der Platz nicht reicht – etwa neben
 * dem Umschalter „DE | EN“. Erst unter [MIN_TITLE_SHRINK] wird er weggelassen statt abgeschnitten.
 */
@Composable
fun AppTitle(style: TextStyle, modifier: Modifier = Modifier, heading: Boolean = false) {
    val name = stringResource(R.string.app_name)
    val text = remember(name) { name.uppercase(Locale.ROOT) }
    val density = LocalDensity.current
    // Gerechnet wird in Pixeln: Ab Android 14 wachsen kleine Schriftgrade stärker als große, sp lassen sich nicht teilen.
    val bold = remember(style, density) {
        with(density) {
            val size = minOf(style.fontSize.toPx(), (style.fontSize.value * MAX_TITLE_SCALE).dp.toPx())
            style.copy(fontWeight = FontWeight.Bold, fontSize = size.toSp())
        }
    }
    val brand = MoltobeneTheme.brand.blue
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val width = remember(text, bold, measurer) { measurer.measure(text, bold, maxLines = 1).size.width }
        val available = constraints.maxWidth
        // Etwas kleiner als berechnet, damit der letzte Buchstabe durch das Runden nicht abgeschnitten wird.
        val shrink = if (width <= available) 1f else available.toFloat() / width * 0.98f
        if (shrink >= MIN_TITLE_SHRINK) {
            Text(
                text = buildAnnotatedString {
                    text.forEachIndexed { index, char ->
                        // Das „M“ am Anfang und das „B“ wie im Logo „MB“.
                        if (index == 0 || char == 'B') {
                            withStyle(SpanStyle(color = brand)) { append(char) }
                        } else {
                            append(char)
                        }
                    }
                },
                style = if (shrink < 1f) bold.copy(fontSize = with(density) { (bold.fontSize.toPx() * shrink).toSp() }) else bold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.semantics {
                    contentDescription = name
                    if (heading) heading()
                },
            )
        }
    }
}

private const val MAX_TITLE_SCALE = 1.3f
private const val MIN_TITLE_SHRINK = 0.6f

/**
 * Name des Bildschirms als Überschrift unter „MOLTOBENE“, z. B. „Einstellungen“ oder „Rezept bearbeiten“. So steht
 * oben immer der Name der App und darunter, wo man gerade ist.
 */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        modifier = modifier.semantics { heading() },
    )
}

/**
 * Für Bildschirme, auf denen jeder Platz für ein Foto gebraucht wird (Seitenübersicht, Bereich wählen, Vollbild):
 * „MOLTOBENE“ und darunter klein der Name des Bildschirms, beides in der oberen Leiste.
 */
@Composable
fun AppTitleWithScreen(screen: String, detail: String? = null) {
    Column {
        AppTitle(style = MaterialTheme.typography.titleMedium)
        FittingText(
            text = if (detail == null) screen else stringResource(R.string.screen_title_detail, screen, detail),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/** Eine Zeile, die bei großer Schrift kleiner wird (höchstens bis [MIN_TEXT_SHRINK]), statt abgeschnitten zu sein. */
@Composable
private fun FittingText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    BoxWithConstraints {
        val width = remember(text, style, measurer) { measurer.measure(text, style, maxLines = 1, softWrap = false).size.width }
        val shrink = if (width <= constraints.maxWidth) 1f else (constraints.maxWidth.toFloat() / width * 0.98f).coerceAtLeast(MIN_TEXT_SHRINK)
        Text(
            text = text,
            style = if (shrink < 1f) style.copy(fontSize = with(density) { (style.fontSize.toPx() * shrink).toSp() }) else style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier,
        )
    }
}

private const val MIN_TEXT_SHRINK = 0.6f

/**
 * Für Rezepttitel in schmalen Spalten: Passt ein langes Wort bei großer Schrift nicht in die Zeile, wird es mit
 * Trennstrich an der richtigen Stelle getrennt statt mitten im Wort umgebrochen. Bei normaler Schrift unverändert.
 */
@Composable
fun TextStyle.hyphenatedIfLarge(): TextStyle =
    if (isLargeText()) copy(hyphens = Hyphens.Auto, lineBreak = LineBreak.Paragraph) else this

/** Abstand der Überschrift [ScreenTitle] zum Rand, gleich auf allen Bildschirmen. */
val ScreenTitlePadding = PaddingValues(
    start = Spacing.m,
    end = Spacing.m,
    top = Spacing.s,
    bottom = Spacing.s,
)
