package io.github.outlinesplitter.ui

import io.github.outlinesplitter.AppDirs
import io.github.outlinesplitter.DebugLog
import io.github.outlinesplitter.Prefs
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitDialogParent
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.dialogs.openFileSaver
import java.awt.Window
import java.io.File

/** Auswahl-Dialoge des Betriebssystems (Windows: Explorer-Dialog, Linux: Dialog des Desktops über xdg-desktop-portal). */
interface Pickers {
    suspend fun file(): File?
    suspend fun files(): List<File>
    suspend fun folder(title: String): File?
    suspend fun save(suggestedName: String): File?
}

class NativePickers(private val window: Window) : Pickers {
    private fun settings(title: String?) = FileKitDialogSettings(title = title, parent = FileKitDialogParent.awt(window))

    /** Zuletzt benutzter Ordner – der Dialog öffnet sich dort wieder. */
    private var lastDir: File?
        get() = Prefs.string("last_dir")?.let(::File)?.takeIf { it.isDirectory }
        set(v) = Prefs.put("last_dir", v?.path)

    private suspend fun <T> guarded(fallback: T, block: suspend () -> T): T = try { block() } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        DebugLog.e("File dialog failed", e)
        fallback
    }

    override suspend fun file(): File? = guarded(null) {
        FileKit.openFilePicker(FileKitType.File("pdf"), FileKitMode.Single, lastDir?.let(::PlatformFile), settings(tr("input_title")))
            ?.file?.also { lastDir = it.parentFile }
    }

    override suspend fun files(): List<File> = guarded(emptyList()) {
        FileKit.openFilePicker(FileKitType.File("pdf"), FileKitMode.Multiple(), lastDir?.let(::PlatformFile), settings(tr("input_title")))
            .orEmpty().map { it.file }.also { l -> l.firstOrNull()?.let { lastDir = it.parentFile } }
    }

    override suspend fun folder(title: String): File? = guarded(null) {
        FileKit.openDirectoryPicker(lastDir?.let(::PlatformFile), settings(title))?.file
    }

    override suspend fun save(suggestedName: String): File? = guarded(null) {
        FileKit.openFileSaver(suggestedName.removeSuffix(".txt"), "txt", null as PlatformFile?, settings(tr("menu_log_save").trimEnd(' ', '…')))?.file
    }

    companion object {
        fun init() = FileKit.init("outline-splitter", AppDirs.config, AppDirs.temp)
    }
}
