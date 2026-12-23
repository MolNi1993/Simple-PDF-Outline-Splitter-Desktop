package io.github.outlinesplitter

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException
import java.io.File
import java.io.IOException
import java.util.concurrent.CancellationException

data class RunProgress(
    val fraction: Float,
    val startedAt: Long,
    val fileIndex: Int,      // 0-basiert
    val fileCount: Int,
    val fileName: String,
    val detail: String,
    val finishedAt: Long? = null
) {
    fun elapsedMs(now: Long = System.currentTimeMillis()) = (finishedAt ?: now) - startedAt

    /** Geschätzte Restzeit (linear hochgerechnet) oder null, solange noch zu wenig Daten vorliegen. */
    fun remainingMs(now: Long = System.currentTimeMillis()): Long? {
        if (finishedAt != null) return 0
        val el = elapsedMs(now)
        if (fraction < 0.02f || el < 1200) return null
        return (el * (1f - fraction) / fraction).toLong()
    }
}

enum class ResultStatus { OK, FAILED, CANCELLED }

data class FileResult(
    val input: InputPdf,
    val status: ResultStatus,
    val parts: List<SplitFile> = emptyList(),
    val warnings: List<String> = emptyList(),
    val error: String? = null,
    val location: String? = null,
    val durationMs: Long = 0,
    val inputBytes: Long = 0,
    val outputBytes: Long = 0
)

/** Gliederung einer Eingabedatei für den Auswahlmodus. */
sealed class OutlineState {
    object Loading : OutlineState()
    data class Loaded(val info: OutlineInfo) : OutlineState()
    data class Failed(val message: String) : OutlineState()
}

data class UiState(
    val inputs: List<InputPdf> = emptyList(),
    val running: Boolean = false,
    val cancelRequested: Boolean = false,
    val progress: RunProgress? = null,
    val results: Map<String, FileResult> = emptyMap(), // key = InputPdf.key
    val lastRunCancelled: Boolean = false,
    val mode: SplitMode = SplitMode.WHOLE,
    val level: Int = 1,
    val merge: Boolean = false,
    /** Auswahlmodus: gewählte Gliederungspunkte je Eingabedatei */
    val selections: Map<String, Set<Int>> = emptyMap(),
    val outlines: Map<String, OutlineState> = emptyMap(),
    /** Auswahlmodus: Datei, deren Gliederung gerade angezeigt wird */
    val activeKey: String? = null
) {
    val selectedCount get() = inputs.sumOf { selections[it.key]?.size ?: 0 }
    /** Eingaben, die beim Start verarbeitet werden */
    val runnable get() = if (mode == SplitMode.SELECTION) inputs.filter { !selections[it.key].isNullOrEmpty() } else inputs
}

/** Zustand des Programms: Eingaben, Auswahl, Fortschritt, Ergebnisse. */
object SplitController {
    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    @Volatile private var cancel = false

    /** Einstellungen aus den Prefs übernehmen (beim Start der Oberfläche). */
    fun loadSettings() {
        _state.update { it.copy(mode = Prefs.mode, level = Prefs.level, merge = Prefs.mergeSelection) }
    }

    fun setMode(mode: SplitMode) {
        if (_state.value.running) return
        Prefs.mode = mode
        _state.update { s -> s.copy(mode = mode, activeKey = s.activeKey ?: s.inputs.firstOrNull()?.key) }
        DebugLog.i("Mode: ${if (mode == SplitMode.WHOLE) "split whole PDF" else "export selected outline items"}")
    }

    fun setLevel(level: Int) {
        Prefs.level = level
        _state.update { it.copy(level = level) }
        DebugLog.i("Split by level: $level")
    }

    fun setMerge(merge: Boolean) {
        Prefs.mergeSelection = merge
        _state.update { it.copy(merge = merge) }
        DebugLog.i("Selection into one file: $merge")
    }

    fun setActive(key: String) = _state.update { it.copy(activeKey = key) }

    fun toggle(key: String, id: Int) = _state.update { s ->
        val cur = s.selections[key].orEmpty()
        s.copy(selections = s.selections + (key to (if (id in cur) cur - id else cur + id)))
    }

    fun setSelection(key: String, ids: Set<Int>) = _state.update { s -> s.copy(selections = s.selections + (key to ids)) }

    /** Gliederung einer Eingabe lesen (für die Auswahl); läuft auf einem IO-Thread. */
    fun loadOutline(input: InputPdf, force: Boolean = false) {
        val cur = _state.value.outlines[input.key]
        if (!force && (cur is OutlineState.Loading || cur is OutlineState.Loaded)) return
        _state.update { it.copy(outlines = it.outlines + (input.key to OutlineState.Loading)) }
        val st = try {
            if (!input.file.isFile) throw IOException(Txt.get("err_cannot_open"))
            val info = PdfOutlineSplitter(AppDirs.temp, DebugLog::i).readOutline(input.file, Prefs.sharePages)
            DebugLog.i("Outline of ${input.name}: ${info.nodes.size} items, ${info.maxDepth} level(s)")
            if (info.nodes.isEmpty()) OutlineState.Failed(Txt.get("outline_none"))
            else OutlineState.Loaded(info)
        } catch (e: Throwable) {
            DebugLog.e("Outline of ${input.name} not readable", e)
            OutlineState.Failed(if (e is InvalidPasswordException) Txt.get("err_password") else Txt.get("outline_unreadable", reason(e)))
        }
        _state.update { it.copy(outlines = it.outlines + (input.key to st)) }
    }

