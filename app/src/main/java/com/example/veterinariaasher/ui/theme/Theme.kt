package com.example.veterinariaasher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Turquesa,
    onPrimary = Color.White,
    primaryContainer = TurquesaSuave,
    onPrimaryContainer = AzulMarino,
    secondary = AzulMarino,
    onSecondary = Color.White,
    secondaryContainer = TurquesaSuave,
    onSecondaryContainer = AzulMarino,
    tertiary = Dorado,
    onTertiary = AzulMarino,
    tertiaryContainer = DoradoSuave,
    onTertiaryContainer = AzulMarino,
    background = FondoClaro,
    onBackground = AzulMarino,
    surface = Color.White,
    onSurface = AzulMarino,
    surfaceVariant = GrisAzulado,
    onSurfaceVariant = Color(0xFF4A6678),
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainerHighest = GrisAzulado,
    error = RojoAlerta,
    errorContainer = Color(0xFFFDE3E3)
)

private val DarkColorScheme = darkColorScheme(
    primary = TurquesaNoche,
    onPrimary = AzulNoche,
    primaryContainer = Color(0xFF0A4F63),
    onPrimaryContainer = TurquesaSuave,
    secondary = TurquesaSuave,
    secondaryContainer = Color(0xFF0A4F63),
    tertiary = Dorado,
    tertiaryContainer = Color(0xFF5A3B1E),
    onTertiaryContainer = DoradoSuave,
    background = AzulNoche,
    surface = SuperficieNoche,
    surfaceContainer = SuperficieNoche,
    surfaceContainerLow = SuperficieNoche,
    surfaceContainerHigh = Color(0xFF173A4B),
    surfaceContainerHighest = Color(0xFF173A4B),
    surfaceVariant = Color(0xFF173A4B),
    errorContainer = Color(0xFF5C1F24)
)

private val Formas = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp)
)

@Composable
fun VeterinariaAsherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = Formas,
        content = content
    )
}
