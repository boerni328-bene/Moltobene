package com.moltobene.app.ui.edit

import com.moltobene.app.data.voice.Dictation
import com.moltobene.app.data.voice.DictationState
import com.moltobene.app.data.voice.VoiceProblem
import android.graphics.Bitmap
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.moltobene.app.R
import com.moltobene.app.data.AppPreferences
import com.moltobene.app.data.DraftMerge
import com.moltobene.app.data.DraftText
import com.moltobene.app.data.Recipe
import com.moltobene.app.data.RecipeIds
import com.moltobene.app.data.RecipeRepository
import com.moltobene.app.data.PredefinedTags
import com.moltobene.app.data.RecipeText
import com.moltobene.app.data.Tag
import com.moltobene.app.data.TagCodec
import com.moltobene.app.data.SourceLine
import com.moltobene.app.data.TextLinks
import com.moltobene.app.data.ocr.AreaFrame
import com.moltobene.app.data.ocr.AreaKind
import com.moltobene.app.data.ocr.CropArea
import com.moltobene.app.data.ocr.ParsedRecipe
import com.moltobene.app.data.ocr.PendingRecognition
import com.moltobene.app.data.ocr.RecipeTextParser
import com.moltobene.app.data.ocr.TextLanguage
import com.moltobene.app.data.ocr.TextRecognizer
import com.moltobene.app.data.ocr.boundsOf
import com.moltobene.app.data.photos.PhotoStore
import com.moltobene.app.data.share.IncomingRecipeFile
import com.moltobene.app.data.share.IncomingText
import com.moltobene.app.data.share.RecipeFileReader
import com.moltobene.app.data.web.WebAddress
import com.moltobene.app.data.web.WebException
import com.moltobene.app.data.voice.SpokenRecipe
import com.moltobene.app.data.voice.TranscribeException
import com.moltobene.app.data.voice.Transcriber
import com.moltobene.app.data.web.WebImporter
import com.moltobene.app.data.web.WebRecipe
import com.moltobene.app.data.web.YouTube
import com.moltobene.app.ui.components.PageViewerModel
import com.moltobene.app.ui.navigation.EditRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.Locale

/** Höchstzahl der Seiten, die auf einmal gelesen werden – aus der Fotoauswahl wie aus „Teilen mit…“. */
internal const val MAX_PAGES = 6

/** Stand der Texterkennung; [page] zählt ab 1. */
sealed interface RecognitionState {
    data object Idle : RecognitionState
    /** @param percent Fortschritt der ganzen Erkennung (0–100) */
    data class Running(val page: Int, val pageCount: Int, val percent: Int = 0) : RecognitionState
}

/**
 * Seitenübersicht vor der Texterkennung: alle gesammelten Seiten, z. B. aus einer Fotoserie.
 * [areaChosen] je Seite: Für sie wurde ein eigener Bereich gewählt.
 */
data class PageOverview(val pages: List<String>, val areaChosen: List<Boolean>) {
    val canAddMore: Boolean get() = pages.size < MAX_PAGES
}

/** „Bereich auswählen“ für eine Seite der Übersicht; [page] zählt ab 1. */
data class AreaSelection(val page: Int, val pageCount: Int, val frames: List<AreaFrame>, val active: Int) {
    /** Nur ein Rahmen „Alles“ über die ganze Seite – so beginnt jede Seite. */
    val isWholePage: Boolean get() = frames.size == 1 && frames[0] == AreaFrame.WHOLE_PAGE
}

/** Eine gelesene Seite mit dem Bereich, der gelesen wurde. [ref] ist „photo:<Kennung>“ oder „page:<Name>“. */
private data class ReadPage(val ref: String, val area: CropArea) {
    fun encode(): String = ref + "|" + area.encode()

    companion object {
        fun decode(line: String) = ReadPage(line.substringBefore('|'), CropArea.decode(line.substringAfter('|', "")))
    }
}

/** Eine Seite in „Seiten ansehen“: eine schon gespeicherte Originalseite oder eine gerade gelesene Seite. */
private sealed interface ViewerPage {
    data class Stored(val photoId: String) : ViewerPage
    data class Read(val page: ReadPage) : ViewerPage
}

/**
 * Formular zum Hinzufügen und Bearbeiten. Alle Eingaben liegen im SavedStateHandle und überstehen
 * so Drehen, Anrufe und das Beenden der App durch Android. Ein neues Rezept wird zusätzlich still
 * als Entwurf gespeichert, sobald die App in den Hintergrund geht.
 */
