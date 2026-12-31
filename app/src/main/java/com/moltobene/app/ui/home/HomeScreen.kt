package com.moltobene.app.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.moltobene.app.ui.components.AppSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moltobene.app.R
import com.moltobene.app.ui.collection.AddChooser
import com.moltobene.app.ui.collection.RecipeListItem
import com.moltobene.app.ui.collection.Thumbnail
import com.moltobene.app.ui.collection.recipeMeta
import com.moltobene.app.ui.components.hyphenatedIfLarge
import com.moltobene.app.ui.components.isLargeText
import com.moltobene.app.ui.components.AppTitle
import com.moltobene.app.ui.schedule.formatMoment
import com.moltobene.app.ui.theme.Spacing
import com.moltobene.app.ui.components.readingWidth

/**
 * Startseite (Wunsch des Projektinhabers vom 12.10.2026, #81): große Kacheln statt gleich der Rezeptliste. Zuerst
 * „Rezepte“ und „Teigrechner“, dazu „Was koche ich heute?“ und „Zuletzt geöffnet“; Länder, Saison und mitgelieferte Grundrezepte kommen, sobald es sie gibt – keine
 * leeren Kacheln. Hinzufügen und Einstellungen wie in der Sammlung.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    snackbarHostState: SnackbarHostState,
    onOpenCollection: () -> Unit,
    onOpenDough: () -> Unit,
    onOpenBasics: () -> Unit,
    onOpenRecipe: (String) -> Unit,
    onAddRecipe: () -> Unit,
    onAddFromPhoto: () -> Unit,
    onAddFromText: () -> Unit,
    onAddFromLink: () -> Unit,
    onAddFromFile: () -> Unit,
    onAddFromAudio: () -> Unit,
    onAddFromSpeech: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val count by viewModel.recipeCount.collectAsStateWithLifecycle()
    val suggestion by viewModel.suggestion.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()
    val running by viewModel.running.collectAsStateWithLifecycle()
    var chooseAdd by rememberSaveable { mutableStateOf(false) }
    if (chooseAdd) {
        AddChooser(
            onWrite = {
                chooseAdd = false
                onAddRecipe()
            },
            onFromLink = {
                chooseAdd = false
                onAddFromLink()
            },
            onFromPhoto = {
                chooseAdd = false
                onAddFromPhoto()
            },
            onFromText = {
                chooseAdd = false
                onAddFromText()
            },
            onFromFile = {
                chooseAdd = false
                onAddFromFile()
            },
            onFromAudio = {
                chooseAdd = false
                onAddFromAudio()
            },
            onFromSpeech = {
                chooseAdd = false
                onAddFromSpeech()
            },
            onDough = {
                chooseAdd = false
                onOpenDough()
            },
            onDismiss = { chooseAdd = false },
        )
    }
    val scroll = rememberScrollState()
    // Beim Blättern nach unten wird der Knopf zum Plus, wie im Kochbuch.
    val addExpanded by remember { derivedStateOf { !scroll.canScrollBackward || !scroll.lastScrolledForward } }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { AppTitle(style = MaterialTheme.typography.titleLarge, heading = true) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.settings_title))
                    }
                },
            )
        },
        snackbarHost = { AppSnackbarHost(snackbarHostState) },
        floatingActionButton = {
            val addLabel = stringResource(R.string.add_short)
            ExtendedFloatingActionButton(
                onClick = { chooseAdd = true },
                expanded = addExpanded,
                modifier = Modifier.semantics { contentDescription = addLabel },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_short)) },
            )
        },
    ) { padding ->
        // Bei Schrift 200 % werden die Kacheln länger als der Bildschirm; die Seite scrollt.
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .readingWidth()
                .verticalScroll(scroll)
                .padding(horizontal = Spacing.m),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            // Ein laufender Teig wartet auf den nächsten Griff: Er steht vor allem anderen.
            RunningDoughs(running = running, onOpenRecipe = onOpenRecipe)
            if (count == 0) {
                // Noch keine Rezepte: statt eines Vorschlags der Weg zum ersten Rezept.
                HomeTile(
                    icon = R.drawable.ic_edit_note,
                    title = stringResource(R.string.home_today_title),
                    subtitle = stringResource(R.string.add_recipe),
                    onClick = { chooseAdd = true },
                )
            } else {
                suggestion?.let { item ->
                    SuggestionCard(item = item, onCook = { onOpenRecipe(item.id) }, onAnother = viewModel::suggestAnother)
                }
            }
            TileGrid(count = count, onOpenCollection = onOpenCollection, onOpenDough = onOpenDough, onOpenBasics = onOpenBasics)
            RecentRow(recent = recent, onOpenRecipe = onOpenRecipe)
            // Platz unter der letzten Kachel, damit der Knopf „Hinzufügen“ nichts verdeckt.
            Spacer(Modifier.size(72.dp))
        }
    }
}

/** Eine Kachel: Symbol und Text nebeneinander, nie nur ein Symbol; mindestens 72 dp hoch. */
@Composable
private fun HomeTile(@DrawableRes icon: Int, title: String, subtitle: String?, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
            modifier = Modifier.fillMaxWidth().padding(Spacing.m),
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(32.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}


/**
 * „Was koche ich heute?“ (#87), Entwurf „Foto-Bühne“ vom 22.10.2026: das Foto läuft über die ganze Breite, Titel und Frage
 * stehen auf einem dunklen Verlauf am unteren Rand (weiße Schrift, Kontrast bleibt). Ohne Foto die ruhige Fläche mit dem
 * Anfangsbuchstaben und normaler Schrift darunter. Tippen öffnet das Rezept, der Knopf zeigt ein anderes.
 */
@Composable
private fun SuggestionCard(item: RecipeListItem, onCook: () -> Unit, onAnother: () -> Unit) {
    val title = item.title.ifBlank { stringResource(R.string.untitled_recipe) }
    val meta = recipeMeta(item)
    val hasPhoto = item.thumbnail != null
    Card(
        onClick = onCook,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (hasPhoto) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Thumbnail(item, title, Modifier.fillMaxWidth().aspectRatio(16f / 10f))
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
                        .padding(start = Spacing.m, end = 56.dp, top = Spacing.l, bottom = Spacing.s),
                ) {
                    Text(stringResource(R.string.home_today_title), style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f))
                    Text(title, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (meta.isNotEmpty()) Text(meta, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                }
                IconButton(onClick = onAnother, modifier = Modifier.align(Alignment.BottomEnd)) {
                    Icon(
                        painterResource(R.drawable.ic_refresh),
                        contentDescription = stringResource(R.string.home_today_another),
                        tint = Color.White,
                    )
                }
            }
        } else {
            Thumbnail(item, title, Modifier.fillMaxWidth().aspectRatio(3f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(start = Spacing.m, top = Spacing.xs, bottom = Spacing.xs, end = Spacing.xs),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.home_today_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (meta.isNotEmpty()) {
                        Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onAnother) {
                    Icon(painterResource(R.drawable.ic_refresh), contentDescription = stringResource(R.string.home_today_another))
                }
            }
        }
    }
}

