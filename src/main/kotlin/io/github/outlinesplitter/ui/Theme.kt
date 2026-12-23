package io.github.outlinesplitter.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.defaultScrollbarStyle
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.outlinesplitter.AppLanguage
import io.github.outlinesplitter.DesktopIntegration
import io.github.outlinesplitter.ThemeMode

// Farben aus dem App-Symbol: Indigo + Koralle (Lesezeichen)
private val Light = lightColorScheme(
    primary = Color(0xFF3949AB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDFE0FF),
    onPrimaryContainer = Color(0xFF00105C),
    secondary = Color(0xFF5A5D72),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE1F9),
    onSecondaryContainer = Color(0xFF171B2C),
    tertiary = Color(0xFFB4441C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBCF),
    onTertiaryContainer = Color(0xFF3A0B00),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1B1B21),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1B1B21),
    surfaceVariant = Color(0xFFE3E1EC),
    onSurfaceVariant = Color(0xFF46464F),
    outline = Color(0xFF767680),
    outlineVariant = Color(0xFFC7C5D0),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5F2FA),
    surfaceContainer = Color(0xFFEFEDF4),
    surfaceContainerHigh = Color(0xFFE9E7EF),
    surfaceContainerHighest = Color(0xFFE4E1E9)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFBAC3FF),
    onPrimary = Color(0xFF0E2185),
    primaryContainer = Color(0xFF283593),
    onPrimaryContainer = Color(0xFFDFE0FF),
    secondary = Color(0xFFC3C5DD),
    onSecondary = Color(0xFF2C2F42),
    secondaryContainer = Color(0xFF424659),
    onSecondaryContainer = Color(0xFFDFE1F9),
    tertiary = Color(0xFFFFB59C),
    onTertiary = Color(0xFF5C1900),
    tertiaryContainer = Color(0xFF8B2F0A),
    onTertiaryContainer = Color(0xFFFFDBCF),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF13131C),
    onBackground = Color(0xFFE4E1E9),
    surface = Color(0xFF13131C),
    onSurface = Color(0xFFE4E1E9),
    surfaceVariant = Color(0xFF46464F),
    onSurfaceVariant = Color(0xFFC7C5D0),
    outline = Color(0xFF90909A),
    outlineVariant = Color(0xFF46464F),
    surfaceContainerLowest = Color(0xFF0E0E16),
    surfaceContainerLow = Color(0xFF1B1B24),
    surfaceContainer = Color(0xFF1F1F28),
    surfaceContainerHigh = Color(0xFF2A2933),
    surfaceContainerHighest = Color(0xFF35343E)
)

/** Linux meldet das Farbschema nicht über Compose; einmal beim Start abgefragt. */
private val linuxDark: Boolean? by lazy { DesktopIntegration.linuxPrefersDark() }

@Composable
fun isDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> linuxDark ?: isSystemInDarkTheme()
}

/** Farben, Leserichtung und Schriftwahl passend zur Sprache (z. B. chinesische statt japanischer Zeichenformen). */
@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (dark) Dark else Light
    val lang = AppLanguage.code
    val typography = remember(lang) { Typography().withLocale(LocaleList(AppLanguage.localeOf(lang).toLanguageTag())) }
    MaterialTheme(colorScheme = scheme, typography = typography) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (AppLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            // Mausbedienung: etwas dichter als auf dem Telefon
            LocalMinimumInteractiveComponentSize provides 32.dp,
            LocalScrollbarStyle provides defaultScrollbarStyle().copy(
                unhoverColor = scheme.onSurface.copy(alpha = 0.18f), hoverColor = scheme.onSurface.copy(alpha = 0.45f)
            ),
            content = content
        )
    }
}

private fun Typography.withLocale(l: LocaleList): Typography {
    fun TextStyle.x() = copy(localeList = l)
    return copy(
        displayLarge.x(), displayMedium.x(), displaySmall.x(), headlineLarge.x(), headlineMedium.x(), headlineSmall.x(),
        titleLarge.x(), titleMedium.x(), titleSmall.x(), bodyLarge.x(), bodyMedium.x(), bodySmall.x(),
        labelLarge.x(), labelMedium.x(), labelSmall.x()
    )
}
