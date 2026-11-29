package com.example.veterinariaasher.ui.screens.clima

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.veterinariaasher.appContainer
import com.example.veterinariaasher.data.remote.ClimaRespuesta
import com.example.veterinariaasher.data.repository.ClimaRepository
import com.example.veterinariaasher.data.repository.Consejo
import com.example.veterinariaasher.ui.components.EstadoCargando
import com.example.veterinariaasher.ui.components.EstadoError
import com.example.veterinariaasher.ui.components.EstadoVacio
import kotlin.math.roundToInt

@Composable
fun ClimaScreen(onAgendar: (String) -> Unit) {
    val container = appContainer()
    val vm: ClimaViewModel = viewModel(factory = viewModelFactory {
        initializer { ClimaViewModel(container.climaRepository) }
    })

    when (val e = vm.estado) {
        EstadoClima.Cargando -> EstadoCargando("Consultando el clima en Pereira...")
        EstadoClima.SinDatos -> EstadoVacio("🌡️", "El servicio de clima no envió datos en este momento.") {
            Button(onClick = vm::cargar) { Text("Reintentar") }
        }
        is EstadoClima.Error -> EstadoError(e.mensaje, onReintentar = vm::cargar)
        is EstadoClima.Listo -> ContenidoClima(e.datos, onAgendar, onActualizar = vm::cargar)
    }
}

@Composable
private fun ContenidoClima(datos: ClimaRespuesta, onAgendar: (String) -> Unit, onActualizar: () -> Unit) {
    val actual = datos.current ?: return
    val (emoji, texto) = ClimaRepository.descripcion(actual.codigo)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Clima y cuidados en Pereira", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            "Usamos el pronóstico para recomendarte cómo cuidar a tu mascota hoy.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 56.sp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("${actual.temperatura.roundToInt()}°C", fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    Text(texto)
                    Text("Sensación ${actual.sensacion.roundToInt()}°C · Humedad ${actual.humedad}%")
                    actual.uv?.let { Text("Índice UV ${it.roundToInt()}") }
                }
            }
        }

        Text("Recomendaciones para hoy", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        ClimaRepository.consejos(actual).forEach { TarjetaConsejo(it, onAgendar) }

        datos.daily?.let { d ->
            Text("Próximos días", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                d.time.indices.forEach { i ->
                    val (e, _) = ClimaRepository.descripcion(d.codigo.getOrElse(i) { -1 })
                    Card(Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(d.time[i].takeLast(5), fontWeight = FontWeight.SemiBold)
                            Text(e, fontSize = 28.sp)
                            Text("${d.maxima.getOrNull(i)?.roundToInt() ?: "-"}° / ${d.minima.getOrNull(i)?.roundToInt() ?: "-"}°")
                            d.probLluvia.getOrNull(i)?.let { Text("💧 $it%") }
                        }
                    }
                }
            }
        }
        TextButton(onClick = onActualizar, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Actualizar · datos de Open-Meteo (${actual.time.replace('T', ' ')})")
        }
    }
}

@Composable
private fun TarjetaConsejo(consejo: Consejo, onAgendar: (String) -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp)) {
            Text(consejo.emoji, fontSize = 32.sp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(consejo.titulo, fontWeight = FontWeight.Bold)
                Text(consejo.detalle)
                consejo.servicio?.let { s ->
                    TextButton(onClick = { onAgendar(s) }, contentPadding = PaddingValues(0.dp)) {
                        Text("Agendar $s →")
                    }
                }
            }
        }
    }
}
