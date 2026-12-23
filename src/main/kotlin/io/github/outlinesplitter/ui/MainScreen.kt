package io.github.outlinesplitter.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragData
import androidx.compose.ui.draganddrop.dragData
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.outlinesplitter.AppDirs
import io.github.outlinesplitter.AppInfo
import io.github.outlinesplitter.DebugLog
import io.github.outlinesplitter.DesktopIntegration
import io.github.outlinesplitter.InputOrigin
import io.github.outlinesplitter.InputPdf
import io.github.outlinesplitter.OutlineState
import io.github.outlinesplitter.Prefs
import io.github.outlinesplitter.SplitController
import io.github.outlinesplitter.SplitMode
import io.github.outlinesplitter.SplitRunner
import io.github.outlinesplitter.Storage
import io.github.outlinesplitter.ThemeMode
import io.github.outlinesplitter.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URI

/** Verbindung zwischen Fenster (Titelleiste, Tastatur, „Öffnen mit“) und Oberfläche. */
class WindowLink {
    /** Tastenkürzel mit Strg; true = verarbeitet. */
    var onShortcut: (key: Key, shift: Boolean) -> Boolean = { _, _ -> false }
    /** Nimmt Dateien von außen an (zweiter Programmstart, „Öffnen mit“, Hineinziehen); null = gerade nicht möglich. */
    var sink: ((List<File>) -> Unit)? = null
        set(v) { field = v; if (v != null && waiting.isNotEmpty()) { val w = waiting.toList(); waiting.clear(); v(w) } }
    private val waiting = mutableListOf<File>()

    /** Dateien in die Liste aufnehmen – während der Sprachwahl oder eines Laufs warten sie, bis es weitergeht. */
    fun addFiles(files: List<File>) { sink?.invoke(files) ?: run { waiting += files } }
    /** Schließen des Fensters: fragt nach, solange ein Lauf aktiv ist. */
    var requestExit: () -> Unit = {}
}

