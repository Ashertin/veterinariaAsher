package com.veterinariaasher.app.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp
import com.veterinariaasher.app.R
import androidx.compose.ui.graphics.ImageBitmap

/**
 * Temas de color que cada usuario puede elegir. Cada uno tiene su fondo con el patrón
 * de mascotas (perros, gatos, conejos, huellas, estetoscopios...).
 */
enum class TemaApp(val nombre: String, val muestra: Color, @DrawableRes val fondo: Int) {
    AZUL("Azul", Color(0xFF2F7BDB), R.drawable.fondo_azul),
    ROSA("Rosa", Color(0xFFE05596), R.drawable.fondo_rosa),
    NEGRO("Negro", Color(0xFF2A3142), R.drawable.fondo_negro);

    companion object {
        fun desde(nombre: String?) = entries.firstOrNull { it.name == nombre } ?: AZUL
    }
}

// Los tres fondos son oscuros: el texto es claro y las tarjetas son de un tono un poco más claro que el fondo.
private val EsquemaAzul = darkColorScheme(
    primary = Color(0xFF5FB2F5), onPrimary = Color(0xFF041A3D),
    primaryContainer = Color(0xFF1B4C92), onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFFB8D8FF), onSecondary = Color(0xFF041A3D),
    secondaryContainer = Color(0xFF173E78), onSecondaryContainer = Color(0xFFDCEBFF),
    tertiary = Dorado, onTertiary = Color(0xFF3A2209),
    tertiaryContainer = Color(0xFF5A3B1E), onTertiaryContainer = DoradoSuave,
    background = Color(0xFF081E48), onBackground = Color(0xFFE6F0FF),
    surface = Color(0xFF0F2C63), onSurface = Color(0xFFE6F0FF),
    surfaceVariant = Color(0xFF163872), onSurfaceVariant = Color(0xFFA9C2E6),
    surfaceContainer = Color(0xFF0F2C63), surfaceContainerLow = Color(0xFF0F2C63),
    surfaceContainerHigh = Color(0xFF163872), surfaceContainerHighest = Color(0xFF1A3F7E),
    outline = Color(0xFF5A7FB5), outlineVariant = Color(0xFF244A86),
    error = Color(0xFFFF8A80), errorContainer = Color(0xFF5C1F24), onErrorContainer = Color(0xFFFFDAD6)
)

private val EsquemaRosa = darkColorScheme(
    primary = Color(0xFFF48BBE), onPrimary = Color(0xFF3A0C28),
    primaryContainer = Color(0xFF7A2352), onPrimaryContainer = Color(0xFFFFDDEB),
    secondary = Color(0xFFFFC6DE), onSecondary = Color(0xFF3A0C28),
    secondaryContainer = Color(0xFF65193F), onSecondaryContainer = Color(0xFFFFDDEB),
    tertiary = Dorado, onTertiary = Color(0xFF3A2209),
    tertiaryContainer = Color(0xFF5A3B1E), onTertiaryContainer = DoradoSuave,
    background = Color(0xFF3A0C28), onBackground = Color(0xFFFFEAF2),
    surface = Color(0xFF521639), onSurface = Color(0xFFFFEAF2),
    surfaceVariant = Color(0xFF631C46), onSurfaceVariant = Color(0xFFE8B9CF),
    surfaceContainer = Color(0xFF521639), surfaceContainerLow = Color(0xFF521639),
    surfaceContainerHigh = Color(0xFF631C46), surfaceContainerHighest = Color(0xFF6E224F),
    outline = Color(0xFFB0688D), outlineVariant = Color(0xFF7A2E57),
    error = Color(0xFFFF8A80), errorContainer = Color(0xFF5C1F24), onErrorContainer = Color(0xFFFFDAD6)
)

private val EsquemaNegro = darkColorScheme(
    primary = Color(0xFF5FCFE3), onPrimary = Color(0xFF00313A),
    primaryContainer = Color(0xFF0E4A57), onPrimaryContainer = Color(0xFFCDF3FA),
    secondary = Color(0xFFC9D2E0), onSecondary = Color(0xFF151A23),
    secondaryContainer = Color(0xFF232A37), onSecondaryContainer = Color(0xFFE2E8F2),
    tertiary = Dorado, onTertiary = Color(0xFF3A2209),
    tertiaryContainer = Color(0xFF4A3420), onTertiaryContainer = DoradoSuave,
    background = Color(0xFF0A0D13), onBackground = Color(0xFFE6EAF0),
    surface = Color(0xFF161B24), onSurface = Color(0xFFE6EAF0),
    surfaceVariant = Color(0xFF1E2530), onSurfaceVariant = Color(0xFFA5AFBF),
    surfaceContainer = Color(0xFF161B24), surfaceContainerLow = Color(0xFF161B24),
    surfaceContainerHigh = Color(0xFF1E2530), surfaceContainerHighest = Color(0xFF242C38),
    outline = Color(0xFF5E6678), outlineVariant = Color(0xFF2C3442),
    error = Color(0xFFFF8A80), errorContainer = Color(0xFF5C1F24), onErrorContainer = Color(0xFFFFDAD6)
)

/** Color profundo de la marca para degradados (sobre fotos y en botones). */
fun TemaApp.colorProfundo(): Color = when (this) {
    TemaApp.AZUL -> Color(0xFF0B3A86)
    TemaApp.ROSA -> Color(0xFF8E1F5C)
    TemaApp.NEGRO -> Color(0xFF0E4A57)
}

private val Formas = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

fun esquemaDe(tema: TemaApp): ColorScheme = when (tema) {
    TemaApp.AZUL -> EsquemaAzul
    TemaApp.ROSA -> EsquemaRosa
    TemaApp.NEGRO -> EsquemaNegro
}

@Composable
fun VeterinariaAsherTheme(
    tema: TemaApp = TemaApp.AZUL,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalTemaApp provides tema) {
        MaterialTheme(
            colorScheme = esquemaDe(tema),
            typography = Typography,
            shapes = Formas
        ) {
            // Texto que no está dentro de una tarjeta: claro sobre el fondo oscuro (antes salía negro)
            CompositionLocalProvider(
                LocalContentColor provides MaterialTheme.colorScheme.onBackground,
                LocalTextStyle provides MaterialTheme.typography.bodyLarge,
                content = content
            )
        }
    }
}

/** Tema activo, para colores que no están en el esquema (degradados y fondo). */
val LocalTemaApp = staticCompositionLocalOf { TemaApp.AZUL }

/** Fondo con el patrón de mascotas del tema, repetido en mosaico detrás de todas las pantallas. */
@Composable
fun FondoPatron(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val tema = LocalTemaApp.current
    val imagen: ImageBitmap = ImageBitmap.imageResource(tema.fondo)
    val pincel = remember(imagen) { ShaderBrush(ImageShader(imagen, TileMode.Repeated, TileMode.Repeated)) }
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .background(pincel)
    ) { content() }
}
