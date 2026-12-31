package com.moltobene.app.ui.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moltobene.app.data.AppPreferences
import com.moltobene.app.data.share.RecipeSharer
import com.moltobene.app.data.share.ShareLabels
import com.moltobene.app.ui.recipe.ShareEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.IOException
import kotlinx.coroutines.CancellationException
import com.moltobene.app.data.RecipeRepository
import com.moltobene.app.data.RecipeSummary
import com.moltobene.app.data.SearchQuery
import com.moltobene.app.data.guardWrite
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import com.moltobene.app.data.CollectionSort
import com.moltobene.app.data.TagFilter
import com.moltobene.app.data.TagCount
import com.moltobene.app.data.Tag
import com.moltobene.app.data.photos.PhotoStore
import com.moltobene.app.data.translate.RecipeTranslations
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class RecipeListItem(
    val id: String,
    val title: String,
    val isDraft: Boolean,
    val favorite: Boolean,
    val thumbnail: File?,
    val totalMinutes: Int? = null,
    val servings: Int? = null,
    val servingsUnit: String? = null,
)

/** Kurzfassung für Listen und Karten, mit der Datei des Vorschaubilds. */
internal fun RecipeSummary.toListItem(photoStore: PhotoStore) = RecipeListItem(
    id = id,
    title = title,
    isDraft = isDraft,
    favorite = favorite,
    thumbnail = photoId?.let { photoStore.thumbFile(it) },
    totalMinutes = totalMinutes,
    servings = servings,
    servingsUnit = servingsUnit,
)

/** Welche Rezepte die Sammlung zeigt (neben der Suche). */
enum class CollectionFilter { ALL, FAVORITES, DRAFTS }

