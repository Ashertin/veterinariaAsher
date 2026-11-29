package com.veterinariaasher.app.ui.components

import com.veterinariaasher.app.ui.theme.LocalTemaApp
import com.veterinariaasher.app.ui.theme.colorProfundo
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Botón "← Volver" para las pantallas sin barra superior (login y registro). */
@Composable
fun BotonVolver(onClick: () -> Unit, modifier: Modifier = Modifier, sobreFoto: Boolean = false) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        colors = if (sobreFoto) ButtonDefaults.filledTonalButtonColors(
            containerColor = LocalTemaApp.current.colorProfundo().copy(alpha = 0.6f), contentColor = Color.White
        ) else ButtonDefaults.filledTonalButtonColors()
    ) {
        Text("←  Volver", fontWeight = FontWeight.Bold)
    }
}
