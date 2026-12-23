package io.github.outlinesplitter

import java.util.Properties

/** Name, Version und Adresse des Programms; die Version kommt beim Bauen aus gradle.properties. */
object AppInfo {
    const val NAME = "Outline Splitter"
    const val DEFAULT_LANGUAGE = "en"

    val version: String by lazy {
        Properties().apply {
            AppInfo::class.java.getResourceAsStream("/version.properties")?.use { load(it) }
        }.getProperty("version", "dev")
    }
}
