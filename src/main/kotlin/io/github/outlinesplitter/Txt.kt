package io.github.outlinesplitter

import java.util.Locale
import java.util.Properties

/**
 * Übersetzte Texte. Quelle ist tools/strings/ (alle Sprachen nebeneinander); tools/gen_strings.py erzeugt daraus
 * die Dateien i18n/<sprache>.properties.
 */
object Txt {
    @Volatile private var texts: Properties = Properties()
    @Volatile private var lang: String = AppInfo.DEFAULT_LANGUAGE

    fun install(code: String) {
        val p = Properties()
        Txt::class.java.getResourceAsStream("/i18n/$code.properties")!!.reader(Charsets.UTF_8).use { p.load(it) }
        texts = p
        lang = code
    }

    fun get(id: String, vararg args: Any?): String {
        val raw = texts.getProperty(id) ?: return "#$id"
        return if (args.isEmpty()) raw else String.format(AppLanguage.locale, raw, *args)
    }

    /** Nutzerinhalt in Anzeige-Texten als eigene Leserichtung einbetten (Arabisch/Urdu); nie für Dateinamen. */
    fun iso(s: String) = "\u2068$s\u2069"

    /** Mengenabhängiger Text; ohne [args] wird die Anzahl selbst eingesetzt. */
    fun plural(id: String, count: Int, vararg args: Any?): String {
        val raw = texts.getProperty("$id.${category(lang, count)}") ?: texts.getProperty("$id.other") ?: return "#$id:$count"
        return if (args.isEmpty()) String.format(AppLanguage.locale, raw, count) else String.format(AppLanguage.locale, raw, *args)
    }

    /** Mengenklasse einer ganzen Zahl nach den Unicode-Regeln (CLDR) für die 11 Sprachen des Programms. */
    fun category(lang: String, n: Int): String {
        val m10 = n % 10
        val m100 = n % 100
        val million = n != 0 && n % 1_000_000 == 0
        return when (lang) {
            "zh" -> "other"
            "hi", "bn" -> if (n == 0 || n == 1) "one" else "other"
            "fr", "pt" -> when { n == 0 || n == 1 -> "one"; million -> "many"; else -> "other" }
            "es" -> when { n == 1 -> "one"; million -> "many"; else -> "other" }
            "ru" -> when {
                m10 == 1 && m100 != 11 -> "one"
                m10 in 2..4 && m100 !in 12..14 -> "few"
                else -> "many"
            }
            "ar" -> when {
                n == 0 -> "zero"; n == 1 -> "one"; n == 2 -> "two"
                m100 in 3..10 -> "few"; m100 in 11..99 -> "many"; else -> "other"
            }
            else -> if (n == 1) "one" else "other" // de, en, ur
        }
    }
}

/** Größen und Zeiten in der Oberflächensprache. */
object Format {
    fun size(bytes: Long): String {
        val loc: Locale = AppLanguage.locale
        return when {
            bytes < 0 -> Txt.get("size_unknown")
            bytes < 1024 -> String.format(loc, "%d B", bytes)
            bytes < 1024 * 1024 -> String.format(loc, "%.0f KB", bytes / 1024.0)
            bytes < 1024L * 1024 * 1024 -> String.format(loc, "%.1f MB", bytes / (1024.0 * 1024))
            else -> String.format(loc, "%.2f GB", bytes / (1024.0 * 1024 * 1024))
        }
    }

    fun duration(ms: Long): String {
        val s = (ms / 1000).coerceAtLeast(0)
        val h = s / 3600
        val loc: Locale = AppLanguage.locale
        return if (h > 0) String.format(loc, "%d:%02d:%02d", h, s % 3600 / 60, s % 60)
        else String.format(loc, "%d:%02d", s / 60, s % 60)
    }
}