/** Ab dieser Breite stehen Einstellungen links und Gliederung/Ergebnisse rechts. */
private val WIDE = 880.dp

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainScreen(
    pickers: Pickers,
    link: WindowLink,
    theme: ThemeMode,
    onTheme: (ThemeMode) -> Unit,
    onExit: () -> Unit,
    onLanguage: (String) -> Unit,
    /** Nur für Kontrollbilder: Einstellungen mit aufgeklappter Sprachliste zeigen. */
    showSettingsAtStart: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val state by SplitController.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    var defaultOut by remember { mutableStateOf(Prefs.defaultOutputDir) }
    var subfolder by remember { mutableStateOf(Prefs.subfolderPerInput) }
    var adding by remember { mutableStateOf(false) }
    var dialogOpen by remember { mutableStateOf(false) }

    var menuOpen by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showLogList by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showLogSettings by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(showSettingsAtStart) }
    var showOptions by remember { mutableStateOf(false) }
    var sharePages by remember { mutableStateOf(Prefs.sharePages) }
    var keepNumbers by remember { mutableStateOf(Prefs.keepPageNumbers) }
    var attachEvery by remember { mutableStateOf(Prefs.attachmentsInEveryPart) }
    var shrink by remember { mutableStateOf(Prefs.shrinkLossless) }
    // zugeklappte Gliederungspunkte je PDF (Standard: alles aufgeklappt)
    var collapsed by remember { mutableStateOf<Map<String, Set<Int>>>(emptyMap()) }
    var logToView by remember { mutableStateOf<File?>(null) }
    var dropHover by remember { mutableStateOf(false) }

    val activeInput = state.inputs.firstOrNull { it.key == state.activeKey } ?: state.inputs.firstOrNull()

    // Gliederung der angezeigten PDF lesen (Auswahl bzw. Vorschau)
    LaunchedEffect(activeInput?.key) {
        val inp = activeInput ?: return@LaunchedEffect
        if (state.outlines[inp.key] == null) withContext(Dispatchers.IO) { SplitController.loadOutline(inp) }
    }

    fun addAll(loader: () -> List<InputPdf>) {
        adding = true
        scope.launch {
            val list = withContext(Dispatchers.IO) {
                runCatching(loader).onFailure { DebugLog.e("Selection could not be read", it) }.getOrDefault(emptyList())
            }
            val (added, dup) = SplitController.addInputs(list)
            adding = false
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(
                when {
                    list.isEmpty() -> tr("snack_no_pdfs_found")
                    dup > 0 -> tr("snack_added_dup", added, dup)
                    else -> tr("snack_added_total", added, SplitController.state.value.inputs.size)
                }
            )
        }
    }

    /** Öffnet einen Dialog des Betriebssystems – nie zwei gleichzeitig. */
    fun <T> pick(dialog: suspend () -> T?, then: (T) -> Unit) {
        if (dialogOpen || state.running) return
        dialogOpen = true
        scope.launch {
            try { dialog()?.let(then) } finally { dialogOpen = false }
        }
    }

    fun pickSingle() = pick({ pickers.file() }) { f -> addAll { listOf(Storage.describe(f, InputOrigin.SINGLE)) } }
    fun pickMulti() = pick({ pickers.files().takeIf { it.isNotEmpty() } }) { l -> addAll { l.map { Storage.describe(it, InputOrigin.MULTI) } } }
    fun pickFolder() = pick({ pickers.folder(tr("input_title")) }) { d -> addAll { Storage.listPdfs(d) } }
    fun pickDefaultOut() = pick({ pickers.folder(tr("default_out_label")) }) { d ->
        Prefs.defaultOutputDir = d
        defaultOut = d
        DebugLog.i("Default output folder set: ${d.path}")
    }

    fun saveLog(f: File) {
        if (dialogOpen) return
        dialogOpen = true
        scope.launch {
            val target = try { pickers.save(f.name) } finally { dialogOpen = false } ?: return@launch
            val ok = withContext(Dispatchers.IO) { runCatching { f.copyTo(target, overwrite = true) }.isSuccess }
            snackbar.showSnackbar(tr(if (ok) "snack_log_saved" else "snack_save_failed"))
        }
    }

    fun showCurrentLog() {
        val f = DebugLog.currentFile
        if (f != null && f.exists()) logToView = f
        else {
            showLogList = true
            scope.launch { snackbar.showSnackbar(tr("snack_no_log_yet")) }
        }
    }

    fun reset() {
        if (state.running) showResetConfirm = true
        else { SplitController.reset(); collapsed = emptyMap() }
    }

    val canStart = state.runnable.isNotEmpty() && !adding && !state.running
    val anyDialog = showExitConfirm || showResetConfirm || showLogList || showAbout || showLogSettings || showSettings || logToView != null

    // ---- Fenster ----
    val shortcut by rememberUpdatedState<(Key, Boolean) -> Boolean> { key, shift ->
        if (anyDialog) false else when (key) {
            Key.O -> { if (shift) pickFolder() else pickMulti(); true }
            Key.Enter, Key.NumPadEnter -> { if (canStart) SplitRunner.start(); true }
            Key.Comma -> { showSettings = true; true }
            Key.L -> { showCurrentLog(); true }
            else -> false
        }
    }
    val running by rememberUpdatedState(state.running)
    DisposableEffect(link) {
        link.onShortcut = { k, s -> shortcut(k, s) }
        link.requestExit = { if (running) showExitConfirm = true else onExit() }
        onDispose { link.onShortcut = { _, _ -> false }; link.sink = null; link.requestExit = onExit }
    }
    LaunchedEffect(link, state.running) {
        link.sink = if (state.running) null else { files -> if (files.isNotEmpty()) addAll { Storage.collect(files) } }
    }

    // ---- Hineinziehen ----
    val dropTarget = remember {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) { dropHover = true }
            override fun onExited(event: DragAndDropEvent) { dropHover = false }
            override fun onEnded(event: DragAndDropEvent) { dropHover = false }
            override fun onDrop(event: DragAndDropEvent): Boolean {
                dropHover = false
                val files = (event.dragData() as? DragData.FilesList)?.readFiles()
                    ?.mapNotNull { runCatching { File(URI(it)) }.getOrNull() }.orEmpty()
                if (files.isEmpty()) return false
                link.addFiles(files)
                return true
            }
        }
    }

    // ---- Zeitanzeige ----
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(state.running) {
        while (state.running) {
            now = System.currentTimeMillis()
            delay(250)
        }
        now = System.currentTimeMillis()
    }

    // ================= Listenabschnitte =================

    fun LazyListScope.modeSection() {
        item(key = "mode") { ModeCard(state) }
        item(key = "mode-gap") { Gap() }
    }

    fun LazyListScope.inputSection() {
        item(key = "input-head") {
            CardPiece(top = true, bottom = state.inputs.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("input_title"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    if (adding) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else CountPill(state.inputs.size)
                }
                Text(tr("input_hint"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PickButton(tr("pick_file"), AppIcons.File, !state.running, Modifier.weight(1f)) { pickSingle() }
                    PickButton(tr("pick_multi"), AppIcons.Files, !state.running, Modifier.weight(1f)) { pickMulti() }
                    PickButton(tr("pick_folder"), AppIcons.Folder, !state.running, Modifier.weight(1f)) { pickFolder() }
                }
                if (state.inputs.isEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        tr("input_empty"),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
            }
        }
        itemsIndexed(state.inputs, key = { _, it -> "in:" + it.key }) { idx, input ->
            CardPiece(top = false, bottom = idx == state.inputs.lastIndex, vertical = 0.dp) {
                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                InputRow(input, state) { SplitController.removeInput(input.key) }
                if (idx == state.inputs.lastIndex) Spacer(Modifier.height(8.dp))
            }
        }
        item(key = "input-gap") { Gap() }
    }

    fun LazyListScope.outputSection() {
        item(key = "output") {
            SectionCard {
                Text(tr("output_title"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(AppIcons.Folder, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(tr("default_out_label"), style = MaterialTheme.typography.labelLarge)
                        Text(
                            defaultOut?.let { iso(it.path) } ?: tr("default_out_none"),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (defaultOut != null) {
                        TextButton(onClick = {
                            Prefs.defaultOutputDir = null
                            defaultOut = null
                            DebugLog.i("Default output folder removed")
                        }, enabled = !state.running) { Text(tr("btn_remove")) }
                        Spacer(Modifier.width(4.dp))
                    }
                    FilledTonalButton(onClick = { pickDefaultOut() }, enabled = !state.running) {
                        Text(tr(if (defaultOut == null) "btn_set" else "btn_change"))
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                OptionSwitch(tr("subfolder_title"), tr("subfolder_desc"), subfolder, !state.running) {
                    subfolder = it; Prefs.subfolderPerInput = it
                    DebugLog.i("Subfolder per PDF: $it")
                }
                TextButton(onClick = { showOptions = !showOptions }, contentPadding = PaddingValues(end = 12.dp)) {
                    Icon(if (showOptions) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                    Text(tr(if (showOptions) "hide_options" else "more_options"))
                }
                AnimatedVisibility(showOptions) {
                    Column {
                        OptionSwitch(tr("opt_share_title"), tr("opt_share_desc"), sharePages, !state.running) {
                            sharePages = it; Prefs.sharePages = it; SplitController.recomputeRanges(it); DebugLog.i("Shared pages: $it")
                        }
                        OptionSwitch(tr("opt_keep_numbers_title"), tr("opt_keep_numbers_desc"), keepNumbers, !state.running) {
                            keepNumbers = it; Prefs.keepPageNumbers = it; DebugLog.i("Original page numbers: $it")
                        }
                        OptionSwitch(tr("opt_attach_title"), tr("opt_attach_desc"), attachEvery, !state.running) {
                            attachEvery = it; Prefs.attachmentsInEveryPart = it; DebugLog.i("Attachments in every part: $it")
                        }
                        OptionSwitch(tr("opt_shrink_title"), tr("opt_shrink_desc"), shrink, !state.running) {
                            shrink = it; Prefs.shrinkLossless = it; DebugLog.i("Shrink losslessly: $it")
                        }
                    }
                }
            }
        }
        item(key = "output-gap") { Gap() }
    }

    fun LazyListScope.progressSection() {
        state.progress?.let { p ->
            item(key = "progress") { ProgressCard(p, state, now) }
            item(key = "progress-gap") { Gap() }
        }
    }

    fun LazyListScope.resultSection() {
        val results = state.inputs.mapNotNull { state.results[it.key] }
        if (results.isEmpty()) return
        item(key = "results-title") {
            Text(tr("results_title"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 2.dp, bottom = 8.dp))
        }
        items(results, key = { "r:" + it.input.key }) { Column { ResultCard(it); Gap() } }
    }

    fun LazyListScope.outlineSection() {
        val key = activeInput?.key
        val coll = key?.let { collapsed[it] }.orEmpty()
        item(key = "outline-head") {
            OutlineHead(state, activeInput, coll, onCollapsed = { c -> if (key != null) collapsed = collapsed + (key to c) },
                onReload = { activeInput?.let { inp -> scope.launch(Dispatchers.IO) { SplitController.loadOutline(inp, force = true) } } })
        }
        val loaded = key?.let { state.outlines[it] } as? OutlineState.Loaded
        if (loaded != null && key != null) {
            val vis = visibleNodes(loaded.info.nodes, coll)
            val sel = state.selections[key].orEmpty()
            itemsIndexed(vis, key = { _, n -> "o:$key:${n.id}" }) { idx, n ->
                OutlineRow(
                    node = n, selected = n.id in sel, expanded = n.id !in coll, last = idx == vis.lastIndex,
                    enabled = !state.running,
                    // Ganzes PDF: nur Vorschau, welche Punkte eine neue Datei beginnen
                    preview = state.mode == SplitMode.WHOLE, startsPart = n.depth < state.level && n.page >= 0,
                    onToggle = { SplitController.toggle(key, n.id) },
                    onExpand = { collapsed = collapsed + (key to (if (n.id in coll) coll - n.id else coll + n.id)) }
                )
            }
        }
        item(key = "outline-gap") { Gap() }
    }

    // ================= Aufbau =================

    Scaffold(
        modifier = Modifier.dragAndDropTarget(shouldStartDragAndDrop = { it.dragData() is DragData.FilesList }, target = dropTarget),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(AppInfo.NAME, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        tr("app_tagline") + " · " + iso("v" + AppInfo.version),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, tr("menu")) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        @Composable
                        fun entry(text: String, icon: ImageVector, action: () -> Unit) = DropdownMenuItem(
                            text = { Text(text) }, leadingIcon = { Icon(icon, null) }, onClick = { menuOpen = false; action() }
                        )
                        entry(tr("menu_settings"), Icons.Default.Settings) { showSettings = true }
                        HorizontalDivider()
                        entry(tr("menu_log_show"), AppIcons.Log) { showCurrentLog() }
                        entry(tr("menu_log_settings"), AppIcons.Log) { showLogSettings = true }
                        entry(tr("menu_log_save"), AppIcons.File) { DebugLog.currentFile?.takeIf { it.exists() }?.let { saveLog(it) } ?: showCurrentLog() }
                        entry(tr("menu_log_all"), AppIcons.Files) { showLogList = true }
                        entry(tr("menu_log_folder"), AppIcons.Folder) { DesktopIntegration.open(DebugLog.logDir) }
                        HorizontalDivider()
                        entry(tr("menu_about"), Icons.Default.Info) { showAbout = true }
                    }
                }
            }
        },
        bottomBar = {
            BottomBar(
                state = state, canStart = canStart,
                onStart = { SplitRunner.start() }, onCancel = { SplitController.requestCancel() },
                onReset = { reset() }, onExit = { link.requestExit() }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val leftState = rememberLazyListState()
            val rightState = rememberLazyListState()
            // Beim Start eines Laufs den Fortschritt ins Blickfeld holen
            val wide = maxWidth >= WIDE
            LaunchedEffect(state.running) { if (state.running) (if (wide) rightState else leftState).animateScrollToItem(0) }
            // Nach einem Lauf auf „Punkte auswählen“ gewechselt: die Gliederung steht unter den Ergebnissen
            LaunchedEffect(state.mode) {
                if (wide && state.mode == SplitMode.SELECTION && !state.running && state.results.isNotEmpty())
                    rightState.animateScrollToItem(3 + state.inputs.count { it.key in state.results })
            }
            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    ScrollColumn(leftState, Modifier.weight(1f)) {
                        modeSection(); inputSection(); outputSection()
                    }
                    Box(Modifier.weight(1f)) {
                        if (state.inputs.isEmpty()) DropZone(dropHover) { pickMulti() }
                        else ScrollColumn(rightState, Modifier) {
                            progressSection(); resultSection(); outlineSection()
                        }
                    }
                }
            } else {
                ScrollColumn(leftState, Modifier) {
                    progressSection(); modeSection(); inputSection()
                    if (state.mode == SplitMode.SELECTION) outlineSection()
                    outputSection(); resultSection()
                }
            }
            if (dropHover && state.inputs.isNotEmpty()) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))) { DropZone(true) {} }
            }
        }
    }

    // ================= Dialoge =================
    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(tr("dlg_exit_title")) },
            text = { Text(tr("dlg_exit_text")) },
            confirmButton = { TextButton(onClick = { showExitConfirm = false; onExit() }) { Text(tr("btn_exit")) } },
            dismissButton = { TextButton(onClick = { showExitConfirm = false }) { Text(tr("btn_keep_running")) } }
        )
    }
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(tr("dlg_reset_title")) },
            text = { Text(tr("dlg_reset_text")) },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    SplitController.requestCancel()
                    scope.launch {
                        while (SplitController.state.value.running) delay(100)
                        SplitController.reset()
                        collapsed = emptyMap()
                    }
                }) { Text(tr("btn_cancel_and_reset")) }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text(tr("btn_no")) } }
        )
    }
    if (showAbout) {
        val licenses = remember { AppDirs.programDir?.let { File(it, "licenses") }?.takeIf { it.isDirectory } }
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text(AppInfo.NAME) },
            text = {
                Text(
                    tr("about_version", AppInfo.version) + "\n\n" + tr("about_text") + "\n\n" + tr("about_log", DebugLog.statusText()),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text(tr("btn_ok")) } },
            dismissButton = licenses?.let { { TextButton(onClick = { DesktopIntegration.open(it) }) { Text(tr("btn_licenses")) } } }
        )
    }
    if (showSettings) {
        SettingsDialog(
            theme = theme, onTheme = onTheme,
            onDismiss = { showSettings = false },
            onLanguage = { code -> showSettings = false; onLanguage(code) },
            onLogSettings = { showSettings = false; showLogSettings = true },
            languagesOpen = showSettingsAtStart
        )
    }
    if (showLogSettings) {
        LogSettingsDialog(onDismiss = { showLogSettings = false }, onShowLogs = { showLogSettings = false; showLogList = true })
    }
    if (showLogList) {
        LogListDialog(onDismiss = { showLogList = false }, onOpen = { showLogList = false; logToView = it })
    }
    logToView?.let { f ->
        LogViewerDialog(
            file = f, onDismiss = { logToView = null },
            onFolder = { DesktopIntegration.open(DebugLog.logDir) }, onSave = { saveLog(f) }
        )
    }
}

