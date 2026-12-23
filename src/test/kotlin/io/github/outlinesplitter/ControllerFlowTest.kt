package io.github.outlinesplitter

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.encryption.AccessPermission
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/** Gesamter Ablauf: Eingaben, Ausgabeordner, Unterordner, zweiter Lauf ohne Überschreiben, Fehlerfälle. */
class ControllerFlowTest {
    private val base = File("build/flow-test")

    @Before fun setUp() {
        base.deleteRecursively(); base.mkdirs()
        Prefs.init(File(base, "settings.properties"))
        DebugLog.init(File("build/test-logs"))
        DebugLog.activateNow()
        AppLanguage.set("en")
        SplitController.setStateForTest(UiState())
    }

    private fun sample(dir: File, name: String = "Test.pdf"): File {
        dir.mkdirs()
        return File(javaClass.classLoader!!.getResource("Test.pdf")!!.toURI()).copyTo(File(dir, name))
    }

    private fun run(): List<RunProgress> {
        assertTrue(SplitController.tryMarkStarting())
        val ticks = mutableListOf<RunProgress>()
        SplitController.runAll { ticks += it }
        assertFalse(SplitController.state.value.running)
        return ticks
    }

    @Test
    fun fullRunWritesIntoInputFolder() {
        val src = sample(File(base, "in"))
        val input = Storage.describe(src, InputOrigin.SINGLE)
        assertEquals(1 to 0, SplitController.addInputs(listOf(input)))
        // andere Schreibweise desselben Pfads: keine Dublette
        assertEquals(0 to 1, SplitController.addInputs(listOf(Storage.describe(File(src.parentFile, "../in/Test.pdf"), InputOrigin.SINGLE))))

        repeat(2) {
            val ticks = run()
            val r = SplitController.state.value.results[input.key]!!
            assertEquals(r.error, ResultStatus.OK, r.status)
            assertEquals(7, r.parts.size)
            assertEquals(1f, ticks.last().fraction, 0.001f)
            assertTrue(ticks.last().finishedAt != null)
            assertEquals("Done", ticks.last().detail)
        }
        val names = File(src.parentFile, "Test").list()!!.sorted()
        assertEquals(14, names.size) // zweiter Lauf überschreibt nicht, sondern hängt „ (2)“ an
        assertTrue(SplitController.state.value.results[input.key]!!.parts.all { it.fileName.endsWith(" (2).pdf") })
        // Protokoll ist auf Englisch und ohne den Pfad des Benutzerordners
        val log = DebugLog.currentFile!!.readText()
        assertTrue(log.contains("──────── Start: 1 PDF(s)"))
        assertTrue(log.contains("OK: 7 part file(s)"))
        assertFalse(log.contains(System.getProperty("user.home") + File.separator))
        // Zwischendateien sind aufgeräumt
        assertTrue(AppDirs.temp.listFiles()!!.none { it.name.startsWith("src_") })
    }

    @Test
    fun defaultFolderWithoutSubfolder() {
        val out = File(base, "out").apply { mkdirs() }
        Prefs.defaultOutputDir = out
        Prefs.subfolderPerInput = false
        SplitController.addInputs(listOf(Storage.describe(sample(File(base, "in")), InputOrigin.SINGLE)))
        run()
        assertEquals(7, out.list()!!.count { it.endsWith(".pdf") })
        assertEquals(listOf("Test.pdf"), File(base, "in").list()!!.toList())
        // Ordner gelöscht oder Laufwerk abgezogen: verständliche Meldung, nichts wird anderswo abgelegt
        out.deleteRecursively()
        run()
        val r = SplitController.state.value.results.values.single()
        assertEquals(ResultStatus.FAILED, r.status)
        assertEquals(Txt.get("err_out_missing"), r.error)
    }

    @Test
    fun mixedDropFindsPdfsInFolders() {
        val dir = File(base, "mix")
        sample(dir, "b.PDF"); sample(dir, "a.pdf"); File(dir, "notes.txt").writeText("x")
        val single = sample(File(base, "x"), "Einzeln ä.pdf")
        val list = Storage.collect(listOf(dir, single, File(base, "fehlt.pdf")))
        assertEquals(listOf("a.pdf", "b.PDF", "Einzeln ä.pdf"), list.map { it.name })
        assertEquals(listOf(InputOrigin.FOLDER, InputOrigin.FOLDER, InputOrigin.SINGLE), list.map { it.origin })
    }

    @Test
    fun cancelLeavesNoHalfFile() {
        val src = sample(File(base, "in"))
        SplitController.addInputs(listOf(Storage.describe(src, InputOrigin.SINGLE)))
        val out = File(src.parentFile, "Test")
        // bricht ab, sobald die erste Teildatei auftaucht
        val watcher = Thread { while (out.list().isNullOrEmpty()) Thread.sleep(1); SplitController.requestCancel() }.apply { start() }
        run()
        watcher.join()
        val left = out.listFiles()!!
        assertTrue("${left.size}", left.size < 7)
        assertEquals(ResultStatus.CANCELLED, SplitController.state.value.results.values.single().status)
        left.forEach { f -> PDDocument.load(f).use { assertTrue(it.numberOfPages > 0) } }
    }

    @Test
    fun encryptedFiles() {
        fun protect(name: String, user: String) = File(base, name).also { f ->
            PDDocument.load(File(javaClass.classLoader!!.getResource("Test.pdf")!!.toURI())).use { d ->
                d.protect(StandardProtectionPolicy("owner", user, AccessPermission()).apply { encryptionKeyLength = 256 })
                d.save(f)
            }
        }
        // nur Rechte eingeschränkt: lässt sich öffnen und aufteilen
        val a = Storage.describe(protect("rechte.pdf", ""), InputOrigin.SINGLE)
        // Kennwort zum Öffnen: verständliche Meldung
        val b = Storage.describe(protect("kennwort.pdf", "geheim"), InputOrigin.SINGLE)
        SplitController.addInputs(listOf(a, b))
        run()
        val res = SplitController.state.value.results
        assertEquals(res[a.key]!!.error, ResultStatus.OK, res[a.key]!!.status)
        assertEquals(7, res[a.key]!!.parts.size)
        assertEquals(Txt.get("err_password"), res[b.key]!!.error)
        SplitController.loadOutline(b)
        assertEquals(OutlineState.Failed(Txt.get("err_password")), SplitController.state.value.outlines[b.key])
    }
}
