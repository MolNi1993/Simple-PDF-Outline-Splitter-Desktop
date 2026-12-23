package io.github.outlinesplitter.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.outlinesplitter.AppLanguage
import io.github.outlinesplitter.Txt

/** Übersetzter Text in der Oberflächensprache. */
internal fun tr(id: String, vararg args: Any?): String = Txt.get(id, *args)

/** Mengenabhängiger Text (z. B. „1 Teildatei“ / „5 Teildateien“). */
internal fun plural(id: String, n: Int): String = Txt.plural(id, n)

/** Nutzerinhalt (Dateinamen, Titel, Pfade) als eigene Leserichtung einbetten – nötig in Arabisch/Urdu. */
internal fun iso(s: String) = Txt.iso(s)

@Composable
internal fun SectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
internal fun Gap() = Spacer(Modifier.height(14.dp))

/** Teil einer Karte, die sich über mehrere Listenelemente erstreckt. */
@Composable
internal fun CardPiece(top: Boolean, bottom: Boolean, vertical: Dp = 16.dp, content: @Composable () -> Unit) {
    val r = 16.dp
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(
            topStart = if (top) r else 0.dp, topEnd = if (top) r else 0.dp,
            bottomStart = if (bottom) r else 0.dp, bottomEnd = if (bottom) r else 0.dp
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = if (top) vertical else 0.dp, bottom = if (bottom) vertical else 0.dp)) {
            content()
        }
    }
}

@Composable
internal fun CountPill(n: Int) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
        Text(
            String.format(AppLanguage.locale, "%d", n),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )
    }
}

@Composable
internal fun PickButton(label: String, icon: ImageVector, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 44.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun StatusText(text: String, color: Color) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.SemiBold)
}
