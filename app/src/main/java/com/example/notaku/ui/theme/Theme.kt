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

/*
 * Identitas visual "warm journal": terakota/amber di atas permukaan krem,
 * seperti buku catatan kertas. Dipilih supaya aplikasi terasa seperti jurnal
 * pribadi, bukan aplikasi generik biru-ungu.
 */

private val Terracotta = Color(0xFFB15A38)
private val TerracottaDark = Color(0xFF8A4227)
private val Cream = Color(0xFFFAF5EC)
private val InkDark = Color(0xFF241C15)
private val PaperDark = Color(0xFF161210)

private val LightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3D9CC),
    onPrimaryContainer = Color(0xFF3D1505),
    secondary = Color(0xFF7A6152),
    secondaryContainer = Color(0xFFE9D8CB),
    onSecondaryContainer = Color(0xFF2E1F15),
    tertiary = Color(0xFF6E5F2E),
    tertiaryContainer = Color(0xFFEFE3B4),
    background = Cream,
    surface = Cream,
    surfaceVariant = Color(0xFFEFE4D4),
    onBackground = InkDark,
    onSurface = InkDark,
    onSurfaceVariant = Color(0xFF57493C),
    outline = Color(0xFFCBB79F),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE89B72),
    onPrimary = Color(0xFF451A06),
    primaryContainer = TerracottaDark,
    onPrimaryContainer = Color(0xFFF3D9CC),
    secondary = Color(0xFFD3B9A8),
    secondaryContainer = Color(0xFF4A3A2E),
    onSecondaryContainer = Color(0xFFE9D8CB),
    tertiary = Color(0xFFD8CA8B),
    tertiaryContainer = Color(0xFF4F4520),
    background = PaperDark,
    surface = PaperDark,
    surfaceVariant = Color(0xFF2C2521),
    onBackground = Color(0xFFF1E6D8),
    onSurface = Color(0xFFF1E6D8),
    onSurfaceVariant = Color(0xFFC3B4A3),
    outline = Color(0xFF5C4E41),
)

/** Palet warna kartu catatan: (terang, gelap). Index -1 = warna permukaan default. */
data class CardPalette(val light: Color, val dark: Color)

val CardPalettes = listOf(
    CardPalette(Color(0xFFF7E4B8), Color(0xFF4A3A1B)), // kuning madu
    CardPalette(Color(0xFFD9E7C8), Color(0xFF2E3E26)), // hijau daun
    CardPalette(Color(0xFFD6E3EF), Color(0xFF263644)), // biru kabut
    CardPalette(Color(0xFFF3D8D2), Color(0xFF4A2E2A)), // merah muda tanah
    CardPalette(Color(0xFFE5DBEF), Color(0xFF383048)), // ungu lavender
    CardPalette(Color(0xFFF7D9BC), Color(0xFF4A3520)), // jingga senja
    CardPalette(Color(0xFFCDE8E2), Color(0xFF22443E)), // tosca laut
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
    dynamicColor: Boolean = false, // identitas jurnal tetap konsisten; Material You opsional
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
