package com.moltobene.app

import android.app.Application
import android.content.Context
import android.os.SystemClock
import android.system.ErrnoException
import android.system.Os
import androidx.annotation.VisibleForTesting
import com.moltobene.app.data.AppPreferences
import com.moltobene.app.data.LegacyCleanup
import com.moltobene.app.data.RecipeRepository
import com.moltobene.app.data.StorageUsage
import com.moltobene.app.data.backup.BackupManager
import com.moltobene.app.data.cooking.CookingTimers
import com.moltobene.app.data.cooking.TimerAlarm
import com.moltobene.app.data.cooking.ToneAlarm
import com.moltobene.app.data.db.MoltobeneDatabase
import com.moltobene.app.data.ocr.PendingRecognition
import com.moltobene.app.data.ocr.TextRecognizer
import com.moltobene.app.data.photos.PhotoStore
import com.moltobene.app.data.share.RecipeFileReader
import com.moltobene.app.data.share.RecipeSharer
import com.moltobene.app.data.basics.BasicRecipeStore
import com.moltobene.app.data.knowhow.KnowHowStore
import com.moltobene.app.data.speech.AndroidSpeechOutput
import com.moltobene.app.data.speech.SpeechOutput
import com.moltobene.app.data.translate.LanguagePackManager
import com.moltobene.app.data.voice.AudioDecoder
import com.moltobene.app.data.voice.Dictation
import com.moltobene.app.data.voice.Transcriber
import com.moltobene.app.data.voice.VoiceInput
import com.moltobene.app.data.voice.VoskDictation
import com.moltobene.app.data.voice.VoskTranscriber
import com.moltobene.app.data.voice.VoicePackManager
import com.moltobene.app.data.voice.VoskVoiceInput
import com.moltobene.app.data.translate.MarianEngine
import com.moltobene.app.data.translate.RecipeTranslations
import com.moltobene.app.data.translate.TranslationEngine
import com.moltobene.app.data.translate.TranslationStore
import com.moltobene.app.data.web.FileDownloader
import com.moltobene.app.data.web.HttpPageLoader
import com.moltobene.app.data.web.PageLoader
import com.moltobene.app.data.web.WebImporter
import com.moltobene.app.ui.edit.SharedInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

class MoltobeneApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun attachBaseContext(base: Context) {
        // #49: Telemetrie von ONNX Runtime dauerhaft aus – zusätzlich zum im Manifest entfernten Startbaustein,
        // auch falls die Internet-Berechtigung später gewollt zurückkommt. So früh wie möglich, vor dem Laden
        // der Bibliothek; die Bibliothek liest den Wert beim Start und bleibt dann aus.
        try {
            Os.setenv(DISABLE_TELEMETRY, "1", true)
        } catch (e: ErrnoException) {
            // Ohne Startbaustein sendet die Bibliothek ohnehin nichts.
        }
        super.attachBaseContext(base)
    }

    override fun onCreate() {
        super.onCreate()
        container.loadAppearance()
        // Reste älterer Versionen entfernen, im Hintergrund, damit der Start nicht wartet.
        Thread({ LegacyCleanup.run(filesDir, noBackupFilesDir, cacheDir) }, "aufraeumen").apply {
            priority = Thread.MIN_PRIORITY
        }.start()
    }

    private companion object {
        const val DISABLE_TELEMETRY = "ORT_DISABLE_TELEMETRY"
    }
}

