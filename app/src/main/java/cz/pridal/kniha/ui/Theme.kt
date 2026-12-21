package cz.pridal.kniha.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Hneda = Color(0xFF7A3E1D)
val Zelena = Color(0xFF4F6B3A)
val Papir = Color(0xFFF6EFE3)
val PapirTmavy = Color(0xFF1E1A16)

private val Svetle = lightColorScheme(
    primary = Hneda, onPrimary = Color.White,
    secondary = Zelena, onSecondary = Color.White,
    background = Papir, onBackground = Color(0xFF2B2118),
    surface = Color(0xFFFFFBF4), onSurface = Color(0xFF2B2118),
    surfaceVariant = Color(0xFFEDE2CF), onSurfaceVariant = Color(0xFF5A4A3A),
    tertiaryContainer = Color(0xFFF3DFC4), onTertiaryContainer = Color(0xFF4A2A12),
)
private val Tmave = darkColorScheme(
    primary = Color(0xFFE3A57C), onPrimary = Color(0xFF3B1A06),
    secondary = Color(0xFFA9C48F), onSecondary = Color(0xFF1C2A10),
    background = PapirTmavy, onBackground = Color(0xFFEDE3D6),
    surface = Color(0xFF2A241E), onSurface = Color(0xFFEDE3D6),
    surfaceVariant = Color(0xFF3A3129), onSurfaceVariant = Color(0xFFCDBFAE),
    tertiaryContainer = Color(0xFF4A3420), onTertiaryContainer = Color(0xFFF3DFC4),
)

private val Serif = FontFamily.Serif
private val Typo = Typography().let { t ->
    t.copy(
        displaySmall = t.displaySmall.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
        headlineMedium = t.headlineMedium.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
        headlineSmall = t.headlineSmall.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
        titleLarge = t.titleLarge.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontFamily = Serif, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontFamily = Serif, fontSize = 17.sp, lineHeight = 25.sp),
        bodyMedium = TextStyle(fontFamily = Serif, fontSize = 15.sp, lineHeight = 22.sp),
    )
}

@Composable
fun KnihaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Tmave else Svetle, typography = Typo, content = content)
}
