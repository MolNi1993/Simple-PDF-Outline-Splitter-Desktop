package io.github.outlinesplitter

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Properties

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Dauerhafte Einstellungen (überleben Neustart und Zurücksetzen), gespeichert in settings.properties. */
object Prefs {
    private val props = Properties()
    private var file: File? = null

    @Synchronized
    fun init(target: File = File(AppDirs.config, "settings.properties")) {
        props.clear()
        file = target
        runCatching { if (target.isFile) target.reader(Charsets.UTF_8).use { props.load(it) } }
    }

    @Synchronized
    fun string(key: String): String? = props.getProperty(key)

    @Synchronized
    fun put(key: String, value: String?) {
        if (value == null) props.remove(key) else props.setProperty(key, value)
        val f = file ?: return
        // Erst vollständig schreiben, dann austauschen – ein Absturz hinterlässt nie eine halbe Datei
        runCatching {
            f.parentFile?.mkdirs()
            val tmp = File(f.path + ".tmp")
            tmp.writer(Charsets.UTF_8).use { props.store(it, null) }
            runCatching { Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE) }
                .recoverCatching { Files.move(tmp.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING) }.getOrThrow()
        }.onFailure { DebugLog.w("Settings could not be saved", it) }
    }

    private fun bool(key: String, default: Boolean) = string(key)?.toBooleanStrictOrNull() ?: default
    fun int(key: String, default: Int) = string(key)?.toIntOrNull() ?: default

    var defaultOutputDir: File?
        get() = string("default_output_dir")?.takeIf { it.isNotBlank() }?.let(::File)
        set(v) = put("default_output_dir", v?.path)

    /** Für jede Eingabedatei einen eigenen Unterordner anlegen (verhindert Namenskollisionen). */
    var subfolderPerInput: Boolean
        get() = bool("subfolder_per_input", true)
        set(v) = put("subfolder_per_input", v.toString())

    var mode: SplitMode
        get() = runCatching { SplitMode.valueOf(string("mode") ?: "WHOLE") }.getOrDefault(SplitMode.WHOLE)
        set(v) = put("mode", v.name)

    /** Ganzes PDF: aufteilen bis zu dieser Gliederungsebene (1 = oberste). */
    var level: Int
        get() = int("level", 1).coerceIn(1, 9)
        set(v) = put("level", v.toString())

    var mergeSelection: Boolean
        get() = bool("merge", false)
        set(v) = put("merge", v.toString())

    var sharePages: Boolean
        get() = bool("share_pages", true)
        set(v) = put("share_pages", v.toString())

    var keepPageNumbers: Boolean
        get() = bool("keep_page_numbers", true)
        set(v) = put("keep_page_numbers", v.toString())

    var attachmentsInEveryPart: Boolean
        get() = bool("attachments_every_part", true)
        set(v) = put("attachments_every_part", v.toString())

    /** Verlustfrei verkleinern (Text-Kodierung von Bildern/Inhalten entfernen). */
    var shrinkLossless: Boolean
        get() = bool("shrink_lossless", true)
        set(v) = put("shrink_lossless", v.toString())

    var theme: ThemeMode
        get() = runCatching { ThemeMode.valueOf(string("theme") ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM)
        set(v) = put("theme", v.name)
}
