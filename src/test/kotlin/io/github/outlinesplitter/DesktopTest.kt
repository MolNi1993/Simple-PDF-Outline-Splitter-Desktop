package io.github.outlinesplitter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Dateinamen, Texte, Einstellungen, zweiter Programmstart. */
class DesktopTest {
    @Test
    fun fileNamesFitEverySystem() {
        AppLanguage.set("en")
        assertEquals("A B C", PdfOutlineSplitter.sanitizeFileName("A/B:C?"))
        assertEquals("Kapitel 1", PdfOutlineSplitter.sanitizeFileName("Kapitel 1 . . "))
        assertEquals("Chapter", PdfOutlineSplitter.sanitizeFileName("..."))
        val hindi = PdfOutlineSplitter.sanitizeFileName("अध्याय ".repeat(40))
        assertTrue(hindi.toByteArray().size <= 230)
        // Zeichen außerhalb der Basisebene werden nicht zerschnitten
        val emoji = PdfOutlineSplitter.sanitizeFileName("📚".repeat(100))
        assertTrue(emoji.codePoints().allMatch { it == "📚".codePointAt(0) })
        // Der längste erlaubte Name lässt sich wirklich anlegen, auch mit Nummer und „ (99)“
        val f = File("build/tmp/001 $hindi (99).pdf").apply { parentFile.mkdirs() }
        f.writeText("x"); assertTrue(f.delete())
    }

    @Test
    fun uniqueNames() {
        val taken = setOf("a.pdf", "a (2).pdf")
        assertEquals("a (3).pdf", uniqueName("a.pdf") { it in taken })
        assertEquals("b.pdf", uniqueName("b.pdf") { it in taken })
    }

    @Test
    fun everyLanguageIsComplete() {
        for (code in AppLanguage.codes) {
            AppLanguage.set(code)
            assertTrue(Txt.get("app_tagline").isNotBlank())
            for (n in listOf(0, 1, 2, 5, 11, 21, 100, 1_000_000)) {
                val s = Txt.plural("parts_n", n)
                assertTrue("$code $n: $s", s.isNotBlank() && !s.startsWith("#") && !s.contains('%'))
            }
            assertTrue(Txt.get("progress_done", Txt.plural("parts_n", 3), 1, 2).isNotBlank())
        }
        AppLanguage.set("en")
    }

    @Test
    fun pluralRules() {
        assertEquals(listOf("one", "few", "many", "many", "one", "few"), listOf(1, 3, 5, 11, 21, 104).map { Txt.category("ru", it) })
        assertEquals(listOf("zero", "one", "two", "few", "many", "other"), listOf(0, 1, 2, 7, 45, 100).map { Txt.category("ar", it) })
        assertEquals(listOf("one", "one", "other"), listOf(0, 1, 2).map { Txt.category("fr", it) })
        assertEquals(listOf("other", "one", "other"), listOf(0, 1, 2).map { Txt.category("de", it) })
    }

    @Test
    fun settingsSurviveRestart() {
        val f = File("build/tmp/prefs/settings.properties").apply { parentFile.deleteRecursively() }
        Prefs.init(f)
        Prefs.level = 3
        Prefs.theme = ThemeMode.DARK
        Prefs.defaultOutputDir = File("Ausgabe ü 中文")
        Prefs.init(f)
        assertEquals(3, Prefs.level)
        assertEquals(ThemeMode.DARK, Prefs.theme)
        assertEquals("Ausgabe ü 中文", Prefs.defaultOutputDir!!.path)
        Prefs.defaultOutputDir = null
        Prefs.init(f)
        assertNull(Prefs.defaultOutputDir)
    }

    @Test
    fun secondStartHandsFilesOver() {
        assertNull(SingleInstance.poll())
        SingleInstance.handOver(listOf(File("a ä.pdf"), File("b.pdf")))
        assertEquals(listOf("a ä.pdf", "b.pdf"), SingleInstance.poll()!!.map { it.name })
        assertNull(SingleInstance.poll())
    }
}
