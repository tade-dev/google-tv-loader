package dev.tade.gtvloader.ui.theme

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.tade.gtvloader.GoogleTvLoaderDefaults

private val TvDarkScheme = darkColorScheme(
    primary = GoogleTvLoaderDefaults.Blue,
    onPrimary = Color.White,
    secondary = GoogleTvLoaderDefaults.Yellow,
    tertiary = GoogleTvLoaderDefaults.Green,
    background = GoogleTvLoaderDefaults.background,
    onBackground = Color(0xFFF2F4F7),
    surface = Color(0xFF5E667A),
    onSurface = Color(0xFFF2F4F7),
    surfaceVariant = Color(0xFF7C8498),
    onSurfaceVariant = Color(0xFFD5DCE6),
)

@Composable
fun GoogleTvLoaderTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        colorScheme = TvDarkScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
