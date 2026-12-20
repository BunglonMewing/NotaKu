package com.example.notaku.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/* Palet fallback (Material You hanya tersedia di Android 12+). */
private val LightColors = lightColorScheme(
    primary = Color(0xFF5B4E9F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4DFFF),
    onPrimaryContainer = Color(0xFF19114B),
    secondary = Color(0xFF5D5C80),
    secondaryContainer = Color(0xFFE2E0FF),
    onSecondaryContainer = Color(0xFF1A1A38),
    tertiary = Color(0xFF7A5368),
    background = Color(0xFFFCF9FF),
    surface = Color(0xFFFCF9FF),
    surfaceVariant = Color(0xFFE7E0EC),
    onBackground = Color(0xFF1C1B20),
    onSurface = Color(0xFF1C1B20),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC7BFFF),
    onPrimary = Color(0xFF2D2270),
    primaryContainer = Color(0xFF443A85),
    onPrimaryContainer = Color(0xFFE4DFFF),
    secondary = Color(0xFFC6C4E8),
    onSecondary = Color(0xFF2F2E4A),
    secondaryContainer = Color(0xFF454463),
    onSecondaryContainer = Color(0xFFE2E0FF),
    tertiary = Color(0xFFE8B8CE),
    background = Color(0xFF141318),
    surface = Color(0xFF141318),
    surfaceVariant = Color(0xFF49454F),
    onBackground = Color(0xFFE6E1E9),
    onSurface = Color(0xFFE6E1E9),
)

/** Palet warna kartu catatan: (terang, gelap). Index -1 = warna permukaan default. */
data class CardPalette(val light: Color, val dark: Color)

val CardPalettes = listOf(
    CardPalette(Color(0xFFFDF4B3), Color(0xFF4E4A27)), // kuning
    CardPalette(Color(0xFFCBE9CC), Color(0xFF2A4630)), // hijau
    CardPalette(Color(0xFFCDE3FF), Color(0xFF28435F)), // biru
    CardPalette(Color(0xFFF9DCEC), Color(0xFF4E3344)), // pink
    CardPalette(Color(0xFFE4DCFF), Color(0xFF3D3360)), // ungu
    CardPalette(Color(0xFFFFE0C2), Color(0xFF4F3D28)), // oranye
    CardPalette(Color(0xFFC5EFE9), Color(0xFF224742)), // tosca
)

/** Warna latar kartu sesuai index palet. */
@Composable
fun noteCardColor(colorIndex: Int): Color {
    val dark = isSystemInDarkTheme()
    val palette = CardPalettes.getOrNull(colorIndex)
        ?: return MaterialTheme.colorScheme.surfaceVariant
    return if (dark) palette.dark else palette.light
}

@Composable
fun NotaKuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