/**
 * Laufende Teige (#71) und der nächste geplante (0.77.0) über die ganze Breite, damit Schritt und Uhrzeit nicht in einer
 * schmalen Kachel umbrechen. Höchstens [MAX_RUNNING] laufende; weitere stehen in ihren Rezepten.
 */
@Composable
private fun RunningDoughs(running: List<RunningDough>, onOpenRecipe: (String) -> Unit) {
    val context = LocalContext.current
    running.filterNot { it.planned }.sortedBy { it.earliest }.take(MAX_RUNNING).forEach { dough ->
        val lines = if (dough.phase == null) {
            listOf(stringResource(R.string.schedule_finished))
        } else {
            listOf(
                stringResource(R.string.schedule_now, dough.phase),
                if (dough.earliest == dough.latest) {
                    stringResource(R.string.schedule_next_at, formatMoment(context, dough.earliest))
                } else {
                    stringResource(R.string.schedule_next_range, formatMoment(context, dough.earliest), formatMoment(context, dough.latest))
                },
            )
        }
        DoughCard(stringResource(R.string.home_running_title), dough, lines, onOpenRecipe)
    }
    running.filter { it.planned }.minByOrNull { it.earliest }?.let { planned ->
        val lines = listOfNotNull(
            stringResource(R.string.schedule_plan_start, formatMoment(context, planned.earliest)),
            planned.bakeAt?.let { stringResource(R.string.schedule_bake_planned, formatMoment(context, it)) },
        )
        DoughCard(stringResource(R.string.home_planned_title), planned, lines, onOpenRecipe)
    }
}

