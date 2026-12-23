package io.github.outlinesplitter

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.nio.file.Files

enum class InputOrigin { SINGLE, MULTI, FOLDER }

/** Eine ausgewählte Eingabedatei. [folder] ist gesetzt, wenn sie über „Ordner“ gewählt wurde. */
data class InputPdf(
    val file: File,
    val name: String,
    val size: Long,
    val origin: InputOrigin,
    val folder: File? = null
) {
    val key: String get() = file.path
}

object Storage {
    fun isPdf(f: File) = f.isFile && f.name.endsWith(".pdf", ignoreCase = true)

    fun describe(f: File, origin: InputOrigin, folder: File? = null): InputPdf {
        // Einheitliche Schreibweise des Pfads, damit dieselbe Datei nicht doppelt in der Liste landet
        val c = runCatching { f.canonicalFile }.getOrDefault(f.absoluteFile)
        return InputPdf(c, c.name, c.length(), origin, folder)
    }

    /** Alle PDFs (oberste Ebene) eines Ordners. */
    fun listPdfs(folder: File): List<InputPdf> =
        folder.listFiles { f -> isPdf(f) }.orEmpty()
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
            .map { describe(it, InputOrigin.FOLDER, folder) }

    /** Gemischte Auswahl aus Dateien und Ordnern (Hineinziehen, Kommandozeile, „Öffnen mit“). */
    fun collect(paths: List<File>): List<InputPdf> {
        val files = paths.filter { isPdf(it) }
        val origin = if (files.size > 1) InputOrigin.MULTI else InputOrigin.SINGLE
        return paths.flatMap { p ->
            when {
                p.isDirectory -> listPdfs(p)
                isPdf(p) -> listOf(describe(p, origin))
                else -> emptyList()
            }
        }
    }
}

// ---------- Ausgabe ----------

/** Ein vorbereiteter Ausgabeordner, in den die Teildateien geschrieben werden. */
class OutputDir private constructor(val dir: File) {
    val location: String get() = dir.path
    private val existing = dir.list().orEmpty().map { it.lowercase() }.toMutableSet()

    /**
     * Reserviert die Dateinamen eines Laufs vorab (bei Namensgleichheit „ (2)“ usw.), damit Links zwischen den
     * Teilen die endgültigen Namen kennen. Vorhandene Dateien werden nie überschrieben.
     */
    fun reserve(fileNames: List<String>): List<String> = fileNames.map { f ->
        // Zusätzlich direkt am Dateisystem prüfen (Unicode-Namen, parallel angelegte Dateien)
        uniqueName(fitPath(f)) { it.lowercase() in existing || File(dir, it).exists() }.also { existing += it.lowercase() }
    }

    /** Windows: der ganze Pfad bleibt unter 260 Zeichen, damit Explorer und PDF-Programme die Datei öffnen können. */
    private fun fitPath(name: String): String {
        if (!AppDirs.isWindows) return name
        val room = 259 - dir.path.length - 1 - RESERVE_SUFFIX
        if (name.length <= room || room < 20) return name
        return FileNames.cut(name.removeSuffix(".pdf"), room - 4, Int.MAX_VALUE) + ".pdf"
    }

    /** Öffnet eine zuvor reservierte Datei. */
    fun create(reservedName: String): OutputStream = BufferedOutputStream(FileOutputStream(File(dir, reservedName)), 256 * 1024)

    /** Entfernt eine unvollständig geschriebene Datei wieder. */
    fun delete(actualName: String) { File(dir, actualName).delete() }

    companion object {
        private const val RESERVE_SUFFIX = 6 // Platz für „ (99)“

        /** Standardordner, sonst Ordner der Eingabedatei; auf Wunsch mit Unterordner. */
        fun prepare(parent: File, subfolder: String?): OutputDir {
            val target = if (subfolder == null) parent else File(parent, subfolder)
            // Beschreibbarkeit zuerst am vorhandenen Ordner prüfen, damit die Meldung den richtigen Grund nennt
            val probe = if (target.isDirectory) target else parent
            if (!Files.isWritable(probe.toPath())) throw IOException(Txt.get("err_no_write_in", probe.path))
            if (!target.isDirectory && !target.mkdirs()) throw IOException(Txt.get("err_mkdir", target.path))
            return OutputDir(target)
        }
    }
}

/** Hängt bei Namensgleichheit „ (2)“, „ (3)“ … an – vorhandene Dateien werden nie überschrieben. */
fun uniqueName(fileName: String, taken: (String) -> Boolean): String {
    if (!taken(fileName)) return fileName
    val base = fileName.substringBeforeLast('.', fileName)
    val ext = fileName.substringAfterLast('.', "").let { if (it.isEmpty()) "" else ".$it" }
    var n = 2
    while (taken("$base ($n)$ext")) n++
    return "$base ($n)$ext"
}

object FileNames {
    /**
     * Kürzt auf höchstens [maxChars] Zeichen und [maxBytes] Bytes (UTF-8), ohne ein Zeichen zu zerschneiden.
     * Linux begrenzt Dateinamen auf 255 Bytes; in Hindi, Chinesisch oder Arabisch sind das weit weniger Zeichen.
     */
    fun cut(s: String, maxChars: Int, maxBytes: Int): String {
        var chars = 0
        var bytes = 0
        while (chars < s.length) {
            val cp = s.codePointAt(chars)
            val n = Character.charCount(cp)
            val b = when { cp < 0x80 -> 1; cp < 0x800 -> 2; cp < 0x10000 -> 3; else -> 4 }
            if (chars + n > maxChars || bytes + b > maxBytes) break
            chars += n
            bytes += b
        }
        return if (chars == s.length) s else s.substring(0, chars).trim().trimEnd('.', ' ')
    }
}
