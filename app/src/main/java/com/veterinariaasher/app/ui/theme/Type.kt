package com.veterinariaasher.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.veterinariaasher.app.R

/**
 * Letra de la app: Inter (licencia libre OFL), incluida en res/font.
 * Así se ve igual en todos los celulares, sin depender de la letra del fabricante.
 */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold)
)

private fun TextStyle.conInter() = copy(fontFamily = Inter)

private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge.conInter(),
    displayMedium = base.displayMedium.conInter(),
    displaySmall = base.displaySmall.conInter(),
    headlineLarge = base.headlineLarge.conInter(),
    headlineMedium = base.headlineMedium.conInter(),
    headlineSmall = base.headlineSmall.conInter(),
    titleLarge = base.titleLarge.conInter(),
    titleMedium = base.titleMedium.conInter(),
    titleSmall = base.titleSmall.conInter(),
    bodyLarge = base.bodyLarge.conInter(),
    bodyMedium = base.bodyMedium.conInter(),
    bodySmall = base.bodySmall.conInter(),
    labelLarge = base.labelLarge.conInter(),
    labelMedium = base.labelMedium.conInter(),
    labelSmall = base.labelSmall.conInter()
)
