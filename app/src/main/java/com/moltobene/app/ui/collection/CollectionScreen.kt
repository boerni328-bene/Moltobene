package com.moltobene.app.ui.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.moltobene.app.ui.components.AppSnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.moltobene.app.ui.recipe.ShareEvent
import com.moltobene.app.ui.recipe.openShareMenu
import com.moltobene.app.ui.recipe.shareLabels
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moltobene.app.R
import com.moltobene.app.ui.components.AppTitle
import com.moltobene.app.ui.components.CenteredMessage
import com.moltobene.app.ui.components.PhotoPlaceholder
import com.moltobene.app.ui.components.isLargeText
import com.moltobene.app.ui.components.isShortHeight
import com.moltobene.app.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    viewModel: CollectionViewModel,
    snackbarHostState: SnackbarHostState,
    onOpenRecipe: (String) -> Unit,
    onAddRecipe: () -> Unit,
    onAddFromPhoto: () -> Unit,
    onAddFromText: () -> Unit,
    onAddFromLink: () -> Unit,
    onAddFromFile: () -> Unit,
    onAddFromAudio: () -> Unit,
    onAddFromSpeech: () -> Unit,
    onOpenDough: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHome: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val grid by viewModel.grid.collectAsStateWithLifecycle()
    val sort by viewModel.sort.collectAsStateWithLifecycle()
    val backupHint by viewModel.backupHint.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    // Menü zu einem Rezept in der Liste (langes Berühren): Favorit, Teilen, Löschen.
    var deleteTarget by remember { mutableStateOf<RecipeListItem?>(null) }
    val deletedMessage = stringResource(R.string.recipe_deleted)
    viewModel.shareEvent?.let { event ->
        val chooserTitle = stringResource(R.string.share_recipe)
        val errorText = stringResource(R.string.share_error)
        LaunchedEffect(event) {
            val opened = event is ShareEvent.Ready && openShareMenu(context, event.share, chooserTitle)
            if (!opened) snackbarHostState.showSnackbar(errorText)
            viewModel.shareEvent = null
        }
    }
    val actions = RecipeActions(
        shareEnabled = !viewModel.preparingShare,
        onFavorite = viewModel::toggleFavorite,
        onShare = { id, asFile -> viewModel.share(id, asFile, shareLabels(resources)) },
        onDelete = { deleteTarget = it },
    )
    deleteTarget?.let { item ->
        val title = item.title.ifBlank { stringResource(R.string.untitled_recipe) }
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text, title)) },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    viewModel.delete(item.id) { scope.launch { snackbarHostState.showSnackbar(deletedMessage) } }
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (viewModel.writeFailed) {
        val errorText = stringResource(R.string.write_error)
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar(errorText)
            viewModel.writeFailed = false
        }
    }
    // Beim Zurückkehren neu lesen, z. B. nachdem in den Einstellungen gesichert wurde (#51).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshBackupHint() }

    // „Hinzufügen“: alle Wege an einer Stelle, dazu der Teigrechner.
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

    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    // Beim Blättern nach unten wird der Knopf zum Plus, damit er weniger von der Liste verdeckt.
    val addExpanded by remember(grid) {
        val scroll: ScrollableState = if (grid) gridState else listState
        derivedStateOf { !scroll.canScrollBackward || !scroll.lastScrolledForward }
    }
    (state as? CollectionUiState.Content)?.let { content ->
        // Neue Suche, Filter oder Reihenfolge: wieder von oben. Die Rückkehr aus einem Rezept behält die Stelle.
        val shown = listOf(content.query, content.filter.name, content.sort.name, content.selectedTags.sorted().joinToString("\n")).joinToString("\u0000")
        var scrolledFor by rememberSaveable { mutableStateOf(shown) }
        LaunchedEffect(shown) {
            if (scrolledFor != shown) {
                scrolledFor = shown
                listState.scrollToItem(0)
                gridState.scrollToItem(0)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                // Der Name der App als Titel (Wunsch des Projektinhabers vom 08.10.2026).
                title = { AppTitle(style = MaterialTheme.typography.titleLarge, heading = true) },
                // Startsymbol statt Pfeil (Wunsch des Projektinhabers vom 22.10.2026): führt zur Startseite.
                navigationIcon = {
                    IconButton(onClick = onOpenHome) {
                        Icon(Icons.Filled.Home, contentDescription = stringResource(R.string.start_home))
                    }
                },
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
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val current = state) {
                CollectionUiState.Loading -> CenteredMessage(text = "") { CircularProgressIndicator() }
                CollectionUiState.Error -> CenteredMessage(text = stringResource(R.string.collection_error))
                is CollectionUiState.Content -> {
                    // Gezählt wird nach dem Stand der Liste, nicht nach dem Suchfeld: Nach „Suche löschen“ blitzt sonst
                    // „Noch keine Rezepte“ auf, bis die Liste nachkommt.
                    val collectionIsEmpty = current.items.isEmpty() && current.query.isBlank() && current.filter == CollectionFilter.ALL &&
                        current.selectedTags.isEmpty()
                    if (collectionIsEmpty) {
                        EmptyCollection()
                    } else {
                        val header = @Composable {
                            Column {
                                SearchRow(
                                    query = query,
                                    onQueryChange = viewModel::onQueryChange,
                                    grid = grid,
                                    onGridChange = viewModel::onGridChange,
                                    sort = sort,
                                    onSortChange = viewModel::onSortChange,
                                )
                                FilterRow(
                                    filter = current.filter,
                                    hasFavorites = current.hasFavorites,
                                    hasDrafts = current.hasDrafts,
                                    tagCounts = current.tagCounts,
                                    selectedTags = current.selectedTags,
                                    onFilterChange = viewModel::onFilterChange,
                                    onToggleTag = viewModel::onToggleTag,
                                )
                                backupHint?.takeIf { query.isBlank() }?.let { unsaved ->
                                    BackupHint(
                                        unsaved = unsaved,
                                        onBackup = onOpenSettings,
                                        onHide = { viewModel.hideBackupHint(unsaved) },
                                    )
                                }
                            }
                        }
                        // Bei großer Schrift oder im Querformat nähme der Kopf den Rezepten den Platz: Dann blättert er mit.
                        val headerScrolls = isLargeText() || isShortHeight()
                        if (!headerScrolls) header()
                        val listHeader = if (headerScrolls) header else null
                        if (grid) {
                            RecipeGrid(current.items, gridState, listHeader, onOpenRecipe, actions, onResetSearch = viewModel::resetSearch)
                        } else {
                            RecipeList(current.items, listState, listHeader, onOpenRecipe, actions, onResetSearch = viewModel::resetSearch)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCollection() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            // Unten bleibt Platz für „Hinzufügen“, damit der Knopf im Querformat und bei großer Schrift keinen Text verdeckt.
            .padding(start = Spacing.l, end = Spacing.l, top = Spacing.l, bottom = 88.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PhotoPlaceholder(
            iconSize = 40.dp,
            modifier = Modifier
                .size(96.dp)
                .clip(MaterialTheme.shapes.extraLarge),
        )
        Spacer(Modifier.size(Spacing.l))
        Text(
            text = stringResource(R.string.collection_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.size(Spacing.s))
        Text(
            text = stringResource(R.string.collection_empty_text),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Ruhiger Hinweis zum Sichern (#51): kein Fenster und keine Benachrichtigung. „Sichern“ führt zu den Einstellungen;
 * ausgeblendet erscheint er erst wieder, wenn weitere Rezepte ungesichert sind.
 */
@Composable
private fun BackupHint(unsaved: Int, onBackup: () -> Unit, onHide: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.m, vertical = Spacing.xs),
    ) {
        val text = pluralStringResource(R.plurals.backup_hint, unsaved, unsaved)
        val actions = @Composable {
            TextButton(onClick = onBackup) { Text(stringResource(R.string.backup_hint_action)) }
            IconButton(onClick = onHide) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.backup_hint_hide))
            }
        }
        // Mit großer Schrift bliebe neben den Schaltflächen kaum Platz: Dann stehen sie unter dem Text.
        if (isLargeText()) {
            Column(modifier = Modifier.padding(start = Spacing.m, top = Spacing.s)) {
                Text(text = text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(end = Spacing.m))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.align(Alignment.End)) { actions() }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = Spacing.m)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = Spacing.s),
                )
                actions()
            }
        }
    }
}
