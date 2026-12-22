package sk.horizon.launcher.ui.theme

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

data class Accent(val name: String, val color: Color)

val Accents = listOf(
    Accent("Medená", Color(0xFFE0703A)),
    Accent("Racing modrá", Color(0xFF3D8BFF)),
    Accent("Červená", Color(0xFFE5383B)),
    Accent("Petrolejová", Color(0xFF1EC8B0)),
    Accent("Fialová", Color(0xFF9B6BFF)),
    Accent("Limetková", Color(0xFFA7D930)),
)

object Palette {
    val Bg0 = Color(0xFF07090D)
    val Bg1 = Color(0xFF111620)
    val Card = Color.White.copy(alpha = 0.045f)
    val CardBorder = Color.White.copy(alpha = 0.08f)
    val Dialog = Color(0xFF141922)
    val TextSecondary = Color(0xFF9AA3B2)
    val TextMuted = Color(0xFF5E6776)
}

@Composable
fun HorizonTheme(accent: Color, content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        secondary = accent,
        background = Palette.Bg0,
        onBackground = Color.White,
        surface = Palette.Dialog,
        onSurface = Color.White,
        surfaceVariant = Color(0xFF1C2230),
        onSurfaceVariant = Palette.TextSecondary,
        outline = Color(0xFF2C3444),
    )
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalContentColor provides Color.White, content = content)
    }
}

private val LocalStripDensity = staticCompositionLocalOf<Density?> { null }

/** Dialóg má vlastné okno so systémovou hustotou – týmto dostane rovnakú (zmenšenú) ako zvyšok rozhrania. */
@Composable
fun StripDialogContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDensity provides (LocalStripDensity.current ?: LocalDensity.current), content = content)
}

/** Najmenšia výška rozhrania v dp, pre ktorú je navrhnuté rozloženie 1 DIN. */
const val MIN_HEIGHT_DP = 236f

/**
 * 1 DIN pásový displej (napr. 1280×320): rádiá hlásia rôznu hustotu. Ak by bola výška menšia ako
 * [MIN_HEIGHT_DP], hustota sa zníži, aby sa rozhranie vždy zmestilo. [scalePercent] = ručná úprava
 * veľkosti z Nastavení (100 = automaticky).
 */
@Composable
fun StripDensity(scalePercent: Int, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val base = LocalDensity.current
        var d = base.density
        if (constraints.hasBoundedHeight && constraints.maxHeight / d < MIN_HEIGHT_DP) d = constraints.maxHeight / MIN_HEIGHT_DP
        d *= scalePercent / 100f
        val strip = Density(d, base.fontScale.coerceAtMost(1.1f))
        CompositionLocalProvider(LocalDensity provides strip, LocalStripDensity provides strip, content = content)
    }
}
