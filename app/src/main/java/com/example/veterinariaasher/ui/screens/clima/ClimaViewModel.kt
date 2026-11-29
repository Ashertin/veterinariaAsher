package com.example.veterinariaasher.ui.screens.clima

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaasher.data.remote.ClimaRespuesta
import com.example.veterinariaasher.data.remote.mensajeAmigable
import com.example.veterinariaasher.data.repository.ClimaRepository
import kotlinx.coroutines.launch

sealed interface EstadoClima {
    data object Cargando : EstadoClima
    data object SinDatos : EstadoClima
    data class Listo(val datos: ClimaRespuesta) : EstadoClima
    data class Error(val mensaje: String) : EstadoClima
}

class ClimaViewModel(private val repo: ClimaRepository) : ViewModel() {
    var estado by mutableStateOf<EstadoClima>(EstadoClima.Cargando); private set

    init { cargar() }

    fun cargar() {
        estado = EstadoClima.Cargando
        viewModelScope.launch {
            estado = repo.pronostico().fold(
                onSuccess = { if (it.current == null) EstadoClima.SinDatos else EstadoClima.Listo(it) },
                onFailure = { EstadoClima.Error(it.mensajeAmigable()) }
            )
        }
    }
}