class EditViewModel(
    private val handle: SavedStateHandle,
    private val repository: RecipeRepository,
    private val photoStore: PhotoStore,
    private val recognizer: TextRecognizer,
    private val preferences: AppPreferences,
    private val pending: PendingRecognition,
    private val sharedInput: SharedInput,
    private val webImporter: WebImporter,
    private val recipeFiles: RecipeFileReader,
    private val transcriber: Transcriber,
    private val dictation: Dictation,
) : ViewModel() {

    private val route = handle.toRoute<EditRoute>()
    private val routeId: String? = route.id
    val isNew: Boolean = routeId == null

    private val titleField = SavedField(handle, "title", "")
    private val servingsField = SavedField(handle, "servings", "")
    private val servingsUnitField = SavedField(handle, "servingsUnit", "")
    private val ingredientsField = SavedField(handle, "ingredients", "")
    private val stepsField = SavedField(handle, "steps", "")
    private val sourceField = SavedField(handle, "source", "")
    /** Seite in der Quelle, z. B. „47“ (#40). */
    private val sourcePageField = SavedField(handle, "sourcePage", "")
    /** Link zu einem Video des Rezepts, z. B. auf YouTube – getrennt von der Quelle. */
    private val videoField = SavedField(handle, "video", "")
    /** Schlagwörter (#57) als Text, siehe [TagCodec]. */
    private val tagsField = SavedField(handle, "tags", "")

    /** Vorschläge für Schlagwörter aus Kategorien und Stichwörtern einer übernommenen Seite (eines je Zeile); nie automatisch gesetzt. */
    private val suggestedTagsField = SavedField(handle, "suggested_tags", "")

    /** Angezeigte Namen der mitgelieferten Schlagwörter in allen Sprachen der App; setzt der Bildschirm (zum Erkennen von „Dessert“, „Hauptgerichte“ …). */
    var tagLabelSets: List<Map<String, String>> = emptyList()
    /** Bei der Texterkennung gefundene Seitenzahl – als Vorschlag für „Seite“. */
    private val suggestedPageField = SavedField(handle, "suggestedPage", "")
    private val notesField = SavedField(handle, "notes", "")
    /** Vollständiger erkannter Text; wird als Originaltext gespeichert, damit nichts verloren geht. */
    private val recognizedTextField = SavedField(handle, "recognizedText", "")
    /** Sprache des Rezepts; durch die Texterkennung nur gesetzt, wenn sie eindeutig erkannt wurde (#42). */
    private val languageField = SavedField<String?>(handle, "language", null)
    /** In „Bereich auswählen“ gewählte Sprache des Textes; null = automatisch erkennen. */
    private val languageChoiceField = SavedField<String?>(handle, "languageChoice", null)

    /** Zeiten in Minuten, eingetippt oder aus einer Übernahme (#55), 0 = keine Angabe. */
    private val prepMinutesField = SavedField(handle, "prepMinutes", 0)
    private val totalMinutesField = SavedField(handle, "totalMinutes", 0)
    private val startPromptShownField = SavedField(handle, "startPromptShown", false)
    /** Der Inhalt aus „Teilen mit…“ wurde übernommen – nach dem Drehen nicht noch einmal. */
    private val sharedTakenField = SavedField(handle, "sharedTaken", false)
    /**
     * Nach einer Übernahme bleibt der Hinweis zum Prüfen bis zum Speichern sichtbar:
     * [CHECK_RECOGNIZED] nach der Texterkennung, [CHECK_TEXT] nach „Aus Text übernehmen“, sonst leer.
     */
    private val checkHintField = SavedField(handle, "checkHintKind", "")
    /** Meldung zum Übernehmen, die stehen bleibt, bis sie geschlossen wird (#90): Text-Ressource als Zahl, leer = keine. */
    private val problemField = SavedField(handle, "importProblem", "")

    /** Der Link, der zuletzt nicht geladen werden konnte, für „Erneut versuchen“; leer = nichts zu wiederholen. */
    private val retryUrlField = SavedField(handle, "importRetryUrl", "")
    /** Links aus einer Videobeschreibung, die zur Auswahl stehen, einer je Zeile; leer, wenn es keine gibt. */
    private val videoLinksField = SavedField(handle, "videoRecipeLinks", "")
    /**
     * Titel, Portionen, Zutaten und Schritte vor und nach dem Übernehmen einer Videobeschreibung (siehe [snapshot]):
     * Solange danach nichts geändert wurde, ersetzt das Rezept der verlinkten Seite, was aus der Beschreibung kam.
     */
    private val videoBeforeField = SavedField(handle, "videoBefore", "")
    private val videoAfterField = SavedField(handle, "videoAfter", "")
    /** Seiten für „Bereich auswählen“ und die laufende Erkennung, eine je Zeile: „photo:<Kennung>“ oder „page:<Name>“. */
    private val areaPagesField = SavedField(handle, "areaPages", "")
    /** Rahmen je Seite (#39), Seiten getrennt mit „;“ – siehe [AreaFrame.encodeAll]. */
    private val areaListField = SavedField(handle, "areaList", "")
    private val areaIndexField = SavedField(handle, "areaIndex", 0)
    /** Für eine Seite der Übersicht wird gerade der Bereich gewählt. */
    private val areaEditingField = SavedField(handle, "areaEditing", false)
    /** Rahmen der aktuellen Seite, der gerade bearbeitet wird. */
    private val areaFrameField = SavedField(handle, "areaFrame", 0)
    /** Kennung, unter der die kopierten Seiten und ein Ergebnis der Erkennung als Dateien liegen (#37). */
    private val sessionField = SavedField<String?>(handle, "recognitionSession", null)
    /** Die Erkennung läuft; Seiten und Bereiche bleiben, bis ihr Ergebnis im Rezept steht. */
    private val recognitionStartedField = SavedField(handle, "recognitionStarted", false)
    /** Gelesene Seiten dieses Formulars (#38), eine je Zeile – zum Prüfen und als mögliche Originalseiten. */
    private val readPagesField = SavedField(handle, "readPages", "")
    /** Schon gespeicherte Originalseiten des Rezepts, eine Kennung je Zeile, und ihr Stand beim Öffnen. */
    private val pageIdsField = SavedField(handle, "pageIds", "")
    private val originalPageIdsField = SavedField(handle, "originalPageIds", "")
    /** Vor dem Speichern wird gefragt, ob die gelesenen Seiten als Originalseiten bleiben. */
    private val askKeepPagesField = SavedField(handle, "askKeepPages", false)
    private val photoIdField = SavedField<String?>(handle, "photoId", null)
    private val originalPhotoIdField = SavedField<String?>(handle, "originalPhotoId", null)
    /** Steht von Anfang an fest, damit der Entwurf auch nach dem Beenden durch Android dieselbe Kennung behält. */
    private val draftIdField = SavedField<String?>(handle, "draftId", null).apply {
        if (isNew && value == null) value = RecipeIds.newId()
    }
    private val dirtyField = SavedField(handle, "dirty", false)
    private val loadedField = SavedField(handle, "loaded", routeId == null)

    var title: String
        get() = titleField.value
        set(value) {
            titleField.value = value
            titleError = false
            dirtyField.value = true
        }
    var servings: String
        get() = servingsField.value
        set(value) = change(servingsField, value)
    var servingsUnit: String
        get() = servingsUnitField.value
        set(value) = change(servingsUnitField, value)
    /** Zeiten als Eingabe in Minuten; leer heißt: keine Angabe. */
    var prepMinutes: String
        get() = minutesText(prepMinutesField.value)
        set(value) = changeMinutes(prepMinutesField, value)
    var totalMinutes: String
        get() = minutesText(totalMinutesField.value)
        set(value) = changeMinutes(totalMinutesField, value)

    private fun minutesText(minutes: Int): String = if (minutes > 0) minutes.toString() else ""

    private fun changeMinutes(field: SavedField<Int>, value: String) {
        if (value.length > MAX_MINUTES_LENGTH || value.any { !it.isDigit() }) return
        field.value = value.toIntOrNull() ?: 0
        dirtyField.value = true
    }

    var ingredients: String
        get() = ingredientsField.value
        set(value) = change(ingredientsField, value)
    var steps: String
        get() = stepsField.value
        set(value) = change(stepsField, value)
    var source: String
        get() = sourceField.value
        set(value) = change(sourceField, value)
    var sourcePage: String
        get() = sourcePageField.value
        set(value) = change(sourcePageField, value)

    /** Die gewählten Schlagwörter (#57), mitgelieferte und eigene. */
    val tags: List<Tag> get() = TagCodec.decode(tagsField.value)

    /** Wählt ein mitgeliefertes Schlagwort oder hebt die Wahl auf. */
    fun toggleTag(tag: Tag) {
        val current = tags
        val updated = if (current.any { it.name == tag.name }) current.filterNot { it.name == tag.name } else current + tag
        change(tagsField, TagCodec.encode(updated))
    }

    /** Fügt ein eigenes Schlagwort hinzu; meint es ein mitgeliefertes ([labels]), wird dieses gewählt. */
    fun addCustomTag(text: String, labels: Map<String, String>) {
        val tag = PredefinedTags.resolve(text, labels)
        if (tag.name.isEmpty() || tag.name.length > TagCodec.MAX_NAME) return
        val current = tags
        if (current.size >= TagCodec.MAX_TAGS || current.any { it.name.equals(tag.name, ignoreCase = true) }) return
        change(tagsField, TagCodec.encode(current + tag))
    }

    fun removeTag(tag: Tag) {
        change(tagsField, TagCodec.encode(tags.filterNot { it.name == tag.name }))
    }

    /** Meint [text] ein mitgeliefertes Schlagwort (Kennung oder Name in einer Sprache der App), wird dieses gewählt. */
    private fun resolveTag(text: String): Tag {
        for (labels in tagLabelSets) {
            val tag = PredefinedTags.resolve(text, labels)
            if (tag.predefinedKey != null) return tag
        }
        return PredefinedTags.resolve(text)
    }

    private fun addTag(tag: Tag) {
        if (tag.name.isEmpty() || tag.name.length > TagCodec.MAX_NAME) return
        val current = tags
        if (current.size >= TagCodec.MAX_TAGS || current.any { it.name.equals(tag.name, ignoreCase = true) }) return
        change(tagsField, TagCodec.encode(current + tag))
    }

    /** Vorschläge der übernommenen Seite, die noch nicht gewählt sind (#57); antippen wählt, nie automatisch. */
    val suggestedTags: List<String>
        get() {
            val chosen = tags.map { it.name.lowercase() }.toSet()
            return suggestedTagsField.value.lines().filter { it.isNotBlank() && resolveTag(it).name.lowercase() !in chosen }
        }

    /** Wählt einen Vorschlag; er verschwindet aus der Liste. */
    fun addSuggestedTag(text: String) {
        addTag(resolveTag(text))
        suggestedTagsField.value = suggestedTagsField.value.lines().filterNot { it == text }.joinToString("\n")
    }

    var video: String
        get() = videoField.value
        set(value) = change(videoField, value)

    /** Bei einem Link gibt es keine Seite. */
    val sourceIsLink: Boolean get() = RecipeText.isWebLink(source.trim())

    /** Zuletzt genutzte Bücher aus der Sammlung; nach einer Texterkennung als Vorschlag für die Quelle (#40). */
    private var recentSources by mutableStateOf<List<String>>(emptyList())

    /** Vorschläge für „Quelle“ – nur nach einer Texterkennung und solange noch keine Quelle eingetragen ist. */
    val sourceSuggestions: List<String>
        get() = if (showCheckHint && source.isBlank()) recentSources else emptyList()

    /** Vorschlag für „Seite“: die erkannte Seitenzahl, solange noch keine Seite eingetragen ist. */
    val pageSuggestion: String?
        get() = suggestedPageField.value.takeIf { it.isNotEmpty() && sourcePage.isBlank() && !sourceIsLink }

    fun takeSourceSuggestion(name: String) {
        source = name
    }

    fun takePageSuggestion() {
        pageSuggestion?.let { sourcePage = it }
    }

    private fun loadSourceSuggestions() {
        viewModelScope.launch {
            recentSources = runCatching { repository.recentSourceNames() }.getOrDefault(emptyList())
        }
    }
    var notes: String
        get() = notesField.value
        set(value) = change(notesField, value)

    /**
     * Sprache des Rezepts (#62), z. B. „de“; null heißt: beim Speichern am Text erkennen. Wichtig für Portionen
     * umrechnen und den Umschalter „DE | EN“.
     */
    val language: String? get() = languageField.value

    fun changeLanguage(language: String?) = change(languageField, language?.takeIf { it in TextLanguage.SUPPORTED })

    val photoFile: File? get() = photoIdField.value?.let { photoStore.photoFile(it) }
    val hasPhoto: Boolean get() = photoIdField.value != null
    val recognizedText: String get() = recognizedTextField.value
    val showCheckHint: Boolean get() = checkHintField.value.isNotEmpty()

    /** Meldung zum Übernehmen als Karte (Fehler, nichts gefunden); bleibt, bis sie geschlossen oder neu übernommen wird. */
    val problem: Int? get() = problemField.value.toIntOrNull()
    val canRetryImport: Boolean get() = retryUrlField.value.isNotEmpty()

    fun dismissProblem() {
        problemField.value = ""
        retryUrlField.value = ""
    }

    /** Versucht den zuletzt nicht geladenen Link noch einmal. */
    fun retryImport() {
        val url = retryUrlField.value
        dismissProblem()
        if (url.isNotEmpty()) importLink(url)
    }

    private fun reportProblem(@StringRes text: Int, retryUrl: String? = null) {
        problemField.value = text.toString()
        retryUrlField.value = retryUrl.orEmpty()
    }

    /** Text des Hinweises zum Prüfen – nach der Texterkennung geht es um Lesefehler, sonst um die Aufteilung. */
    val checkHint: Int? get() = when (checkHintField.value) {
        CHECK_RECOGNIZED -> R.string.ocr_done
        CHECK_TEXT -> R.string.text_done
        CHECK_LINK -> R.string.link_done
        CHECK_LINK_TEXT -> R.string.link_text_done
        CHECK_FILE -> R.string.file_done
        CHECK_VIDEO -> R.string.video_done
        CHECK_AUDIO -> R.string.audio_done
        else -> null
    }

    /** Links aus der Videobeschreibung zur Auswahl, der wahrscheinlichste zuerst; geladen wird nur der gewählte. */
    val videoRecipeLinks: List<String> get() = videoLinksField.value.lines().filter { it.isNotEmpty() }
    val askKeepPages: Boolean get() = askKeepPagesField.value
    val isDirty: Boolean get() = dirtyField.value

    var titleError by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(!loadedField.value)
        private set
    var isProcessingPhoto by mutableStateOf(false)
        private set
    var isSaving by mutableStateOf(false)
        private set
    var recognition by mutableStateOf<RecognitionState>(RecognitionState.Idle)
        private set
    val isRecognizing: Boolean get() = recognition is RecognitionState.Running

    /** Android hat die App während der Erkennung beendet; sie lässt sich mit denselben Seiten wiederholen. */
    var recognitionInterrupted by mutableStateOf(false)
        private set

    /**
     * Eine Seite wird geladen (#55) oder eine Rezeptdatei gelesen (#54): der Text dazu, sonst null.
     * „Abbrechen“ beendet das sofort.
     */
    var importing by mutableStateOf<Int?>(null)
        private set
    val isImporting: Boolean get() = importing != null
    private var importJob: Job? = null

    /** Foto der Seite, deren Bereich gerade gewählt wird; null, solange es lädt. */
    var areaPreview by mutableStateOf<Bitmap?>(null)
        private set
    var areaPreviewFailed by mutableStateOf(false)
        private set
    private var previewJob: Job? = null

    /** „Seiten ansehen“ (#38): gespeicherte Originalseiten und die gerade gelesenen Seiten. */
    val viewer = PageViewerModel(viewModelScope) { index -> loadViewerPage(index) }

    /** Das Rezeptfoto als Vollbild, ganz und zum Vergrößern. */
    val photoViewer = PageViewerModel(viewModelScope) {
        val photo = photoFile ?: throw IOException("Foto fehlt")
        photoStore.loadPage(Uri.fromFile(photo), CropArea.WHOLE_PAGE)
    }

    /** Anzahl der Seiten in „Seiten ansehen“. */
    val pageCount: Int get() = viewerPages().size

    /** Gesammelte Seiten vor der Texterkennung; null, wenn keine da sind oder gerade ein Bereich gewählt wird. */
    val pageOverview: PageOverview?
        get() {
            val pages = areaPages()
            if (pages.isEmpty() || recognitionStartedField.value || areaEditingField.value) return null
            return PageOverview(pages, pageFrames(pages.size).map { it != listOf(AreaFrame.WHOLE_PAGE) })
        }

    /** Vorschaubilder der Seitenübersicht, je Seite; fehlt eines, lädt es noch oder ließ sich nicht laden. */
    val pageThumbnails = mutableStateMapOf<String, Bitmap>()
    /** Seiten, deren Vorschaubild sich nicht laden ließ. */
    val failedThumbnails = mutableStateMapOf<String, Boolean>()
    /** Seiten, deren Vorschaubild gerade geladen wird – damit keines doppelt lädt. */
    private val loadingThumbnails = mutableSetOf<String>()

    /** Läuft gerade „Bereich auswählen“ für eine Seite? */
    val areaSelection: AreaSelection?
        get() {
            val pages = areaPages()
            if (pages.isEmpty() || recognitionStartedField.value || !areaEditingField.value) return null
            val index = areaIndexField.value.coerceIn(0, pages.lastIndex)
            val frames = pageFrames(pages.size)[index]
            return AreaSelection(index + 1, pages.size, frames, areaFrameField.value.coerceIn(0, frames.lastIndex))
        }

    /** Meldung für die Meldungsleiste (Text-Ressource), wird nach dem Anzeigen zurückgesetzt. */
    var message by mutableStateOf<Int?>(null)

    /** Gespeichert oder verworfen – danach wird nichts mehr automatisch gespeichert. */
    private var finished = false

    /** Die App ist nicht sichtbar; Android kann sie jederzeit beenden. */
    private var inBackground = false

    /**
     * Aufräumen nach einer Erkennung, die im Hintergrund zu Ende ging. Der zuletzt von Android
     * gesicherte Stand kennt sie noch – beendet Android die App, wird sie damit fortgesetzt.
     * Erst wenn die App wieder sichtbar ist, werden Ergebnisdatei und ungelesene Seiten gelöscht.
     */
    private var cleanUpWhenVisible: (suspend () -> Unit)? = null

    init {
        if (!loadedField.value && routeId != null) load(routeId)
        if (checkHintField.value.isNotEmpty()) loadSourceSuggestions()
        if (route.fromShare && !sharedTakenField.value) takeShared()
        when {
            // Android hat die App während der Erkennung beendet.
            recognitionStartedField.value -> resumeRecognition()
            // Nach dem Beenden der App durch Android geht es an derselben Stelle weiter.
            areaPages().isNotEmpty() -> if (areaEditingField.value) loadAreaPreview() else loadThumbnails()
        }
    }

    private fun <T> change(field: SavedField<T>, value: T) {
        field.value = value
        dirtyField.value = true
    }

    private fun load(id: String) {
        viewModelScope.launch {
            val recipe = runCatching { repository.getRecipe(id) }.getOrNull()
            if (recipe != null) {
                titleField.value = recipe.title
                servingsField.value = recipe.servings?.toString().orEmpty()
                servingsUnitField.value = recipe.servingsUnit.orEmpty()
                ingredientsField.value = RecipeText.formatIngredients(recipe.ingredients)
                stepsField.value = RecipeText.formatSteps(recipe.steps)
                sourceField.value = RecipeText.formatSource(recipe.source)
                sourcePageField.value = recipe.source?.page.orEmpty()
                videoField.value = recipe.videoUrl.orEmpty()
                tagsField.value = TagCodec.encode(recipe.tags)
                notesField.value = recipe.notes
                photoIdField.value = recipe.photoIds.firstOrNull()
                originalPhotoIdField.value = recipe.photoIds.firstOrNull()
                pageIdsField.value = recipe.pageIds.joinToString("\n")
                originalPageIdsField.value = pageIdsField.value
                recognizedTextField.value = recipe.originalText.orEmpty()
                languageField.value = recipe.language
                prepMinutesField.value = recipe.prepMinutes ?: 0
                totalMinutesField.value = recipe.totalMinutes ?: 0
            }
            loadedField.value = true
            isLoading = false
        }
    }

    fun cameraUri(): Uri = photoStore.cameraUri()

    fun onPhotoPicked(uri: Uri) = importPhoto { photoStore.importFromUri(uri) }

    fun onCameraResult(success: Boolean) {
        if (success) importPhoto { photoStore.importCameraPhoto() }
    }

    /** „Aus Foto übernehmen“ in der Sammlung: Die Auswahl der Fotos erscheint beim ersten Öffnen von selbst. */
    fun takeStartPrompt(): Boolean {
        if (!route.fromPhoto || startPromptShownField.value) return false
        startPromptShownField.value = true
        return true
    }

    /** Nimmt das Rezeptfoto in die Seitenübersicht auf. */
    fun recognizeRecipePhoto() {
        val photoId = photoIdField.value ?: return
        if (isRecognizing) return
        ensureSession()
        addPages(listOf(PAGE_PHOTO + photoId))
    }

    /** „Aus Text übernehmen“ in der Sammlung: Das Feld für den Text erscheint beim ersten Öffnen von selbst. */
    fun takeTextPrompt(): Boolean {
        if (!route.fromText || startPromptShownField.value) return false
        startPromptShownField.value = true
        return true
    }

    /** „Aus Link übernehmen“ in der Sammlung: Das Feld für den Link erscheint beim ersten Öffnen von selbst. */
    fun takeLinkPrompt(): Boolean {
        if (!route.fromLink || startPromptShownField.value) return false
        startPromptShownField.value = true
        return true
    }

    /** „Aus Datei übernehmen“ in der Sammlung: Die Dateiauswahl erscheint beim ersten Öffnen von selbst. */
    fun takeFilePrompt(): Boolean {
        if (!route.fromFile || startPromptShownField.value) return false
        startPromptShownField.value = true
        return true
    }

    /** „Aus Audio übernehmen“ in der Sammlung: Die Dateiauswahl erscheint beim ersten Öffnen von selbst. */
    fun takeAudioPrompt(): Boolean {
        if (!route.fromAudio || startPromptShownField.value) return false
        startPromptShownField.value = true
        return true
    }

    /**
     * „Aus Audio übernehmen“ (Beta): Die Sprache in einer Audiodatei (Sprachnachricht, eigene Aufnahme …) wird auf dem
     * Handy erkannt und wie Text aus „Aus Text übernehmen“ aufgeteilt; der erkannte Text bleibt vollständig als übernommener
     * Text erhalten. Die Datei wird nur gelesen, nie kopiert oder gespeichert.
     */
    fun importAudio(uri: Uri) {
        if (isImporting || isRecognizing) return
        dismissProblem()
        if (!transcriber.isAvailable()) {
            reportProblem(R.string.audio_no_pack)
            return
        }
        importing = R.string.audio_transcribing
        importJob = viewModelScope.launch {
            try {
                val text = SpokenRecipe.text(transcriber.transcribe(uri))
                if (text.isBlank()) {
                    reportProblem(R.string.audio_nothing)
                } else {
                    importText(text)
                    checkHintField.value = CHECK_AUDIO
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TranscribeException) {
                reportProblem(
                    when (e.problem) {
                        TranscribeException.Problem.NO_PACK -> R.string.audio_no_pack
                        TranscribeException.Problem.UNSUPPORTED -> R.string.audio_unsupported
                        TranscribeException.Problem.TOO_LONG -> R.string.audio_too_long
                        TranscribeException.Problem.LOW_MEMORY -> R.string.audio_low_memory
                        TranscribeException.Problem.FAILED -> R.string.audio_error
                    },
                )
            } catch (e: Exception) {
                reportProblem(R.string.audio_error)
            } finally {
                importing = null
                importJob = null
                saveDraft()
            }
        }
    }

    /** „Aufnehmen“ (Rezept einsprechen, Beta): Zustand des Zuhörens für die Oberfläche. */
    val dictationState: kotlinx.coroutines.flow.StateFlow<DictationState> get() = dictation.state

    /** „Aufnehmen“ in der Hinzufügen-Seite: Das Aufnahmefenster erscheint beim ersten Öffnen von selbst. */
    fun takeSpeechPrompt(): Boolean {
        if (!route.fromSpeech || startPromptShownField.value) return false
        startPromptShownField.value = true
        return true
    }

    /** Beginnt zuzuhören; die Berechtigung „Mikrofon“ muss erteilt sein. Ohne Erkennungspaket gibt es eine Meldung. */
    fun startDictation() {
        if (isImporting || isRecognizing) return
        dismissProblem()
        if (!dictation.isAvailable()) {
            reportProblem(R.string.dictation_no_pack)
            return
        }
        dictation.start()
    }

    /**
     * „Fertig“: Was gesprochen wurde, wird wie bei „Aus Audio übernehmen“ aufgeteilt und als Entwurf übernommen; der erkannte
     * Text bleibt vollständig als übernommener Text erhalten. Es wird nichts aufgenommen oder gespeichert.
     */
    fun finishDictation() {
        dictation.finish { lines ->
            val text = SpokenRecipe.text(lines)
            if (text.isBlank()) {
                reportProblem(R.string.dictation_nothing)
            } else {
                importText(text)
                checkHintField.value = CHECK_AUDIO
                saveDraft()
            }
        }
    }

    fun cancelDictation() = dictation.cancel()

    /** Das Zuhören ist gescheitert: ehrliche Meldung und zurück in den Ausgangszustand. */
    fun onDictationFailed(problem: VoiceProblem) {
        reportProblem(
            when (problem) {
                VoiceProblem.NO_PACK -> R.string.dictation_no_pack
                VoiceProblem.MICROPHONE -> R.string.voice_error_microphone
                VoiceProblem.LOW_MEMORY -> R.string.voice_error_memory
                VoiceProblem.OTHER -> R.string.voice_error_other
            },
        )
        dictation.cancel()
    }

    /** Vorbelegung für „Aus Link übernehmen“: der Link aus „Quelle“, z. B. für einen neuen Versuch ohne Netz. */
    val linkForImport: String get() = source.trim().takeIf { RecipeText.isWebLink(it) }.orEmpty()

    /**
     * Inhalt aus „Teilen mit…“ bzw. „Öffnen mit…“: Bilder (#46) werden gleich kopiert und kommen in die
     * Seitenübersicht, Text wird wie bei „Aus Text übernehmen“ aufgeteilt, eine Rezeptdatei (#54) gelesen.
     */
    private fun takeShared() {
        sharedTakenField.value = true
        when (val content = sharedInput.take()) {
            is SharedContent.Photos -> recognizePhotos(content.uris)
            is SharedContent.Text -> importText(content.shared.text, content.shared.subject)
            is SharedContent.RecipeFile -> importFile(content.uri)
            null -> Unit
        }
    }

    /** Nimmt ausgewählte Fotos in der gewählten Reihenfolge in die Seitenübersicht auf (höchstens [MAX_PAGES] Seiten). */
    fun recognizePhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val room = MAX_PAGES - areaPages().size
        if (uris.size > room) message = R.string.share_too_many
        val taken = uris.take(room.coerceAtLeast(0))
        if (taken.isNotEmpty()) keepPages { session -> taken.map { pending.keepPage(session, it) } }
    }

    /**
     * Fotoserie: true, wenn sich die Kamera gleich wieder für die nächste Seite öffnen soll. Die Oberfläche öffnet
     * sie und ruft [cameraReopened] auf. „Zurück“ in der Kamera beendet die Serie, ebenso die Höchstzahl der Seiten.
     */
    var openCameraAgain by mutableStateOf(false)
        private set

    fun cameraReopened() {
        openCameraAgain = false
    }

    /** Nimmt ein gerade aufgenommenes Foto in die Seitenübersicht auf; danach öffnet sich die Kamera für die nächste Seite. */
    fun onRecognitionCameraResult(success: Boolean) {
        if (success && areaPages().size < MAX_PAGES) {
            keepPages(continueSeries = true) { session -> listOf(pending.keepCameraPage(session)) }
        }
    }

    /**
     * Legt die Seiten sofort als eigene Dateien ab – die Leseerlaubnis der Fotoauswahl gilt nur vorübergehend –
     * und nimmt sie in die Seitenübersicht auf. Mit [continueSeries] öffnet sich danach die Kamera wieder.
     */
    private fun keepPages(continueSeries: Boolean = false, block: suspend (session: String) -> List<String>) {
        if (isRecognizing || isProcessingPhoto) return
        val session = ensureSession()
        viewModelScope.launch {
            isProcessingPhoto = true
            try {
                val names = block(session)
                addPages(names.map { PAGE_KEPT + it })
                // Erst jetzt: Die Kamera schreibt jedes Foto in dieselbe Datei, das vorige ist nun kopiert.
                if (continueSeries && areaPages().size < MAX_PAGES) openCameraAgain = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = R.string.area_load_error
            } finally {
                isProcessingPhoto = false
            }
        }
    }

    /** Alle Seiten dieses Formulars liegen unter einer Kennung; gelöscht wird beim Speichern oder Verwerfen. */
    private fun ensureSession(): String = sessionField.value ?: pending.newSession().also { sessionField.value = it }

    /** Ändert die Rahmen der aktuellen Seite. */
    private fun changeFrames(transform: (List<AreaFrame>) -> List<AreaFrame>) {
        val pages = areaPages()
        if (pages.isEmpty()) return
        val all = pageFrames(pages.size).toMutableList()
        val page = areaIndexField.value.coerceIn(0, pages.lastIndex)
        all[page] = transform(all[page]).ifEmpty { listOf(AreaFrame.WHOLE_PAGE) }
        areaListField.value = all.joinToString(";") { AreaFrame.encodeAll(it) }
    }

    fun changeFrameArea(index: Int, area: CropArea) = changeFrames { frames ->
        frames.mapIndexed { i, frame -> if (i == index) frame.copy(area = area) else frame }
    }

    fun selectFrame(index: Int) {
        areaFrameField.value = index
    }

    /** Was im gerade bearbeiteten Rahmen steht. */
    fun changeFrameKind(kind: AreaKind) {
        val active = areaSelection?.active ?: return
        changeFrames { frames -> frames.mapIndexed { i, frame -> if (i == active) frame.copy(kind = kind) else frame } }
    }

    /** „Bereich hinzufügen“: ein weiterer Rahmen, z. B. für die zweite Spalte. */
    fun addFrame() {
        val frames = areaSelection?.frames ?: return
        changeFrames { it + AreaFrame.next(it) }
        areaFrameField.value = frames.size
    }

    fun removeFrame() {
        val selection = areaSelection ?: return
        if (selection.frames.size <= 1) return
        changeFrames { frames -> frames.filterIndexed { i, _ -> i != selection.active } }
        areaFrameField.value = (selection.active - 1).coerceAtLeast(0)
    }

    /** „Ganze Seite“: wieder ein Rahmen „Alles“ über die ganze Seite. */
    fun resetArea() {
        changeFrames { listOf(AreaFrame.WHOLE_PAGE) }
        areaFrameField.value = 0
    }

    /** Gewählte Sprache des Textes; null = automatisch erkennen. */
    val languageChoice: String? get() = languageChoiceField.value

    fun chooseLanguage(language: String?) {
        languageChoiceField.value = language?.takeIf { it in TextLanguage.SUPPORTED }
    }

    /** „Bereich wählen“ für eine Seite der Übersicht. */
    fun editArea(index: Int) {
        val pages = areaPages()
        if (index !in pages.indices || isRecognizing) return
        areaIndexField.value = index
        areaFrameField.value = 0
        areaEditingField.value = true
        loadAreaPreview()
    }

    /** Zurück zur Seitenübersicht; die gewählten Rahmen bleiben. */
    fun closeAreaSelection() {
        areaEditingField.value = false
        previewJob?.cancel()
        areaPreview = null
        areaPreviewFailed = false
        loadThumbnails()
    }

    /** Entfernt eine Seite aus der Übersicht; ohne Seiten geht es zurück zum Formular. */
    fun removePage(index: Int) {
        val pages = areaPages()
        if (index !in pages.indices || isRecognizing) return
        if (pages.size == 1) {
            finishRun(read = false)
            return
        }
        val ref = pages[index]
        val frames = pageFrames(pages.size).filterIndexed { i, _ -> i != index }
        areaPagesField.value = pages.filterIndexed { i, _ -> i != index }.joinToString("\n")
        areaListField.value = frames.joinToString(";") { AreaFrame.encodeAll(it) }
        pageThumbnails.remove(ref)
        failedThumbnails.remove(ref)
        val session = sessionField.value
        if (session != null && ref.startsWith(PAGE_KEPT)) {
            viewModelScope.launch { runCatching { pending.deletePages(session, listOf(ref.removePrefix(PAGE_KEPT))) } }
        }
    }

    /** „Text erkennen“: liest alle Seiten der Übersicht in einem Durchgang. */
    fun recognizePages() {
        if (areaPages().isEmpty() || isRecognizing) return
        // Seiten und Bereiche bleiben gespeichert, bis das Ergebnis im Rezept steht.
        recognitionStartedField.value = true
        areaEditingField.value = false
        previewJob?.cancel()
        areaPreview = null
        startRecognition()
    }

    /** Seitenübersicht abbrechen: Es wird nichts gelesen, die kopierten Seiten werden gelöscht. */
    fun cancelPages() = finishRun(read = false)

    /**
     * Nach einem Fehler (#50) zurück zur Seitenübersicht: Seiten und Bereiche bleiben, „Text erkennen“ lässt sich
     * wiederholen, z. B. nachdem andere Apps geschlossen oder Seiten entfernt wurden.
     */
    private fun backToPages() {
        recognitionStartedField.value = false
        recognitionInterrupted = false
        loadThumbnails()
    }

    /** „Erneut erkennen“ nach einer Unterbrechung: dieselben Seiten mit denselben Bereichen lesen. */
    fun retryRecognition() {
        if (recognitionInterrupted) startRecognition()
    }

    /** Eine unterbrochene Erkennung verwerfen; ihre Seiten werden gelöscht. */
    fun discardRecognition() = finishRun(read = false)

    /** Hängt Seiten an die Übersicht an; jede beginnt mit der ganzen Seite. Doppelte und überzählige fallen weg. */
    private fun addPages(refs: List<String>) {
        val existing = areaPages()
        val added = refs.filter { it !in existing }.distinct().take(MAX_PAGES - existing.size)
        val dropped = refs.filter { it !in added && it !in existing && it.startsWith(PAGE_KEPT) }
        val session = sessionField.value
        if (session != null && dropped.isNotEmpty()) {
            viewModelScope.launch { runCatching { pending.deletePages(session, dropped.map { it.removePrefix(PAGE_KEPT) }) } }
        }
        if (added.isEmpty()) return
        val frames = pageFrames(existing.size) + added.map { listOf(AreaFrame.WHOLE_PAGE) }
        areaPagesField.value = (existing + added).joinToString("\n")
        areaListField.value = frames.joinToString(";") { AreaFrame.encodeAll(it) }
        areaEditingField.value = false
        recognitionStartedField.value = false
        loadThumbnails()
    }

    /** Lädt die fehlenden Vorschaubilder der Seitenübersicht, klein, damit auch sechs Seiten wenig Speicher brauchen. */
    private fun loadThumbnails() {
        areaPages().filter { it !in pageThumbnails && it !in failedThumbnails && it !in loadingThumbnails }.forEach { ref ->
            loadingThumbnails += ref
            viewModelScope.launch {
                try {
                    val thumbnail = photoStore.loadPreview(pageUri(ref), THUMBNAIL_EDGE)
                    // Wurde die Seite inzwischen entfernt, wird das Bild nicht mehr gebraucht.
                    if (ref in areaPages()) pageThumbnails[ref] = thumbnail
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (ref in areaPages()) failedThumbnails[ref] = true
                } finally {
                    loadingThumbnails -= ref
                }
            }
        }
    }

    /**
     * Beendet „Bereich auswählen“ bzw. eine Erkennung. Wurden die Seiten gelesen ([read]), kommen sie zu den
     * gelesenen Seiten, sonst werden die kopierten gelöscht. Im Hintergrund wird erst aufgeräumt, wenn die App
     * wieder sichtbar ist (siehe [cleanUpWhenVisible]).
     */
    private fun finishRun(read: Boolean) {
        previewJob?.cancel()
        val pages = areaPages()
        val frames = pageFrames(pages.size)
        if (read) {
            // Als Seite (und Originalseite) gilt, was alle Rahmen zusammen umfassen.
            val newPages = pages.mapIndexed { index, ref -> ReadPage(ref, boundsOf(frames[index].map { it.area })) }
            val kept = readPages().filter { old -> newPages.none { it.ref == old.ref } }
            readPagesField.value = (kept + newPages).joinToString("\n") { it.encode() }
        }
        areaPagesField.value = ""
        areaListField.value = ""
        areaIndexField.value = 0
        areaFrameField.value = 0
        areaEditingField.value = false
        pageThumbnails.clear()
        failedThumbnails.clear()
        recognitionStartedField.value = false
        recognitionInterrupted = false
        areaPreview = null
        areaPreviewFailed = false
        val session = sessionField.value ?: return
        val unread = if (read) emptyList() else pages.filter { it.startsWith(PAGE_KEPT) }.map { it.removePrefix(PAGE_KEPT) }
        val cleanUp: suspend () -> Unit = {
            runCatching { pending.deletePages(session, unread) }
            runCatching { pending.deleteResult(session) }
        }
        if (inBackground) cleanUpWhenVisible = cleanUp else viewModelScope.launch { cleanUp() }
    }

    private fun areaPages(): List<String> = areaPagesField.value.lines().filter { it.isNotEmpty() }

    /** Rahmen je Seite; fehlt etwas, die ganze Seite. */
    private fun pageFrames(count: Int): List<List<AreaFrame>> {
        val saved = areaListField.value.split(';').map { AreaFrame.decodeAll(it) }
        return List(count) { saved.getOrElse(it) { listOf(AreaFrame.WHOLE_PAGE) } }
    }

    private fun readPages(): List<ReadPage> = readPagesField.value.lines().filter { it.isNotEmpty() }.map { ReadPage.decode(it) }

    private fun storedPageIds(): List<String> = pageIdsField.value.lines().filter { it.isNotEmpty() }

    /** Adresse einer Seite: das Rezeptfoto oder eine kopierte Seite. */
    private fun pageUri(ref: String): Uri {
        val session = sessionField.value
        return when {
            ref.startsWith(PAGE_PHOTO) -> Uri.fromFile(photoStore.photoFile(ref.removePrefix(PAGE_PHOTO)))
            ref.startsWith(PAGE_KEPT) && session != null -> pending.pageUri(session, ref.removePrefix(PAGE_KEPT))
            else -> throw IOException("Seite nicht lesbar")
        }
    }

    private fun loadAreaPreview() {
        val page = areaPages().getOrNull(areaIndexField.value) ?: return
        previewJob?.cancel()
        areaPreview = null
        areaPreviewFailed = false
        previewJob = viewModelScope.launch {
            try {
                areaPreview = photoStore.loadPreview(pageUri(page))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                areaPreviewFailed = true
            }
        }
    }

    /**
     * Nach dem Beenden durch Android: Wurde die Erkennung im Hintergrund noch fertig, wird ihr Ergebnis
     * übernommen; sonst lässt sie sich mit „Erneut erkennen“ wiederholen.
     */
    private fun resumeRecognition() {
        val session = sessionField.value
        viewModelScope.launch {
            val saved = session?.let { runCatching { pending.loadResult(it) }.getOrNull() }
            if (saved != null) {
                applyResult(saved)
                finishRun(read = true)
            } else {
                recognitionInterrupted = true
            }
        }
    }

    /**
     * Liest die Seiten der Erkennung, jeweils nur die Rahmen. Ein Rahmen „Alles“ liest nicht noch einmal,
     * was schon in einem bezeichneten Rahmen derselben Seite liegt – so entsteht nichts doppelt.
     */
    private fun startRecognition() {
        val refs = areaPages()
        if (refs.isEmpty() || isRecognizing) return
        val frames = pageFrames(refs.size)
        val pages = refs.mapIndexed { index, ref ->
            val labeled = frames[index].filter { it.kind != AreaKind.ALL }.map { it.area }
            TextRecognizer.Page(
                load = { photoStore.loadForRecognition(pageUri(ref)) },
                areas = frames[index].map { frame ->
                    TextRecognizer.Area(frame.area, blank = if (frame.kind == AreaKind.ALL) labeled else emptyList())
                },
            )
        }
        runRecognition(pages)
    }

    /** Die laufende Erkennung; „Abbrechen“ wirkt auf sie, auch bevor das Lesen richtig begonnen hat (#43). */
    private var run: TextRecognizer.Run? = null

    fun cancelRecognition() {
        run?.cancel()
    }

    private fun runRecognition(pages: List<TextRecognizer.Page>) {
        if (isRecognizing) return
        recognitionInterrupted = false
        recognition = RecognitionState.Running(1, pages.size)
        val session = sessionField.value
        val current = TextRecognizer.Run().also { run = it }
        // #50: Bisherige Eingaben eines neuen Rezepts vorher als Entwurf sichern – falls Android die App
        // während der Erkennung wegen Speichermangels doch beendet.
        saveDraft()
        viewModelScope.launch {
            var read = false
            var failed = false
            try {
                // Ein Ergebnis einer früheren Erkennung darf nicht für diese gehalten werden.
                session?.let { runCatching { pending.deleteResult(it) } }
                val preferred = preferences.recognitionLanguage()
                    ?: TextLanguage.supportedOrDefault(Locale.getDefault().language)
                val result = recognizer.recognize(current, pages, preferred, languageChoiceField.value) { page, percent ->
                    recognition = RecognitionState.Running(page + 1, pages.size, percent)
                }
                // Nur eine sicher erkannte oder gewählte Sprache gilt beim nächsten Mal als zuletzt genutzt.
                if (result.detected) preferences.setRecognitionLanguage(result.language)
                if (result.text.isBlank()) {
                    message = R.string.ocr_nothing
                } else {
                    // Im Hintergrund kann Android die App jederzeit beenden: Ergebnis zuerst als Datei sichern.
                    if (inBackground && session != null) runCatching { pending.saveResult(session, result) }
                    applyResult(result)
                    read = true
                }
            } catch (e: TextRecognizer.CancelledException) {
                // Abgebrochen: nichts ändern.
            } catch (e: CancellationException) {
                throw e
            } catch (e: TextRecognizer.LowMemoryException) {
                message = R.string.ocr_low_memory
                failed = true
            } catch (e: Exception) {
                message = R.string.ocr_error
                failed = true
            } finally {
                if (run === current) run = null
                recognition = RecognitionState.Idle
                if (failed) backToPages() else finishRun(read)
            }
        }
    }

    private fun applyResult(result: TextRecognizer.Result) {
        applyRecognized(result)
        checkHintField.value = CHECK_RECOGNIZED
        loadSourceSuggestions()
        // Im Hintergrund wird ein neues Rezept gleich als Entwurf gesichert, wie beim Wechsel in den Hintergrund.
        if (inBackground) saveDraft()
    }

    /**
     * Übernimmt den erkannten Text in das Formular, nach den Regeln von [DraftMerge]. Jeder Teil des Ergebnisses
     * gehört zu einem Rahmen; stimmt die Anzahl nicht (Ergebnis einer älteren Version), gilt alles als „Alles“.
     */
    private fun applyRecognized(result: TextRecognizer.Result) {
        val text = result.text.trim()
        val kinds = pageFrames(areaPages().size).flatten().map { it.kind }
        val parts = if (kinds.size == result.parts.size) kinds.zip(result.parts) else listOf(AreaKind.ALL to text)
        val parsed = RecipeTextParser.parseParts(parts, result.language)
        // Die Seitenzahl der ersten gelesenen Seite wird zum Vorschlag für „Seite“ (#40).
        if (suggestedPageField.value.isEmpty()) parsed.pageNumber?.let { suggestedPageField.value = it }
        mergeIntoForm(text, parsed, language = result.language.takeIf { result.detected })
    }

    /** Übernimmt Text und seine Aufteilung ins Formular, nach den Regeln von [DraftMerge]. */
    private fun mergeIntoForm(text: String, parsed: ParsedRecipe, language: String?) {
        val merged = DraftMerge.merge(
            draft = DraftText(
                title = title,
                servings = servings,
                servingsUnit = servingsUnit,
                ingredients = ingredients,
                steps = steps,
                originalText = recognizedText,
                language = languageField.value,
            ),
            text = text,
            parsed = parsed,
            language = language,
        )
        if (merged.title != title) title = merged.title
        servingsField.value = merged.servings
        servingsUnitField.value = merged.servingsUnit
        ingredientsField.value = merged.ingredients
        stepsField.value = merged.steps
        recognizedTextField.value = merged.originalText
        languageField.value = merged.language
        dirtyField.value = true
    }

    /**
     * „Aus Text übernehmen“: Text aus „Teilen mit…“, der Zwischenablage oder selbst eingefügt. Er wird wie
     * erkannter Text in Titel, Zutaten und Zubereitung aufgeteilt und bleibt vollständig als übernommener Text
     * erhalten. Ein Link im Text wird zur Quelle. Ist der Text nur ein geteilter Link (z. B. aus dem Browser),
     * wird die Seite wie bei „Aus Link übernehmen“ geladen.
     */
    fun importText(raw: String, subject: String? = null) {
        val text = raw.trim().take(IncomingText.MAX_CHARS)
        if (text.isEmpty()) return
        val sharedLink = TextLinks.sharedLink(text)
        if (sharedLink != null) {
            importLink(sharedLink.url, fallbackTitle = sharedLink.title ?: subject)
            return
        }
        val sharedLinks = TextLinks.sharedLinks(text)
        if (sharedLinks != null) {
            // Der zweite Link führt meist nur zur teilenden App; er bleibt im übernommenen Text erhalten.
            mergeIntoForm(text, ParsedRecipe(null, null, null, emptyList(), emptyList()), language = null)
            importLink(sharedLinks.url, fallbackTitle = sharedLinks.title ?: subject)
            return
        }
        applyText(text, subject)
    }

    /** Teilt [text] in die Felder des Formulars auf, ohne Internet. */
    private fun applyText(text: String, subject: String?) {
        // „Quelle: …“ am Ende (so teilt Moltobene selbst) wird zur Quelle, nicht zum letzten Schritt (#54).
        val split = SourceLine.split(text)
        val language = TextLanguage.detect(split.text)
        mergeIntoForm(text, RecipeTextParser.parse(split.text, language, typed = true), language)
        if (title.isBlank()) subject?.let { title = it }
        if (source.isBlank()) {
            split.source?.let { shared ->
                source = shared
                if (sourcePage.isBlank()) split.page?.let { sourcePage = it }
            } ?: TextLinks.first(text)?.let { source = it }
        }
        if (video.isBlank()) split.video?.let { video = it }
        checkHintField.value = CHECK_TEXT
    }

    /**
     * „Aus Link übernehmen“ (#55): lädt die Seite und übernimmt ihr Rezept nach denselben Regeln wie Text –
     * was schon im Formular steht, wird nie überschrieben. Nichts geht verloren: Der Link steht vor dem Laden
     * in „Quelle“ und ein neues Rezept ist als Entwurf gesichert; klappt das Laden nicht, bleibt beides.
     * @param raw der Link, auch mit Text drumherum (der erste Link zählt)
     * @param fallbackTitle Titel, falls die Seite keinen liefert, z. B. der Titel aus „Teilen mit…“
     * @param fromVideo ein Link aus der Videobeschreibung (siehe [importVideoRecipeLink]): Mit einem Rezept wird die
     *   Seite zur Quelle, das Video bleibt unter „Video“; sonst bleibt die Auswahl der Links stehen
     * @param replacing Stand des Formulars, der wiederhergestellt wird, bevor ein gefundenes Rezept hinzukommt;
     *   nur dann, damit bei einem Fehler nichts verloren geht
     */
    fun importLink(raw: String, fallbackTitle: String? = null, fromVideo: Boolean = false, replacing: String? = null) {
        if (isImporting || isRecognizing) return
        dismissProblem()
        val url = TextLinks.first(raw)?.let { WebAddress.normalize(it) } ?: WebAddress.fromInput(raw)
        if (url == null) {
            message = R.string.link_invalid
            return
        }
        if (!fromVideo) clearVideoLinks()
        if (source.isBlank()) source = url
        saveDraft()
        importing = R.string.link_loading
        importJob = viewModelScope.launch {
            try {
                val result = webImporter.import(url)
                // Nach einer Weiterleitung (z. B. von einem Kurzlink) zählt die Adresse der Seite selbst.
                if (source.trim() == url && result.url != url) source = result.url
                if (replacing != null && result is WebImporter.Result.Found) restore(replacing)
                val found = when (result) {
                    is WebImporter.Result.Found -> {
                        applyWebRecipe(result.recipe, result.url, CHECK_LINK, fromFile = false)
                        true
                    }
                    is WebImporter.Result.TextOnly ->
                        applyPageText(result, fromFile = false).also { if (!it) noRecipe(result.title ?: fallbackTitle, R.string.link_no_recipe) }
                    is WebImporter.Result.NoRecipe -> {
                        noRecipe(result.title ?: fallbackTitle, R.string.link_no_recipe)
                        false
                    }
                    is WebImporter.Result.Video -> {
                        applyVideo(result)
                        false
                    }
                }
                if (fromVideo && found) {
                    // Das Rezept kommt von der Seite: Sie wird zur Quelle, der Link zum Video steht unter „Video“.
                    if (source.isBlank() || source.trim() == video.trim()) source = result.url
                    clearVideoLinks()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: WebException) {
                if (title.isBlank()) fallbackTitle?.let { title = it }
                reportProblem(linkProblem(e.problem), url)
            } catch (e: Exception) {
                if (title.isBlank()) fallbackTitle?.let { title = it }
                reportProblem(R.string.link_error, url)
            } finally {
                importing = null
                importJob = null
                saveDraft()
            }
        }
    }

    private fun clearVideoLinks() {
        videoLinksField.value = ""
        videoBeforeField.value = ""
        videoAfterField.value = ""
    }

    /**
     * „Aus Datei übernehmen“ (#54): eine Rezeptdatei (schema.org/Recipe, z. B. von Moltobene geteilt), eine gespeicherte
     * Rezeptseite oder eine einfache Textdatei, die wie „Aus Text übernehmen“ aufgeteilt wird. Ohne Internet: Nur ein in der Datei eingebettetes Foto wird übernommen, Links auf
     * Fotos im Internet werden nicht abgerufen. Die Datei wird sofort gelesen, weil die Leseerlaubnis nur kurz gilt.
     */
    fun importFile(uri: Uri) {
        if (isImporting || isRecognizing) return
        dismissProblem()
        importing = R.string.file_loading
        importJob = viewModelScope.launch {
            try {
                val bytes = recipeFiles.read(uri)
                val plainText = withContext(Dispatchers.Default) { IncomingRecipeFile.plainText(bytes) }
                if (plainText != null) {
                    applyText(plainText, subject = null)
                    return@launch
                }
                when (val result = webImporter.readFile(bytes)) {
                    is WebImporter.Result.Found -> {
                        val recipe = result.recipe
                        if (source.isBlank()) {
                            val url = recipe.url
                            if (url != null) {
                                source = url
                            } else {
                                // „Familienkochbuch, S. 12“ aus einer Moltobene-Datei: Buch und Seite getrennt (#40).
                                recipe.sourceName?.let(SourceLine::withPage)?.let { (name, page) ->
                                    source = name
                                    if (sourcePage.isBlank()) page?.let { sourcePage = it }
                                }
                            }
                        }
                        applyWebRecipe(recipe, recipe.url ?: recipe.sourceName, CHECK_FILE, fromFile = true)
                    }
                    is WebImporter.Result.TextOnly ->
                        if (!applyPageText(result, fromFile = true)) noRecipe(result.title, R.string.file_no_recipe)
                    is WebImporter.Result.NoRecipe -> noRecipe(result.title, R.string.file_no_recipe)
                    // Eine Datei ist nie ein Video; nur der Vollständigkeit halber.
                    is WebImporter.Result.Video -> noRecipe(result.video.title, R.string.file_no_recipe)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IncomingRecipeFile.TooLargeException) {
                reportProblem(R.string.file_too_large)
            } catch (e: Exception) {
                reportProblem(R.string.file_error)
            } finally {
                importing = null
                importJob = null
                saveDraft()
            }
        }
    }

    /**
     * YouTube (Vision: „nur als bestmöglicher Versuch“): Das Rezept aus der Beschreibung kommt ins Formular, Titel
     * und ganze Beschreibung bleiben als übernommener Text erhalten – auch ohne Rezept geht so nichts verloren.
     * Der Link zum Video kommt unter „Video“. Links zum Rezept auf einer Internetseite werden nur angeboten,
     * geladen wird erst der gewählte.
     */
    private fun applyVideo(result: WebImporter.Result.Video) {
        val before = snapshot()
        val recipe = result.recipe
        if (recipe != null) {
            val parsed = ParsedRecipe(recipe.title, recipe.servings, recipe.servingsUnit, recipe.ingredients, recipe.steps)
            mergeIntoForm(result.text, parsed, recipe.language)
            checkHintField.value = CHECK_VIDEO
        } else {
            mergeIntoForm(result.text, ParsedRecipe(result.video.title, null, null, emptyList(), emptyList()), TextLanguage.detect(result.text))
            reportProblem(if (result.recipeLinks.isNotEmpty()) R.string.video_link_only else R.string.video_no_recipe)
        }
        if (video.isBlank()) video = result.url
        videoLinksField.value = result.recipeLinks.joinToString("\n")
        videoBeforeField.value = before
        videoAfterField.value = snapshot()
        // Hat die Beschreibung kein Rezept, aber Links dazu, bringt die Seite meist ein besseres Foto mit.
        if (!hasPhoto && (recipe != null || result.recipeLinks.isEmpty())) {
            loadPhoto(listOfNotNull(result.video.imageUrl), fromFile = false)
        }
    }

    /**
     * „Aus Link übernehmen“ für einen Link aus der Videobeschreibung. Was aus der Beschreibung kam, wird durch das
     * meist vollständigere Rezept der Seite ersetzt – aber nur, solange im Formular seitdem nichts geändert wurde.
     */
    fun importVideoRecipeLink(link: String) {
        if (link !in videoRecipeLinks || isImporting || isRecognizing) return
        val unchanged = videoAfterField.value.isNotEmpty() && snapshot() == videoAfterField.value
        importLink(link, fromVideo = true, replacing = videoBeforeField.value.takeIf { unchanged })
    }

    /** Titel, Portionen, Zutaten und Schritte in einer Zeichenkette, zum Vergleichen und Wiederherstellen. */
    private fun snapshot(): String =
        listOf(title, servings, servingsUnit, ingredients, steps).joinToString(SNAPSHOT_SEPARATOR)

    private fun restore(snapshot: String) {
        val parts = snapshot.split(SNAPSHOT_SEPARATOR)
        if (parts.size != 5) return
        title = parts[0]
        servingsField.value = parts[1]
        servingsUnitField.value = parts[2]
        ingredientsField.value = parts[3]
        stepsField.value = parts[4]
    }

    /** „Abbrechen“ beim Laden einer Seite oder Lesen einer Datei; beim Link wird die Verbindung sofort getrennt. */
    fun cancelImport() {
        importJob?.cancel()
    }

    /**
     * @param sourceText Link oder Quelle für den übernommenen Text
     * @param fromFile aus einer Datei: dann nur ein eingebettetes Foto, sonst nur ein Foto aus dem Internet
     */
    private fun applyWebRecipe(recipe: WebRecipe, sourceText: String?, hint: String, fromFile: Boolean) {
        val language = recipe.language
            ?: TextLanguage.detect((recipe.ingredients + recipe.steps).joinToString("\n"))
        val parsed = ParsedRecipe(
            title = recipe.title,
            servings = recipe.servings,
            servingsUnit = recipe.servingsUnit,
            ingredients = recipe.ingredients,
            steps = recipe.steps,
        )
        mergeIntoForm(recipe.toText(sourceText), parsed, language)
        if (prepMinutesField.value == 0) prepMinutesField.value = recipe.prepMinutes ?: 0
        if (totalMinutesField.value == 0) totalMinutesField.value = recipe.totalMinutes ?: 0
        checkHintField.value = hint
        if (video.isBlank()) recipe.videoUrl?.let { video = it }
        // Schlagwörter (#57): Aus einer Datei kommen sie dazu (die Datei hat der Nutzer gewählt), von einer Seite nur als Vorschlag.
        val words = (recipe.categories + recipe.keywords).distinctBy { it.lowercase() }
        if (fromFile) words.forEach { addTag(resolveTag(it)) } else if (words.isNotEmpty()) suggestedTagsField.value = words.joinToString("\n")
        if (!hasPhoto) loadPhoto(recipe.imageUrls, fromFile)
    }

    /**
     * Seite (oder gespeicherte Seite) ohne Rezept im Standardformat: Ihr Text wird wie bei „Aus Text übernehmen“
     * eingeordnet. Portionen und Zeiten aus eingebetteten Rezeptdaten gehen vor. Liefert false, wenn darin weder
     * Zutaten noch Schritte zu finden sind.
     */
    private fun applyPageText(result: WebImporter.Result.TextOnly, fromFile: Boolean): Boolean {
        val language = result.language?.takeIf { it in TextLanguage.SUPPORTED } ?: TextLanguage.detect(result.text)
        val parsed = RecipeTextParser.parse(result.text, language, typed = true)
        if (parsed.ingredients.isEmpty() && parsed.steps.isEmpty()) return false
        val details = result.details
        val servingsFromDetails = details?.servings != null
        mergeIntoForm(
            result.text,
            parsed.copy(
                title = result.title ?: parsed.title,
                servings = if (servingsFromDetails) details.servings else parsed.servings,
                servingsUnit = if (servingsFromDetails) details.servingsUnit else parsed.servingsUnit,
            ),
            language,
        )
        if (prepMinutesField.value == 0) prepMinutesField.value = details?.prepMinutes ?: 0
        if (totalMinutesField.value == 0) totalMinutesField.value = details?.totalMinutes ?: 0
        checkHintField.value = CHECK_LINK_TEXT
        if (!hasPhoto) loadPhoto(listOfNotNull(result.imageUrl), fromFile)
        return true
    }

    private fun noRecipe(pageTitle: String?, @StringRes text: Int) {
        if (title.isBlank()) pageTitle?.let { title = it }
        reportProblem(text)
    }

    /** Aus einer Datei nur eingebettete Fotos (ohne Internet), von einer Seite nur Fotos aus dem Internet. */
    private fun isUsablePhoto(link: String, fromFile: Boolean): Boolean = when {
        fromFile -> link.startsWith("data:", ignoreCase = true)
        else -> link.startsWith("https://", ignoreCase = true) || link.startsWith("http://", ignoreCase = true)
    }

    /**
     * Das Foto der Seite bzw. Datei wird Rezeptfoto – nur ein Zusatz: Lässt sich eines nicht laden, folgt das nächste
     * aus [links] (höchstens [MAX_PHOTO_TRIES]); klappt keines, bleibt das Rezept ohne Foto.
     */
    private fun loadPhoto(links: List<String>, fromFile: Boolean) {
        val usable = links.filter { isUsablePhoto(it, fromFile) }.take(MAX_PHOTO_TRIES)
        if (usable.isEmpty()) return
        viewModelScope.launch {
            isProcessingPhoto = true
            try {
                for (link in usable) if (hasPhoto || takePhoto(link, fromFile)) break
            } finally {
                isProcessingPhoto = false
            }
        }
    }

    private suspend fun takePhoto(link: String, fromFile: Boolean): Boolean = try {
        val file = if (fromFile) webImporter.embeddedPhoto(link) else webImporter.downloadPhoto(link)
        try {
            if (!hasPhoto) replacePhoto(photoStore.importFromUri(Uri.fromFile(file)))
        } finally {
            withContext(NonCancellable + Dispatchers.IO) { file.delete() }
        }
        true
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    /** Meldung je Ursache, jeweils mit dem nächsten Schritt. */
    private fun linkProblem(problem: WebException.Problem): Int = when (problem) {
        WebException.Problem.NO_CONNECTION -> R.string.link_error_offline
        WebException.Problem.TIMEOUT -> R.string.link_error_timeout
        WebException.Problem.NOT_FOUND -> R.string.link_error_not_found
        WebException.Problem.BLOCKED -> R.string.link_error_blocked
        WebException.Problem.SERVER_ERROR -> R.string.link_error_server
        WebException.Problem.NOT_A_PAGE -> R.string.link_error_not_page
        WebException.Problem.NOT_SECURE -> R.string.link_error_not_secure
        WebException.Problem.NOT_ALLOWED -> R.string.link_error_not_allowed
        WebException.Problem.TOO_LARGE -> R.string.link_error
    }

    /** Entfernt den gespeicherten erkannten Text, z. B. weil ein Bildschirmfoto fremde Namen enthielt. */
    fun clearRecognizedText() = change(recognizedTextField, "")

    /** Gespeicherte Originalseiten zuerst, dann die gelesenen; das Rezeptfoto nur, solange es noch dasselbe ist. */
    private fun viewerPages(): List<ViewerPage> =
        storedPageIds().map { ViewerPage.Stored(it) } +
            readPages().filter { !it.ref.startsWith(PAGE_PHOTO) || it.ref == PAGE_PHOTO + photoIdField.value }
                .map { ViewerPage.Read(it) }

    private suspend fun loadViewerPage(index: Int): Bitmap =
        when (val page = viewerPages().getOrNull(index) ?: throw IOException("Seite fehlt")) {
            is ViewerPage.Stored -> photoStore.loadPage(Uri.fromFile(photoStore.photoFile(page.photoId)), CropArea.WHOLE_PAGE)
            is ViewerPage.Read -> photoStore.loadPage(pageUri(page.page.ref), page.page.area)
        }

    fun showPages() = viewer.open(0)

    fun showPage(index: Int) {
        if (index in 0 until pageCount) viewer.open(index)
    }

    private fun viewerPage(): ViewerPage? = viewer.page?.let { viewerPages().getOrNull(it) }

    /** Die offene Seite ist eine Originalseite oder eine kopierte Seite – nicht das Rezeptfoto selbst. */
    val canChangeViewerPage: Boolean
        get() = when (val page = viewerPage()) {
            is ViewerPage.Stored -> true
            is ViewerPage.Read -> page.page.ref.startsWith(PAGE_KEPT)
            null -> false
        }

    /** Macht die offene Seite zum Rezeptfoto – z. B. wenn die Buchseite das Gericht zeigt. */
    fun useViewerPageAsPhoto() {
        val uri = when (val page = viewerPage()) {
            is ViewerPage.Stored -> Uri.fromFile(photoStore.photoFile(page.photoId))
            is ViewerPage.Read -> if (page.page.ref.startsWith(PAGE_KEPT)) pageUri(page.page.ref) else return
            null -> return
        }
        viewer.close()
        importPhoto { photoStore.importFromUri(uri) }
    }

    /** Nimmt die offene Seite heraus; gelöscht wird erst beim Speichern. */
    fun removeViewerPage() {
        val index = viewer.page ?: return
        when (val page = viewerPage()) {
            is ViewerPage.Stored -> change(pageIdsField, storedPageIds().filter { it != page.photoId }.joinToString("\n"))
            is ViewerPage.Read -> if (page.page.ref.startsWith(PAGE_KEPT)) {
                change(readPagesField, readPages().filter { it.ref != page.page.ref }.joinToString("\n") { it.encode() })
            } else {
                return
            }
            null -> return
        }
        if (pageCount == 0) viewer.close() else viewer.open(index.coerceAtMost(pageCount - 1))
    }

    override fun onCleared() {
        run?.cancel()
        dictation.cancel()
    }

    private companion object {
        const val PAGE_PHOTO = "photo:"
        const val PAGE_KEPT = "page:"
        const val CHECK_RECOGNIZED = "recognized"
        const val CHECK_TEXT = "text"
        const val CHECK_LINK = "link"
        const val CHECK_LINK_TEXT = "linkText"
        const val CHECK_FILE = "file"
        const val CHECK_VIDEO = "video"
        const val CHECK_AUDIO = "audio"
        /** Bis 9999 Minuten, knapp eine Woche. */
        private const val MAX_MINUTES_LENGTH = 4

        /** Trennt die Felder in [snapshot]; kommt in eingegebenem Text nicht vor. */
        const val SNAPSHOT_SEPARATOR = "\u0000"

        /** So viele Fotos einer Seite werden der Reihe nach versucht. */
        const val MAX_PHOTO_TRIES = 3
        /** Kantenlänge der Vorschaubilder in der Seitenübersicht. */
        const val THUMBNAIL_EDGE = 480
    }

    fun removePhoto() {
        viewModelScope.launch { replacePhoto(null) }
    }

    private fun importPhoto(block: suspend () -> String) {
        viewModelScope.launch {
            isProcessingPhoto = true
            try {
                replacePhoto(block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = R.string.photo_error
            } finally {
                isProcessingPhoto = false
            }
        }
    }

    private suspend fun replacePhoto(newPhotoId: String?) {
        val previous = photoIdField.value
        photoIdField.value = newPhotoId
        dirtyField.value = true
        // Ein neu gewähltes, noch nicht gespeichertes Foto wird sofort wieder entfernt, wenn es ersetzt wird.
        if (previous != null && previous != newPhotoId && previous != originalPhotoIdField.value) {
            photoStore.delete(previous)
        }
    }

    /** „Speichern“: Gibt es gelesene Seiten, wird zuerst gefragt, ob sie als Originalseiten bleiben (#38). */
    fun requestSave(onSaved: (id: String, wasNew: Boolean) -> Unit) {
        if (title.isBlank()) {
            titleError = true
            return
        }
        if (readPages().any { it.ref.startsWith(PAGE_KEPT) }) {
            askKeepPagesField.value = true
        } else {
            save(keepPages = false, onSaved = onSaved)
        }
    }

    fun cancelKeepPages() {
        askKeepPagesField.value = false
    }

    /** @param keepPages die gelesenen Seiten werden als Originalseiten beim Rezept gespeichert */
    fun save(keepPages: Boolean, onSaved: (id: String, wasNew: Boolean) -> Unit) {
        askKeepPagesField.value = false
        if (title.isBlank()) {
            titleError = true
            return
        }
        if (isSaving) return
        viewModelScope.launch {
            isSaving = true
            val newPages = mutableListOf<String>()
            try {
                if (keepPages) {
                    readPages().filter { it.ref.startsWith(PAGE_KEPT) }.forEach { page ->
                        newPages += photoStore.importPage(pageUri(page.ref), page.area)
                    }
                }
                val id = routeId ?: draftIdField.value ?: RecipeIds.newId()
                val base = repository.getRecipe(id)
                repository.save(buildRecipe(id, base, isDraft = false, newPages = newPages))
                val oldMainPhoto = originalPhotoIdField.value
                if (oldMainPhoto != null && oldMainPhoto != photoIdField.value) photoStore.delete(oldMainPhoto)
                originalPhotoIdField.value = photoIdField.value
                val removedPages = originalPageIdsField.value.lines().filter { it.isNotEmpty() && it !in storedPageIds() }
                removedPages.forEach { photoStore.delete(it) }
                deleteSession()
                dirtyField.value = false
                finished = true
                onSaved(id, isNew)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                newPages.forEach { runCatching { photoStore.delete(it) } }
                message = R.string.save_error
            } finally {
                isSaving = false
            }
        }
    }

    /** Verwirft alle Änderungen: neue Fotos, gelesene Seiten und ein automatisch gespeicherter Entwurf werden entfernt. */
    fun discard(onDone: () -> Unit) {
        finished = true
        viewModelScope.launch {
            val current = photoIdField.value
            if (current != null && current != originalPhotoIdField.value) photoStore.delete(current)
            draftIdField.value?.let { runCatching { repository.delete(it) } }
            deleteSession()
            onDone()
        }
    }

    /** Kopierte Seiten löschen, bevor das Formular geschlossen wird. */
    private suspend fun deleteSession() {
        sessionField.value?.let { runCatching { pending.delete(it) } }
    }

    /** App wieder sichtbar: Aufräumen nach einer Erkennung, die im Hintergrund zu Ende ging. */
    fun onStart() {
        inBackground = false
        val cleanUp = cleanUpWhenVisible ?: return
        cleanUpWhenVisible = null
        viewModelScope.launch { cleanUp() }
    }

    /** App geht in den Hintergrund: ein neues Rezept still als Entwurf sichern. */
    fun onStop() {
        inBackground = true
        saveDraft()
    }

    private fun saveDraft() {
        if (finished || !isNew || !isDirty || !hasContent()) return
        val id = draftIdField.value ?: return
        viewModelScope.launch {
            runCatching {
                val base = repository.getRecipe(id)
                repository.save(buildRecipe(id, base, isDraft = true))
            }
        }
    }

    private fun hasContent(): Boolean =
        listOf(title, ingredients, steps, source, sourcePage, video, notes, recognizedText).any { it.isNotBlank() } ||
            photoIdField.value != null

    private fun buildRecipe(id: String, base: Recipe?, isDraft: Boolean, newPages: List<String> = emptyList()): Recipe {
        val now = System.currentTimeMillis()
        val start = base ?: Recipe(
            id = id,
            title = "",
            createdAt = now,
            updatedAt = now,
        )
        // Unveränderte Quelle behält ihre Details (z. B. die Art „Person“ aus einer Sicherung).
        val page = sourcePage.takeIf { !sourceIsLink }
        val parsedSource = if (
            base?.source != null &&
            RecipeText.formatSource(base.source) == source.trim() &&
            base.source.page.orEmpty() == page.orEmpty().trim()
        ) {
            base.source
        } else {
            RecipeText.parseSource(source, page)
        }
        val mainPhoto = photoIdField.value
        val furtherPhotos = base?.photoIds?.drop(1).orEmpty().filter { it != mainPhoto }
        return start.copy(
            title = title.trim(),
            servings = servings.toIntOrNull()?.takeIf { it > 0 },
            servingsUnit = servingsUnit.trim().ifBlank { null },
            source = parsedSource,
            // Links zu YouTube-Videos ohne Zusätze wie „si=…“, mit denen YouTube Weitergaben verfolgt.
            videoUrl = video.trim().ifEmpty { null }?.let { link -> YouTube.videoId(link)?.let(YouTube::watchUrl) ?: link },
            // Solange das gespeicherte Rezept noch nicht geladen ist, bleiben seine Schlagwörter unberührt.
            tags = if (base != null && !loadedField.value) base.tags else tags,
            notes = notes.trim(),
            isDraft = isDraft,
            ingredients = RecipeText.parseIngredients(ingredients),
            steps = RecipeText.parseSteps(steps),
            photoIds = listOfNotNull(mainPhoto) + furtherPhotos,
            pageIds = storedPageIds() + newPages,
            originalText = recognizedText.trim().ifEmpty { null },
            // Gewählt oder übernommen, sonst am Text erkannt – nicht einfach die Sprache des Handys (#62).
            language = languageField.value ?: TextLanguage.detect(listOf(title, ingredients, steps).joinToString("\n")),
            prepMinutes = if (base != null && !loadedField.value) base.prepMinutes else prepMinutesField.value.takeIf { it > 0 },
            totalMinutes = if (base != null && !loadedField.value) base.totalMinutes else totalMinutesField.value.takeIf { it > 0 },
            updatedAt = now,
        )
    }
}

/** Ein Formularfeld, das Compose beobachten kann und das zugleich im SavedStateHandle liegt. */
internal class SavedField<T>(
    private val handle: SavedStateHandle,
    private val key: String,
    default: T,
) {
    private val state = mutableStateOf(handle.get<T>(key) ?: default)

    var value: T
        get() = state.value
        set(newValue) {
            state.value = newValue
            handle[key] = newValue
        }
}