private const val MAX_RUNNING = 3

@Composable
private fun DoughCard(label: String, dough: RunningDough, lines: List<String>, onOpenRecipe: (String) -> Unit) {
    Card(
        onClick = { onOpenRecipe(dough.recipeId) },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
            modifier = Modifier.fillMaxWidth().padding(Spacing.m),
        ) {
            Icon(painterResource(R.drawable.ic_restaurant), contentDescription = null, modifier = Modifier.size(24.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelLarge)
                Text(dough.title.ifBlank { stringResource(R.string.untitled_recipe) }, style = MaterialTheme.typography.titleMedium)
                lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}

/**
 * Kompakte Kacheln in zwei Spalten: Kochbuch (mit der Zahl der Rezepte) und Teigrechner, darunter Grundrezepte über die
 * ganze Breite. Bei großer Schrift untereinander.
 */
@Composable
private fun TileGrid(count: Int?, onOpenCollection: () -> Unit, onOpenDough: () -> Unit, onOpenBasics: () -> Unit) {
    val recipesText = count?.let { pluralStringResource(R.plurals.home_recipes_count, it, it) }
    val tiles = listOf<@Composable (Modifier) -> Unit>(
        { m -> CompactTile(R.drawable.ic_grid_view, stringResource(R.string.home_recipes_title), recipesText, onOpenCollection, m) },
        { m -> CompactTile(R.drawable.ic_calculate, stringResource(R.string.dough_title), stringResource(R.string.home_dough_text), onOpenDough, m) },
        { m -> CompactTile(R.drawable.ic_menu_book, stringResource(R.string.basics_title), stringResource(R.string.home_basics_text), onOpenBasics, m) },
    )
    if (isLargeText()) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            tiles.forEach { it(Modifier.fillMaxWidth()) }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
            tiles.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s), modifier = Modifier.height(IntrinsicSize.Max)) {
                    pair.forEach { it(Modifier.weight(1f).fillMaxHeight()) }
                }
            }
        }
    }
}

/** Kompakte Kachel: Symbol und Titel in einer Zeile, darunter der kurze Text; nie nur ein Symbol. */
@Composable
private fun CompactTile(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(Spacing.m), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            // Das Symbol steht über dem Titel, damit lange Namen („Grundrezepte“) nie mitten im Wort umbrechen.
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

/** „Zuletzt geöffnet“: höchstens fünf kleine Karten mit Foto und Titel zum Durchwischen; Tippen öffnet das Rezept. */
@Composable
private fun RecentRow(recent: List<RecipeListItem>, onOpenRecipe: (String) -> Unit) {
    if (recent.isEmpty()) return
    Text(
        stringResource(R.string.home_recent_title),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(top = Spacing.xs).semantics { heading() },
    )
    val large = isLargeText()
    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    ) {
        for (item in recent.take(5)) {
            val title = item.title.ifBlank { stringResource(R.string.untitled_recipe) }
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                modifier = Modifier
                    .width(if (large) 220.dp else 120.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(role = Role.Button) { onOpenRecipe(item.id) },
            ) {
                Thumbnail(item, title, Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(MaterialTheme.shapes.medium))
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge.hyphenatedIfLarge(),
                    maxLines = if (large) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = Spacing.xs).padding(bottom = Spacing.xs),
                )
            }
        }
    }
}