sealed interface CollectionUiState {
    data object Loading : CollectionUiState
    data object Error : CollectionUiState
    data class Content(
        val items: List<RecipeListItem>, val query: String,
        val filter: CollectionFilter,
        val hasFavorites: Boolean,
        val hasDrafts: Boolean,
        /** Schlagwörter in Gebrauch mit Anzahl (#57), unabhängig von Suche und Filter. */
        val tagCounts: List<TagCount> = emptyList(),
        /** Gewählte Schlagwörter (Namen); ein Rezept muss alle haben. */
        val selectedTags: Set<String> = emptySet(),
        val sort: CollectionSort = CollectionSort.DEFAULT,
    ) : CollectionUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionViewModel(
    private val repository: RecipeRepository,
    private val photoStore: PhotoStore,
    private val preferences: AppPreferences,
    private val translations: RecipeTranslations,
    private val sharer: RecipeSharer,
    /** Namen der mitgelieferten Schlagwörter in der Sprache der Oberfläche, damit die Suche sie findet. */
    private val tagLabels: () -> Map<String, String>,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _filter = MutableStateFlow(CollectionFilter.ALL)
    val filter: StateFlow<CollectionFilter> = _filter.asStateFlow()

    private val _grid = MutableStateFlow(false)

    /** Raster (true) oder Liste; die Wahl bleibt gemerkt. */
    val grid: StateFlow<Boolean> = _grid.asStateFlow()

    private val _sort = MutableStateFlow(CollectionSort.DEFAULT)

    /** Reihenfolge der Sammlung; die Wahl bleibt gemerkt (#57). */
    val sort: StateFlow<CollectionSort> = _sort.asStateFlow()

    private val _selectedTags = MutableStateFlow<Set<String>>(emptySet())

    private val tagsByRecipe: Flow<Map<String, List<Tag>>> = repository.observeTagsByRecipe().catch { emit(emptyMap()) }

    /** Treffer der Suche; nur eine neue Eingabe fragt die Datenbank, nicht ein anderer Filter. */
    private val found: Flow<Pair<String, List<RecipeSummary>>> = _query.flatMapLatest { query ->
        repository.observeSummaries(query, if (query.isBlank()) emptyMap() else tagLabels()).map { query to it }
    }

    // Sortieren, Filtern und Zählen laufen im Hintergrund, damit das Tippen auch mit 1.000 Rezepten flüssig bleibt.
    val state: StateFlow<CollectionUiState> =
        combine(found, tagsByRecipe, _filter, _selectedTags, _sort) { (query, summaries), tagsOf, filter, chosen, sort ->
            val tagCounts = TagFilter.counts(tagsOf)
            // Ein Schlagwort, das kein Rezept mehr hat, zählt nicht mehr als gewählt.
            val selected = chosen.filterTo(HashSet()) { name -> tagCounts.any { it.tag.name == name } }
            val visible = summaries.filter {
                when (filter) {
                    CollectionFilter.ALL -> true
                    CollectionFilter.FAVORITES -> it.favorite
                    CollectionFilter.DRAFTS -> it.isDraft
                } && TagFilter.matches(tagsOf[it.id].orEmpty(), selected)
            }
            val ordered = CollectionSort.order(visible, sort, Locale.getDefault(), { it.title }, { it.createdAt }, { it.totalMinutes?.takeIf { m -> m > 0 } })
            // Beim Suchen stehen Treffer im Titel vor Treffern in Zutaten, Notizen oder Schlagwörtern.
            val (inTitle, elsewhere) = if (query.isBlank()) ordered to emptyList<RecipeSummary>() else ordered.partition { SearchQuery.matchesTitle(it.title, query) }
            CollectionUiState.Content(
                items = (inTitle + elsewhere).map { it.toListItem(photoStore) },
                query = query,
                filter = filter,
                hasFavorites = summaries.any { it.favorite },
                hasDrafts = summaries.any { it.isDraft },
                tagCounts = tagCounts,
                selectedTags = selected,
                sort = sort,
            ) as CollectionUiState
        }
            .flowOn(Dispatchers.Default)
            .catch { emit(CollectionUiState.Error) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CollectionUiState.Loading)

    init {
        viewModelScope.launch { runCatching { preferences.collectionGrid() }.getOrNull()?.let { _grid.value = it } }
        viewModelScope.launch { runCatching { preferences.collectionSort() }.getOrNull()?.let { _sort.value = it } }
    }

    fun onFilterChange(value: CollectionFilter) {
        _filter.value = value
    }

    /** Schlagwort im Filter wählen oder abwählen (#57). */
    fun onToggleTag(name: String) {
        _selectedTags.value = _selectedTags.value.let { if (name in it) it - name else it + name }
    }

    fun onSortChange(value: CollectionSort) {
        _sort.value = value
        viewModelScope.launch { runCatching { preferences.setCollectionSort(value) } }
    }

    /** true, wenn das Speichern gescheitert ist (z. B. Speicher voll); die Oberfläche meldet es und setzt es zurück. */
    var writeFailed by mutableStateOf(false)

    /** Favorit eines Rezepts setzen oder entfernen (langes Berühren in der Liste). */
    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            guardWrite({ writeFailed = true }) {
                repository.getRecipe(id)?.let { repository.save(it.copy(favorite = !it.favorite)) }
            }
        }
    }

    /** Rezept löschen, samt Übersetzung; [onDeleted] nur, wenn es geklappt hat. */
    fun delete(id: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            guardWrite({ writeFailed = true }) {
                repository.delete(id)
                translations.delete(id)
                onDeleted()
            }
        }
    }

    /** „Suche zurücksetzen“: keine Eingabe, kein Filter, kein Schlagwort. */
    fun resetSearch() {
        _query.value = ""
        _filter.value = CollectionFilter.ALL
        _selectedTags.value = emptySet()
    }

    /** true, solange das Teilen vorbereitet wird. */
    var preparingShare by mutableStateOf(false)
        private set

    /** Ergebnis fürs Teilen; die Oberfläche öffnet damit das Teilen-Menü und setzt es zurück. */
    var shareEvent by mutableStateOf<ShareEvent?>(null)

    /** Teilt das Rezept [id] als Text mit Foto oder ([asFile]) als Rezeptdatei. */
    fun share(id: String, asFile: Boolean, labels: ShareLabels) {
        if (preparingShare) return
        preparingShare = true
        viewModelScope.launch {
            shareEvent = try {
                val recipe = repository.getRecipe(id) ?: throw IOException("Rezept fehlt")
                ShareEvent.Ready(if (asFile) sharer.prepareFile(recipe, labels) else sharer.prepareText(recipe, labels))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ShareEvent.Failed
            }
            preparingShare = false
        }
    }

    fun onGridChange(value: Boolean) {
        _grid.value = value
        viewModelScope.launch { runCatching { preferences.setCollectionGrid(value) } }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    /** Stand der letzten Sicherung und des ausgeblendeten Hinweises; null, solange er lädt. */
    private class BackupState(val lastBackupAt: Long, val hiddenAt: Int)

    private val backupState = MutableStateFlow<BackupState?>(null)

    /**
     * Ruhiger Hinweis zum Sichern (#51): Zahl der Rezepte, die seit der letzten Sicherung hinzugefügt oder geändert
     * wurden – ab [BACKUP_HINT_MIN]. Wurde er ausgeblendet, erscheint er erst nach so vielen weiteren wieder.
     * null = kein Hinweis.
     */
    val backupHint: StateFlow<Int?> = backupState
        .filterNotNull()
        .flatMapLatest { saved ->
            repository.observeChangedSince(saved.lastBackupAt).map { unsaved ->
                unsaved.takeIf { it >= saved.hiddenAt + BACKUP_HINT_MIN }
            }
        }
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Beim Zurückkehren in die Sammlung neu lesen, z. B. nach dem Sichern in den Einstellungen. */
    fun refreshBackupHint() {
        viewModelScope.launch {
            backupState.value = runCatching {
                BackupState(preferences.lastBackup()?.at ?: 0L, preferences.backupHintHiddenAt())
            }.getOrNull()
        }
    }

    fun hideBackupHint(unsaved: Int) {
        viewModelScope.launch {
            runCatching { preferences.setBackupHintHiddenAt(unsaved) }
            refreshBackupHint()
        }
    }

    companion object {
        /** Ab so vielen ungesicherten Rezepten erscheint der Hinweis. */
        const val BACKUP_HINT_MIN = 10
    }
}
