package io.github.outlinesplitter.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.outlinesplitter.AppInfo
import io.github.outlinesplitter.AppLanguage
import io.github.outlinesplitter.DebugLog
import io.github.outlinesplitter.Format
import io.github.outlinesplitter.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.DateFormat
import java.util.Date

// ================= Einstellungen =================

/** Einstellungen: Sprache der Oberfläche (Liste eingeklappt), Farbschema und Zugang zu den Protokoll-Einstellungen. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsDialog(
    theme: ThemeMode, onTheme: (ThemeMode) -> Unit,
    onDismiss: () -> Unit, onLanguage: (String) -> Unit, onLogSettings: () -> Unit, languagesOpen: Boolean = false
) {
    val current = AppLanguage.code
    var open by remember { mutableStateOf(languagesOpen) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.padding(vertical = 24.dp),
        title = { Text(tr("settings_title")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                // ---- Sprache ----
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { open = !open }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("language_title"), style = MaterialTheme.typography.labelLarge)
                        Text(
                            AppLanguage.nativeNames[current] ?: current,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        if (open) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        tr(if (open) "cd_collapse" else "cd_expand")
                    )
                }
                AnimatedVisibility(open) {
                    Column { LanguageOptions(current, onLanguage) }
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                // ---- Farbschema ----
                Text(tr("theme_title"), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ThemeMode.SYSTEM to "theme_system", ThemeMode.LIGHT to "theme_light", ThemeMode.DARK to "theme_dark").forEach { (m, label) ->
                        FilterChip(selected = theme == m, onClick = { onTheme(m) }, label = { Text(tr(label)) })
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                // ---- Debug-Protokoll ----
                Text(tr("log_title"), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onLogSettings, modifier = Modifier.fillMaxWidth()) {
                    Icon(AppIcons.Log, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("menu_log_settings"))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("btn_close")) } }
    )
}

/** Die 11 Sprachen: Name in der Sprache selbst, darunter der Name in der aktuellen Oberflächensprache. */
@Composable
internal fun LanguageOptions(current: String, onPick: (String) -> Unit) {
    val ui = AppLanguage.locale
    AppLanguage.codes.forEach { code ->
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp)
                .clip(RoundedCornerShape(8.dp))
                .selectable(selected = code == current, onClick = { onPick(code) }, role = Role.RadioButton)
                .padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = code == current, onClick = null)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    AppLanguage.nativeNames[code] ?: code,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (code == current) FontWeight.SemiBold else FontWeight.Normal
                )
                val local = AppLanguage.displayName(code, ui)
                if (code != current && local.isNotBlank() && local != AppLanguage.nativeNames[code]) {
                    Text(local, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ================= Sprachwahl beim ersten Start =================

@Composable
fun LanguageScreen(current: String, onPick: (String) -> Unit, onContinue: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .wrapContentWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Icon(
                AppIcons.Split, null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(AppInfo.NAME, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(tr("welcome_title"), style = MaterialTheme.typography.titleMedium)
            Text(
                tr("welcome_text"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    LanguageOptions(current, onPick)
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(tr("btn_continue"))
            }
        }
    }
}

// ================= Protokoll =================

@Composable
internal fun LogViewerDialog(file: File, onDismiss: () -> Unit, onFolder: () -> Unit, onSave: () -> Unit) {
    var text by remember(file) { mutableStateOf(tr("log_loading")) }
    LaunchedEffect(file) {
        text = withContext(Dispatchers.IO) {
            runCatching {
                val len = file.length()
                val max = 400_000L
                if (len <= max) file.readText()
                else tr("log_truncated") + "\n" + file.inputStream().use { it.skip(len - max); it.readBytes().decodeToString() }
            }.getOrElse { tr("log_unreadable", it.message ?: it.javaClass.simpleName) }
        }
    }
    val scroll = rememberScrollState()
    LaunchedEffect(text) { scroll.scrollTo(scroll.maxValue) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(0.88f).fillMaxHeight(0.9f)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(tr("log_title"), style = MaterialTheme.typography.titleLarge)
                Text(file.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    Box {
                        SelectionContainer {
                            Text(
                                text,
                                fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 17.sp,
                                modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(10.dp)
                            )
                        }
                        VerticalScrollbar(rememberScrollbarAdapter(scroll), Modifier.align(Alignment.CenterEnd).fillMaxHeight())
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onFolder) { Text(tr("btn_open_folder")) }
                    TextButton(onClick = onSave) { Text(tr("btn_save")) }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = onDismiss) { Text(tr("btn_close")) }
                }
            }
        }
    }
}

@Composable
internal fun LogListDialog(onDismiss: () -> Unit, onOpen: (File) -> Unit) {
    var files by remember { mutableStateOf(DebugLog.allLogs()) }
    val fmt = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM, AppLanguage.locale) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("log_list_title")) },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(files, key = { it.name }) { f ->
                    TextButton(onClick = { onOpen(f) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(
                                fmt.format(Date(f.lastModified())) + if (f == DebugLog.currentFile) "  " + tr("log_current") else "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "${f.name} · ${Format.size(f.length())}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("btn_close")) } },
        dismissButton = {
            TextButton(onClick = {
                DebugLog.clearOld()
                files = DebugLog.allLogs()
            }) { Text(tr("btn_delete_older")) }
        }
    )
}
