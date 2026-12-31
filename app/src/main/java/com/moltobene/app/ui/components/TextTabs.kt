package com.moltobene.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.moltobene.app.ui.theme.Spacing

/**
 * Reiter in der Rezeptansicht und im Kochbuch: so breit wie ihr Text, damit alle nebeneinander passen; der übrige Platz
 * wird verteilt. Nur wenn sie nicht passen (große Schrift), lässt sich die Reihe wischen, der gewählte Reiter rückt dann
 * ins Bild.
 */
@Composable
internal fun TextTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.titleSmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val widths = remember(labels, style, density) {
        labels.map { measurer.measure(it, style.copy(fontWeight = FontWeight.Bold), maxLines = 1).size.width + with(density) { (Spacing.s * 2).roundToPx() } }
    }
    Column(modifier) {
        BoxWithConstraints {
            val fits = widths.sum() <= constraints.maxWidth
            val scroll = rememberScrollState()
            LaunchedEffect(selected, fits) {
                // Beim Wischen haben die Reiter doppelt so viel Rand; etwas vom Reiter davor bleibt sichtbar.
                val padding = with(density) { (Spacing.s * 2).roundToPx() }
                if (!fits) scroll.animateScrollTo((widths.take(selected).sumOf { it + padding } - padding).coerceAtLeast(0))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (fits) Modifier else Modifier.horizontalScroll(scroll))
                    .selectableGroup(),
            ) {
                labels.forEachIndexed { index, label ->
                    val isSelected = index == selected
                    val indicator = MaterialTheme.colorScheme.primary
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .then(if (fits) Modifier.weight(widths[index].toFloat()) else Modifier)
                            .heightIn(min = 48.dp)
                            .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(index) })
                            .drawBehind {
                                if (isSelected) {
                                    val height = 3.dp.toPx()
                                    drawRect(indicator, Offset(0f, size.height - height), Size(size.width, height))
                                }
                            }
                            .padding(horizontal = if (fits) Spacing.xs else Spacing.m),
                    ) {
                        Text(
                            label,
                            style = style,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        HorizontalDivider()
    }
}
