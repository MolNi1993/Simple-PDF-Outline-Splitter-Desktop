package io.github.outlinesplitter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import io.github.outlinesplitter.ui.AppTheme
import io.github.outlinesplitter.ui.LanguageScreen
import io.github.outlinesplitter.ui.MainScreen
import io.github.outlinesplitter.ui.Pickers
import io.github.outlinesplitter.ui.WindowLink
import kotlinx.coroutines.Dispatchers
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/*
 * Rendert die Oberfläche in typischen Zuständen als PNG – ohne Fenster, direkt aus dem Programmcode.
 * Alle Bilder haben dieselbe Größe (1680 × 1140 px). Beispieldaten sind frei erfunden.
 *
 *     ./gradlew screenshots
 */

private const val W = 1120
private const val H = 760
private const val SCALE = 1.5f

private object NoPickers : Pickers {
    override suspend fun file(): File? = null
    override suspend fun files(): List<File> = emptyList()
    override suspend fun folder(title: String): File? = null
    override suspend fun save(suggestedName: String): File? = null
}

private fun shoot(target: File, dark: Boolean = false, w: Int = W, h: Int = H, content: @Composable () -> Unit) {
    val scene = ImageComposeScene((w * SCALE).toInt(), (h * SCALE).toInt(), Density(SCALE), coroutineContext = Dispatchers.Unconfined) {
        AppTheme(dark) { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() } }
    }
    try {
        for (i in 0..24) scene.render(i * 50_000_000L).close() // Animationen auslaufen lassen
        target.parentFile.mkdirs()
        scene.render(25 * 50_000_000L).use { target.writeBytes(it.encodeToData(EncodedImageFormat.PNG)!!.bytes) }
    } finally {
        scene.close()
    }
}

private fun main(target: File, state: UiState, dark: Boolean = false, settings: Boolean = false, w: Int = W, h: Int = H) {
    SplitController.setStateForTest(state)
    shoot(target, dark, w, h) {
        MainScreen(NoPickers, WindowLink(), if (dark) ThemeMode.DARK else ThemeMode.SYSTEM, {}, {}, {}, showSettingsAtStart = settings)
    }
}

// ---------------------------------------------------------------- Beispieldaten (erfunden)

private val folder = File("Documents")
private fun pdf(name: String, size: Long) = InputPdf(File(folder, name), name, size, InputOrigin.FOLDER, folder)
private val handbook = pdf("Handbook.pdf", 12_400_000)
private val workbook = pdf("Workbook.pdf", 8_900_000)

private fun sampleOutline(): OutlineInfo {
    val spec = mutableListOf(0 to ("Preface" to 4), 0 to ("Contents" to 9))
    val chapters = listOf("Getting started", "Planning", "Working with data", "Reports", "Troubleshooting")
    val sections = listOf("Overview", "Step by step", "Examples", "Exercises")
    val starts = listOf(14, 58, 102, 151, 196)
    for (c in chapters.indices) {
        spec += 0 to ("${c + 1}. ${chapters[c]}" to starts[c])
        for (s in sections.indices) spec += 1 to ("${c + 1}.${s + 1} ${sections[s]}" to starts[c] + s * 11)
    }
    spec += 0 to ("Solutions" to 236)
    val nodes = mutableListOf<OutlineNode>()
    val roots = mutableListOf<OutlineNode>()
    var lastTop: OutlineNode? = null
    spec.forEachIndexed { i, (d, tp) ->
        val n = OutlineNode(i, tp.first, d, tp.second, true, if (d == 0) -1 else lastTop!!.id)
        nodes += n
        if (d == 0) { roots += n; lastTop = n } else lastTop!!.children += n
    }
    OutlineReader.computeRanges(nodes, 248)
    return OutlineInfo(nodes, roots, 248, 2, emptyList())
}

private val info = sampleOutline()
private val outlines = mapOf(handbook.key to OutlineState.Loaded(info), workbook.key to OutlineState.Loaded(info))

private fun wholeState() = UiState(inputs = listOf(handbook, workbook), activeKey = handbook.key, outlines = outlines, level = 1)

private fun selectionState() = UiState(
    inputs = listOf(handbook), mode = SplitMode.SELECTION, activeKey = handbook.key, outlines = outlines,
    selections = mapOf(handbook.key to info.nodes.filter { it.title.startsWith("1.2 ") || it.title.startsWith("3. ") }.map { it.id }.toSet())
)

private fun runningState() = UiState(
    inputs = listOf(handbook, workbook), running = true, level = 2, activeKey = handbook.key, outlines = outlines,
    progress = RunProgress(0.37f, System.currentTimeMillis() - 21_000, 0, 2, handbook.name, Txt.get("detail_part", 11, 26, Txt.iso("3.2 Step by step")))
)

private fun finishedState(): UiState {
    val now = System.currentTimeMillis()
    fun st(b: Long, a: Int, f: Int) = PartStats(annotations = a, formFields = f, bytes = b)
    val front = Txt.get("name_front_matter")
    val parts = listOf(
        SplitFile("000 $front.pdf", front, 4, 1, st(148_000, 0, 0)),
        SplitFile("001 Preface.pdf", "", 5, 5, st(76_000, 0, 0)),
        SplitFile("002 Contents.pdf", "", 5, 10, st(90_000, 24, 0)),
        SplitFile("003 1. Getting started.pdf", "", 44, 15, st(2_300_000, 120, 40)),
        SplitFile("004 2. Planning.pdf", "", 44, 59, st(1_900_000, 96, 32)),
        SplitFile("005 3. Working with data.pdf", "", 49, 103, st(2_600_000, 140, 51)),
        SplitFile("006 4. Reports.pdf", "", 45, 152, st(2_100_000, 88, 27)),
        SplitFile("007 5. Troubleshooting.pdf", "", 40, 197, st(1_700_000, 61, 19)),
        SplitFile("008 Solutions.pdf", "", 12, 237, st(736_000, 12, 0)),
    )
    return UiState(
        inputs = listOf(handbook), activeKey = handbook.key, outlines = outlines,
        progress = RunProgress(1f, now - 3_400, 0, 1, handbook.name, Txt.get("detail_done"), finishedAt = now),
        results = mapOf(handbook.key to FileResult(handbook, ResultStatus.OK, parts, location = File(folder, "Handbook").path,
            durationMs = 3_400, inputBytes = 12_400_000, outputBytes = 11_650_000))
    )
}

fun main() {
    Prefs.init()
    val readme = listOf("en", "fr", "de", "ru", "zh", "hi")
    for (code in AppLanguage.codes) {
        AppLanguage.set(code)
        val dir = if (code in readme) File("docs/images/$code") else File("build/screens/$code")
        shoot(File(dir, "1_language.png")) { LanguageScreen(code, {}, {}) }
        main(File(dir, "2_start.png"), UiState())
        main(File(dir, "3_whole.png"), wholeState())
        main(File(dir, "4_select.png"), selectionState())
        main(File(dir, "5_running.png"), runningState())
        main(File(dir, "6_finished.png"), finishedState(), dark = true)
        main(File("build/screens/$code/settings.png"), wholeState(), settings = true)
        main(File("build/screens/$code/narrow.png"), selectionState(), w = 520, h = 760)
        println("$code ok")
    }
}
