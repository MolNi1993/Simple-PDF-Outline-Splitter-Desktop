package io.github.outlinesplitter.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.outlinesplitter.AppLanguage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.outlinesplitter.DebugLog
import io.github.outlinesplitter.InputPdf
import io.github.outlinesplitter.OutlineNode
import io.github.outlinesplitter.OutlineState
import io.github.outlinesplitter.SplitController
import io.github.outlinesplitter.SplitMode
import io.github.outlinesplitter.UiState
import kotlinx.coroutines.delay

// ================= Modus =================

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun ModeCard(state: UiState) {
    SectionCard {
        Text(tr("mode_title"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(10.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = state.mode == SplitMode.WHOLE,
                onClick = { SplitController.setMode(SplitMode.WHOLE) },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                enabled = !state.running
            ) { Text(tr("mode_whole"), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            SegmentedButton(
                selected = state.mode == SplitMode.SELECTION,
                onClick = { SplitController.setMode(SplitMode.SELECTION) },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                enabled = !state.running
            ) { Text(tr("mode_select"), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Spacer(Modifier.height(12.dp))
        if (state.mode == SplitMode.WHOLE) {
            Text(tr("level_title"), style = MaterialTheme.typography.labelLarge)
            Text(
                tr("level_desc"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            val maxDepth = state.outlines.values.filterIsInstance<OutlineState.Loaded>().maxOfOrNull { it.info.maxDepth } ?: 0
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (l in 1..maxOf(4, maxDepth).coerceAtMost(9)) {
                    FilterChip(
                        selected = state.level == l,
                        onClick = { SplitController.setLevel(l) },
                        enabled = !state.running,
                        label = { Text(if (l == 1) tr("level_top", l) else String.format(AppLanguage.locale, "%d", l)) }
                    )
                }
            }
        } else {
            Text(
                tr("select_desc"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("merge_title"), style = MaterialTheme.typography.labelLarge)
                    Text(
                        tr("merge_desc"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(checked = state.merge, enabled = !state.running, onCheckedChange = { SplitController.setMerge(it) })
            }
        }
    }
}

// ================= Gliederungsbaum (Auswahlmodus) =================

/** Kopf der Gliederungsauswahl: Wahl der PDF, Lade-/Fehlerzustand, Werkzeuge. */
@Composable
internal fun OutlineHead(
    state: UiState,
    active: InputPdf?,
    collapsed: Set<Int>,
    onCollapsed: (Set<Int>) -> Unit,
    onReload: () -> Unit
) {
    val outline = active?.let { state.outlines[it.key] }
    val loaded = outline as? OutlineState.Loaded
    val nodes = loaded?.info?.nodes.orEmpty()
    CardPiece(top = true, bottom = loaded == null || nodes.isEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("outline_title"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (state.mode == SplitMode.SELECTION) CountPill(state.selectedCount)
        }
        if (state.inputs.size > 1) {
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.inputs.forEach { inp ->
                    val n = state.selections[inp.key]?.size ?: 0
                    FilterChip(
                        selected = inp.key == active?.key,
                        onClick = { SplitController.setActive(inp.key) },
                        label = { Text(iso(inp.name.substringBeforeLast('.')) + if (n > 0) " ($n)" else "", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        when {
            active == null -> Hint(tr("outline_add_first"))
            outline == null || outline is OutlineState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text(tr("outline_reading"), style = MaterialTheme.typography.bodyMedium)
            }
            outline is OutlineState.Failed -> {
                Text(outline.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onReload) { Text(tr("btn_reload")) }
            }
            loaded != null -> {
                val info = loaded.info
                val sel = state.selections[active.key].orEmpty()
                val select = state.mode == SplitMode.SELECTION
                Text(
                    if (select) tr("outline_summary", info.nodes.size, info.maxDepth, info.pageCount, sel.size)
                    else tr("preview_summary", info.nodes.size, info.maxDepth, info.pageCount) + "\n" + tr("preview_hint"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (select) TextButton(enabled = !state.running, onClick = {
                        SplitController.setSelection(active.key, info.nodes.filter { it.hasPages }.map { it.id }.toSet())
                    }) { Text(tr("sel_all")) }
                    if (select) TextButton(enabled = !state.running, onClick = {
                        SplitController.setSelection(active.key, info.nodes.filter { it.depth == 0 && it.hasPages }.map { it.id }.toSet())
                    }) { Text(tr("sel_top")) }
                    if (select) TextButton(enabled = !state.running && sel.isNotEmpty(), onClick = {
                        SplitController.setSelection(active.key, emptySet())
                    }) { Text(tr("sel_none")) }
                    TextButton(onClick = {
                        onCollapsed(if (collapsed.isEmpty()) info.nodes.filter { it.children.isNotEmpty() }.map { it.id }.toSet() else emptySet())
                    }) { Text(tr(if (collapsed.isEmpty()) "collapse_all" else "expand_all")) }
                }
            }
        }
    }
}

/** Sichtbare Punkte in Reihenfolge (zugeklappte Unterbäume ausgelassen). */
internal fun visibleNodes(nodes: List<OutlineNode>, collapsed: Set<Int>): List<OutlineNode> {
    val byId = nodes.associateBy { it.id }
    return nodes.filter { n ->
        var p = n.parentId
        var visible = true
        while (p >= 0) { if (p in collapsed) { visible = false; break }; p = byId[p]?.parentId ?: -1 }
        visible
    }
}

@Composable
internal fun OutlineRow(
    node: OutlineNode,
    selected: Boolean,
    expanded: Boolean,
    last: Boolean,
    enabled: Boolean,
    preview: Boolean,
    startsPart: Boolean,
    onToggle: () -> Unit,
    onExpand: () -> Unit
) {
    CardPiece(top = false, bottom = last, vertical = 0.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(enabled = !preview && enabled && node.hasPages, onClick = onToggle)
                .padding(start = (node.depth * 18).dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (node.children.isNotEmpty()) {
                IconButton(onClick = onExpand, modifier = Modifier.size(32.dp)) {
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        tr(if (expanded) "cd_collapse" else "cd_expand")
                    )
                }
            } else Spacer(Modifier.width(32.dp))
            if (!preview) Checkbox(checked = selected, onCheckedChange = { onToggle() }, enabled = enabled && node.hasPages)
            else if (startsPart) Icon(AppIcons.Split, null, Modifier.padding(horizontal = 8.dp).size(16.dp), tint = MaterialTheme.colorScheme.primary)
            else Spacer(Modifier.width(32.dp))
            Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                Text(
                    iso(node.title),
                    style = if (node.depth == 0) MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    else MaterialTheme.typography.bodyMedium,
                    color = if (preview && startsPart) MaterialTheme.colorScheme.primary
                    else if (preview) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        node.page < 0 -> tr("node_no_target")
                        !node.hasPages -> tr("node_no_pages", node.page + 1)
                        node.pageCount == 1 -> tr("node_one_page", node.page + 1)
                        else -> tr("node_pages", node.page + 1, node.endExc, node.pageCount)
                    } + if (!node.atTop && node.page >= 0) " · " + tr("node_mid_page") else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (last) Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun Hint(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

// ================= Weitere Optionen =================

@Composable
internal fun OptionSwitch(title: String, text: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, enabled = enabled, onCheckedChange = onChange)
    }
}

// ================= Debug-Protokoll-Einstellungen =================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LogSettingsDialog(onDismiss: () -> Unit, onShowLogs: () -> Unit) {
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { while (true) { delay(1000); tick++ } }
    var minutes by remember { mutableStateOf(DebugLog.minutesAfterStart) }
    var custom by remember { mutableStateOf(if (minutes > 0 && minutes !in listOf(1, 5, 15, 60)) minutes.toString() else "") }
    var manual by remember { mutableStateOf(DebugLog.manual) }
    val status = remember(tick, minutes, manual) { DebugLog.statusText() }

    fun apply(m: Int) { minutes = m; DebugLog.setMinutesAfterStart(m) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.padding(vertical = 24.dp),
        title = { Text(tr("log_title")) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(status, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                if (!manual) {
                    Button(onClick = { DebugLog.activateNow(); manual = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(tr("btn_activate_now"))
                    }
                    Text(
                        tr("activate_now_desc"),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    OutlinedButton(onClick = { DebugLog.deactivateManual(); manual = false }, modifier = Modifier.fillMaxWidth()) {
                        Text(tr("btn_end_manual"))
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text(tr("log_after_start_title"), style = MaterialTheme.typography.labelLarge)
                Text(
                    tr("log_after_start_desc"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (m in listOf(1, 5, 15, 60)) {
                        FilterChip(selected = minutes == m, onClick = { apply(m); custom = "" }, label = { Text(tr("minutes_chip", m)) })
                    }
                    FilterChip(selected = minutes == DebugLog.FOREVER, onClick = { apply(DebugLog.FOREVER); custom = "" },
                        label = { Text(tr("log_forever")) })
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = custom,
                        onValueChange = { v -> custom = v.filter { it.isDigit() }.take(5) },
                        label = { Text(tr("custom_minutes")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(enabled = custom.toIntOrNull()?.let { it in 0..10080 } == true, onClick = { apply(custom.toInt()) }) {
                        Text(tr("btn_apply"))
                    }
                }
                Text(
                    (if (minutes == DebugLog.FOREVER) tr("log_setting_forever")
                    else tr("log_setting_now", DebugLog.minutesLabel(minutes))) +
                        " " + tr("log_zero_hint"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    tr("log_crash_always"),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("btn_close")) } },
        dismissButton = { TextButton(onClick = onShowLogs) { Text(tr("btn_show_logs")) } }
    )
}