/** Hält die gemeinsam genutzten Bausteine. Alles wird erst bei Bedarf erzeugt (schneller App-Start). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: MoltobeneDatabase by lazy { MoltobeneDatabase.create(appContext) }
    val photoStore: PhotoStore by lazy { PhotoStore(appContext) }
    val repository: RecipeRepository by lazy { RecipeRepository(database.recipeDao(), photoStore) }
    val backupManager: BackupManager by lazy { BackupManager(appContext, repository, photoStore, preferences) }
    val recipeSharer: RecipeSharer by lazy { RecipeSharer(appContext, photoStore) }
    val preferences: AppPreferences by lazy { AppPreferences(appContext) }
    val textRecognizer: TextRecognizer by lazy { TextRecognizer(appContext) }
    val pendingRecognition: PendingRecognition by lazy { PendingRecognition(appContext, photoStore) }
    val sharedInput = SharedInput()
    val recipeFileReader: RecipeFileReader by lazy { RecipeFileReader(appContext) }

    /** Mitgelieferte Grundrezepte (#82). */
    val basicRecipes: BasicRecipeStore by lazy { BasicRecipeStore(appContext) }

    /** Mitgeliefertes Teigwissen (#84). */
    val knowHow: KnowHowStore by lazy { KnowHowStore(appContext) }

    /** Vorlesen (#79); der Rundgang ersetzt es durch eine nachgestellte Fassung. */
    var speech: SpeechOutput = AndroidSpeechOutput(appContext) { preferences.speechSettings.value }

    private val http = HttpPageLoader()

    /** Läuft so lange wie die App, z. B. für den Download des Sprachpakets. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Liest die Darstellung (Hell/Dunkel, Farben) und die Bildschirm-Einstellung im Hintergrund, sobald die App startet. */
    fun loadAppearance() {
        appScope.launch { preferences.loadAppearance() }
    }

    /** Timer beim Kochen; laufen weiter, wenn die Rezeptansicht verlassen wird, solange die App geöffnet ist. */
    val cookingTimers: CookingTimers by lazy { CookingTimers(appScope, SystemClock::elapsedRealtime) { timerAlarm } }

    /** Ton für abgelaufene Timer; der Rundgang setzt hier eine stumme Fassung ein. */
    @VisibleForTesting
    var timerAlarm: TimerAlarm = ToneAlarm(appScope)

    private val cleanedUp = AtomicBoolean(false)

    /**
     * Entfernt Fotos, Reste der Texterkennung und Übersetzungen, die zu keinem Rezept mehr gehören: einmal je Start der
     * App und erst nach [CLEAN_UP_DELAY_MILLIS], damit das Öffnen des Kochbuchs nicht darauf wartet.
     */
    fun cleanUpLater() {
        if (!cleanedUp.compareAndSet(false, true)) return
        appScope.launch {
            delay(CLEAN_UP_DELAY_MILLIS)
            runCatching { repository.cleanUpUnusedPhotos() }
            runCatching { pendingRecognition.deleteLeftovers() }
            runCatching { translations.deleteUnused(repository.updatedAtById().keys) }
        }
    }

    /**
     * Einzige Stelle für Internetzugriffe (#55). Der Rundgang auf dem Emulator setzt hier einen Lader mit
     * nachgestellten Seiten ein, damit er nicht vom echten Internet abhängt.
     */
    @VisibleForTesting
    var pageLoader: PageLoader = http

    /** Für das Sprachpaket (#60); ebenfalls nur über data/web. */
    @VisibleForTesting
    var downloader: FileDownloader = http

    /** Sprachpaket für „Rezept übersetzen“ (#60); nicht in Sicherungen, lässt sich jederzeit neu laden. */
    val languagePack: LanguagePackManager by lazy {
        LanguagePackManager(appContext.noBackupFilesDir, { downloader }, appScope)
    }

    /** Erkennungspaket für die Spracheingabe (#80); nicht in Sicherungen, lässt sich jederzeit neu laden. */
    val voicePack: VoicePackManager by lazy {
        VoicePackManager(appContext.noBackupFilesDir, { downloader }, appScope)
    }

    /** Spracheingabe in der Kochansicht (#80). Der Rundgang setzt hier eine nachgestellte Fassung ein. */
    @VisibleForTesting
    var voice: VoiceInput = VoskVoiceInput({ voicePack.directory }, appScope)

    /** „Aufnehmen“ (Rezept einsprechen, Beta). Der Rundgang setzt hier eine nachgestellte Fassung ein. */
    @VisibleForTesting
    var dictation: Dictation = VoskDictation({ voicePack.directory }, appScope)

    /** Freie Spracherkennung für „Aus Audio übernehmen“. Der Rundgang setzt hier eine nachgestellte Fassung ein. */
    @VisibleForTesting
    var transcriber: Transcriber = VoskTranscriber(AudioDecoder(appContext)) { voicePack.directory }

    /** Übersetzer aus dem Sprachpaket. Der Rundgang setzt hier einen nachgestellten Übersetzer ein. */
    @VisibleForTesting
    var translationEngine: TranslationEngine = MarianEngine { languagePack.directory }

    /** Gespeicherte Übersetzungen (#60): Zwischenspeicher außerhalb der Sicherung, je Rezept und Sprache. */
    val translations: RecipeTranslations by lazy {
        RecipeTranslations(TranslationStore(File(appContext.noBackupFilesDir, TRANSLATIONS_DIR))) { translationEngine }
    }

    /** Belegter Speicher je Posten für Einstellungen → Speicher. */
    val storageUsage: StorageUsage by lazy {
        val db = appContext.getDatabasePath(MoltobeneDatabase.NAME).path
        val info = appContext.applicationInfo
        StorageUsage(
            program = (listOf(info.sourceDir) + info.splitSourceDirs.orEmpty()).map(::File),
            database = listOf("", "-wal", "-shm", "-journal").map { File(db + it) },
            files = appContext.filesDir,
            noBackupFiles = appContext.noBackupFilesDir,
            packs = StorageUsage.Packs(languagePack.directory, voicePack.directory),
            translations = File(appContext.noBackupFilesDir, TRANSLATIONS_DIR),
            cache = appContext.cacheDir,
        )
    }

    /** Für „Aus Link übernehmen“; nutzt den jeweils aktuellen [pageLoader]. */
    val webImporter: WebImporter get() = WebImporter(pageLoader, appContext.cacheDir)

    private companion object {
        const val TRANSLATIONS_DIR = "uebersetzungen"
        const val CLEAN_UP_DELAY_MILLIS = 5_000L
    }
}