    /** Nach Änderung der Einstellung „geteilte Seiten“ die Bereiche neu berechnen. */
    fun recomputeRanges(sharePages: Boolean) = _state.update { s ->
        s.outlines.values.filterIsInstance<OutlineState.Loaded>().forEach { OutlineReader.computeRanges(it.info.nodes, it.info.pageCount, sharePages) }
        s.copy(outlines = s.outlines.toMap())
    }

    /** Fügt Eingaben hinzu (ergänzt, ersetzt nie). Liefert Anzahl neu hinzugefügter und bereits vorhandener. */
    fun addInputs(newOnes: List<InputPdf>): Pair<Int, Int> {
        var addedItems = emptyList<InputPdf>()
        var dup = 0
        _state.update { s ->
            val keys = s.inputs.map { it.key }.toMutableSet()
            val fresh = newOnes.filter { keys.add(it.key) }
            addedItems = fresh
            dup = newOnes.size - fresh.size
            s.copy(inputs = s.inputs + fresh)
        }
        val added = addedItems.size
        DebugLog.i("Inputs added: $added new, $dup already present, total ${_state.value.inputs.size}")
        addedItems.take(200).forEach { DebugLog.i("   + ${it.name} (${it.size} B, ${it.origin}${it.folder?.let { l -> ", folder ${l.path}" } ?: ""})") }
        return added to dup
    }

    fun removeInput(key: String) {
        val s = _state.value
        if (s.running) return
        val item = s.inputs.firstOrNull { it.key == key } ?: return
        _state.update {
            it.copy(inputs = it.inputs - item, results = it.results - key, selections = it.selections - key,
                outlines = it.outlines - key, activeKey = if (it.activeKey == key) (it.inputs - item).firstOrNull()?.key else it.activeKey)
        }
        DebugLog.i("Input removed: ${item.name}")
    }

    /** Setzt alle Eingaben, Ergebnisse und den Fortschritt zurück (Standard-Ausgabeordner bleibt). */
    fun reset() {
        if (_state.value.running) requestCancel()
        val old = _state.value.inputs
        _state.update { UiState(mode = it.mode, level = it.level, merge = it.merge) }
        DebugLog.i("Reset (${old.size} inputs removed)")
    }

    fun requestCancel() {
        if (!_state.value.running) return
        cancel = true
        _state.update { it.copy(cancelRequested = true) }
        DebugLog.i("Cancel requested")
    }

    /** Markiert den Start (verhindert Doppelstarts), bevor der Hintergrund-Thread anläuft. */
    fun tryMarkStarting(): Boolean {
        var ok = false
        _state.update { s ->
            if (s.running || s.runnable.isEmpty()) s
            else { ok = true; s.copy(running = true, cancelRequested = false, results = emptyMap(), progress = null) }
        }
        if (ok) cancel = false
        return ok
    }

    /** Führt die gesamte Verarbeitung aus (läuft in einem Hintergrund-Thread, siehe [SplitRunner]). */
    fun runAll(onTick: (RunProgress) -> Unit) {
        val hold = DebugLog.holdIfActive() // ein begonnener Lauf wird vollständig protokolliert
        try { runAllInner(onTick) } finally { hold.release() }
    }