/** Liste mit Bildlaufleiste; auf breiten Fenstern stehen zwei davon nebeneinander. */
@Composable
private fun ScrollColumn(listState: LazyListState, modifier: Modifier, content: LazyListScope.() -> Unit) {
    Box(modifier.fillMaxSize()) {
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp), content = content)
        VerticalScrollbar(rememberScrollbarAdapter(listState), Modifier.align(Alignment.CenterEnd).fillMaxHeight().padding(vertical = 4.dp, horizontal = 2.dp))
    }
}

/** Fläche zum Hineinziehen; ein Klick öffnet die Dateiauswahl. */
@Composable
private fun DropZone(hover: Boolean, onClick: () -> Unit) {
    val line = if (hover) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val fill = if (hover) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
    Column(
        Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 14.dp)
            .clip(RoundedCornerShape(16.dp)).background(fill)
            .drawBehind {
                val w = 2.dp.toPx()
                drawRoundRect(
                    line, cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(w, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9.dp.toPx(), 7.dp.toPx())))
                )
            }
            .clickable(onClick = onClick).padding(32.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(AppIcons.Files, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(16.dp))
        Text(tr("drop_title"), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(tr("drop_hint"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** Untere Leiste: Zurücksetzen, Beenden und der Startknopf (immer sichtbar). */
@Composable
private fun BottomBar(
    state: UiState, canStart: Boolean,
    onStart: () -> Unit, onCancel: () -> Unit, onReset: () -> Unit, onExit: () -> Unit
) {
    Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            val wide = maxWidth >= WIDE
            val reset: @Composable (Modifier) -> Unit = { m ->
                OutlinedButton(onClick = onReset, modifier = m.heightIn(min = 44.dp), enabled = state.inputs.isNotEmpty() || state.progress != null) {
                    Icon(AppIcons.Reset, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("btn_reset"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            val exit: @Composable (Modifier) -> Unit = { m ->
                Button(
                    onClick = onExit, modifier = m.heightIn(min = 44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(AppIcons.Power, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("btn_exit"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            val main: @Composable (Modifier) -> Unit = { m ->
                if (state.running) OutlinedButton(
                    onClick = onCancel, enabled = !state.cancelRequested, modifier = m.heightIn(min = 44.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(tr(if (state.cancelRequested) "btn_cancelling" else "btn_cancel"), fontSize = 16.sp, maxLines = 1) }
                else Button(onClick = onStart, enabled = canStart, modifier = m.heightIn(min = 44.dp)) {
                    Icon(AppIcons.Split, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        when {
                            state.mode == SplitMode.SELECTION -> when {
                                state.selectedCount == 0 -> tr("btn_tick_points")
                                state.merge -> tr("btn_export_merged", state.selectedCount)
                                else -> tr("btn_export_selected", state.selectedCount)
                            }
                            state.inputs.size <= 1 -> tr("btn_split_now")
                            else -> tr("btn_split_now_n", state.inputs.size)
                        },
                        fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (wide) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp)) { reset(Modifier.weight(1f)); exit(Modifier.weight(1f)) }
                Spacer(Modifier.width(8.dp))
                main(Modifier.weight(1f))
            } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                main(Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { reset(Modifier.weight(1f)); exit(Modifier.weight(1f)) }
            }
        }
    }
}
