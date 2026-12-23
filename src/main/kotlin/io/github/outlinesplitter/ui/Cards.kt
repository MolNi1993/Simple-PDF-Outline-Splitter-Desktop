package io.github.outlinesplitter.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.outlinesplitter.DesktopIntegration
import io.github.outlinesplitter.FileResult
import io.github.outlinesplitter.Format
import io.github.outlinesplitter.InputOrigin
import io.github.outlinesplitter.InputPdf
import io.github.outlinesplitter.ResultStatus
import io.github.outlinesplitter.RunProgress
import io.github.outlinesplitter.UiState
import java.io.File

@Composable
internal fun InputRow(input: InputPdf, state: UiState, onRemove: () -> Unit) {
    val result = state.results[input.key]
    val isCurrent = state.running && result == null && state.runnable.getOrNull(state.progress?.fileIndex ?: -1)?.key == input.key
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            AppIcons.File, null,
            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(iso(input.name), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val origin = when (input.origin) {
                InputOrigin.FOLDER -> tr("origin_folder", iso(input.folder?.name?.ifEmpty { input.folder.path } ?: ""))
                InputOrigin.MULTI -> tr("origin_multi")
                InputOrigin.SINGLE -> tr("origin_single")
            }
            Text(
                "${Format.size(input.size)} · $origin",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            when (result?.status) {
                ResultStatus.OK -> StatusText("✓ " + plural("parts_n", result.parts.size), MaterialTheme.colorScheme.primary)
                ResultStatus.FAILED -> StatusText("✗ " + tr("status_failed"), MaterialTheme.colorScheme.error)
                ResultStatus.CANCELLED -> StatusText("– " + tr("status_cancelled"), MaterialTheme.colorScheme.onSurfaceVariant)
                null -> {}
            }
        }
        when {
            isCurrent -> CircularProgressIndicator(Modifier.padding(12.dp).size(22.dp), strokeWidth = 2.5.dp)
            !state.running -> IconButton(onClick = onRemove) {
                Icon(Icons.Default.Close, tr("btn_remove"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun ProgressCard(p: RunProgress, state: UiState, now: Long) {
    val animated by animateFloatAsState(p.fraction.coerceIn(0f, 1f), label = "progress")
    val finished = p.finishedAt != null
    SectionCard {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                tr("percent", (p.fraction * 100).toInt()),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                TimeLine(tr("elapsed"), Format.duration(p.elapsedMs(now)))
                TimeLine(
                    tr("remaining"),
                    when {
                        finished -> "–"
                        else -> p.remainingMs(now)?.let { tr("remaining_approx", Format.duration(it)) }
                            ?: tr("remaining_calc")
                    }
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { animated },
            modifier = Modifier.fillMaxWidth().height(10.dp),
            strokeCap = StrokeCap.Round,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
        Spacer(Modifier.height(10.dp))
        if (finished) {
            val res = state.results.values
            val ok = res.count { it.status == ResultStatus.OK }
            val partsText = plural("parts_n", res.sumOf { it.parts.size })
            Text(
                if (state.lastRunCancelled) tr("progress_cancelled", partsText, ok)
                else tr("progress_done", partsText, ok, res.size),
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium
            )
        } else {
            Text(
                tr("progress_file", p.fileIndex + 1, p.fileCount, iso(p.fileName)),
                style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                p.detail, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                tr("progress_bg_hint"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimeLine(label: String, value: String) {
    Row {
        Text("$label  ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun ResultCard(r: FileResult) {
    val (icon, tint) = when (r.status) {
        ResultStatus.OK -> Icons.Default.CheckCircle to MaterialTheme.colorScheme.primary
        ResultStatus.FAILED -> Icons.Default.Warning to MaterialTheme.colorScheme.error
        ResultStatus.CANCELLED -> Icons.Default.Close to MaterialTheme.colorScheme.onSurfaceVariant
    }
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                iso(r.input.name), style = MaterialTheme.typography.titleSmall,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
            if (r.durationMs > 0) {
                Text(
                    Format.duration(r.durationMs), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        r.location?.let { path ->
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(AppIcons.Folder, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    iso(path), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                )
                if (r.status == ResultStatus.OK) TextButton(onClick = { DesktopIntegration.open(File(path)) }) { Text(tr("btn_open_folder")) }
            }
        }
        r.error?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 6.dp))
        }
        if (r.outputBytes > 0 && r.inputBytes > 0) {
            Text(
                tr("result_sizes", Format.size(r.outputBytes), Format.size(r.inputBytes)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp)
            )
        }
        if (r.parts.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            r.parts.forEach { f ->
                // Ein Klick öffnet die Teildatei im PDF-Programm
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).pointerHoverIcon(PointerIcon.Hand)
                        .clickable { r.location?.let { DesktopIntegration.open(File(it, f.fileName)) } }
                        .padding(horizontal = 4.dp, vertical = 3.dp)
                ) {
                    Text(
                        iso(f.fileName), style = MaterialTheme.typography.bodySmall,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            tr("part_pages", f.pageCount, f.firstPage),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        f.stats?.let { st ->
                            Text(
                                Format.size(st.bytes) +
                                    (if (st.annotations > 0) " · " + tr("part_annots", st.annotations) else "") +
                                    (if (st.formFields > 0) " · " + tr("part_fields", st.formFields) else ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        r.warnings.forEach {
            Text(
                "⚠ $it", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