    private fun runAllInner(onTick: (RunProgress) -> Unit) {
        val prefs = Prefs
        val snap = _state.value
        val items = snap.runnable
        val start = System.currentTimeMillis()
        val options = SplitOptions(prefs.sharePages, prefs.keepPageNumbers, prefs.attachmentsInEveryPart, prefs.shrinkLossless)

        DebugLog.i("──────── Start: ${items.size} PDF(s), mode ${snap.mode}" +
            (if (snap.mode == SplitMode.WHOLE) ", level ${snap.level}" else ", ${snap.selectedCount} items, merge=${snap.merge}") + " ────────")
        DebugLog.i("Options: $options")
        val defOut = prefs.defaultOutputDir
        DebugLog.i("Default output folder: ${defOut?.path ?: "not set (input folder)"}")
        DebugLog.i("Subfolder per PDF: ${prefs.subfolderPerInput}")

        val weights = if (items.all { it.size > 0 }) items.map { it.size.toDouble() } else items.map { 1.0 }
        val total = weights.sum().coerceAtLeast(1.0)
        var done = 0.0
        var last = RunProgress(0f, start, 0, items.size, items.firstOrNull()?.name ?: "", Txt.get("detail_starting"))

        var lastEmit = 0L
        fun emit(p: RunProgress, force: Boolean = false) {
            last = p
            val t = System.currentTimeMillis()
            // Höchstens ~10 Aktualisierungen pro Sekunde, damit die Oberfläche flüssig bleibt
            if (!force && t - lastEmit < 100) return
            lastEmit = t
            _state.update { it.copy(progress = p) }
            onTick(p)
        }

        for ((i, input) in items.withIndex()) {
            if (cancel) {
                setResult(FileResult(input, ResultStatus.CANCELLED, error = Txt.get("res_not_processed")))
                continue
            }
            val t0 = System.currentTimeMillis()
            emit(RunProgress((done / total).toFloat(), start, i, items.size, input.name, Txt.get("detail_preparing")), force = true)
            DebugLog.i("[${i + 1}/${items.size}] ${input.name}")
            var outDir: OutputDir? = null
            try {
                if (!input.file.isFile) throw IOException(Txt.get("err_cannot_open"))
                val target = targetFolder(input, defOut)
                val sub = if (prefs.subfolderPerInput)
                    PdfOutlineSplitter.sanitizeFileName(input.name.removeSuffix(".pdf").removeSuffix(".PDF")) else null
                val dir = OutputDir.prepare(target, sub)
                outDir = dir
                DebugLog.i("   Output to: ${dir.location}")
                val request = SplitRequest(
                    mode = snap.mode, level = snap.level,
                    selection = snap.selections[input.key].orEmpty(), merge = snap.merge,
                    baseName = input.name.removeSuffix(".pdf").removeSuffix(".PDF")
                )
                val outcome = PdfOutlineSplitter(tempDir = AppDirs.temp, log = DebugLog::i).split(
                    input = { input.file.inputStream() },
                    request = request,
                    options = options,
                    reserveNames = dir::reserve,
                    openOutput = dir::create,
                    onProgress = { f, detail ->
                        emit(RunProgress(((done + f * weights[i]) / total).toFloat(), start, i, items.size, input.name, detail))
                    },
                    isCancelled = { cancel },
                    onPartFailed = dir::delete
                )
                val parts = outcome.files
                outcome.warnings.forEach { DebugLog.w("   $it") }
                val ms = System.currentTimeMillis() - t0
                DebugLog.i("   OK: ${parts.size} part file(s) from ${outcome.totalPages} pages in $ms ms; " +
                    "sum ${outcome.outputBytes / 1024} KB, original ${outcome.inputBytes / 1024} KB")
                setResult(FileResult(input, ResultStatus.OK, parts, outcome.warnings, null, dir.location, ms, outcome.inputBytes, outcome.outputBytes))
            } catch (e: CancellationException) {
                DebugLog.i("   cancelled")
                setResult(FileResult(input, ResultStatus.CANCELLED, error = Txt.get("detail_cancelled"), location = outDir?.location))
            } catch (e: OutOfMemoryError) {
                DebugLog.e("   Out of memory", e)
                setResult(FileResult(input, ResultStatus.FAILED, error = Txt.get("err_oom")))
            } catch (e: Throwable) {
                DebugLog.e("   Error: ${e.message}", e)
                setResult(FileResult(input, ResultStatus.FAILED, error = if (e is InvalidPasswordException) Txt.get("err_password") else reason(e), location = outDir?.location))
            }
            done += weights[i]
        }

        val end = System.currentTimeMillis()
        val res = _state.value.results.values
        DebugLog.i(
            "──────── End after ${end - start} ms: ${res.count { it.status == ResultStatus.OK }} OK, " +
                "${res.count { it.status == ResultStatus.FAILED }} failed, ${res.count { it.status == ResultStatus.CANCELLED }} cancelled ────────"
        )
        val final = last.copy(
            fraction = if (cancel) last.fraction else 1f,
            finishedAt = end,
            detail = if (cancel) Txt.get("detail_cancelled") else Txt.get("detail_done")
        )
        _state.update { it.copy(progress = final, running = false, cancelRequested = false, lastRunCancelled = cancel) }
        onTick(final)
        cancel = false
    }

    private fun setResult(r: FileResult) {
        _state.update { it.copy(results = it.results + (r.input.key to r)) }
    }

    /** Ausgabeordner: Standardordner, sonst der Ordner der Eingabedatei. */
    private fun targetFolder(input: InputPdf, defaultOut: File?): File {
        if (defaultOut != null) {
            if (!defaultOut.isDirectory) throw IOException(Txt.get("err_out_missing"))
            return defaultOut
        }
        return input.file.parentFile ?: throw IOException(Txt.get("err_cannot_open"))
    }

    private fun reason(e: Throwable) = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName

    /** Nur für Oberflächen-Tests und Bildschirmfotos. */
    internal fun setStateForTest(s: UiState) { _state.value = s }
}
