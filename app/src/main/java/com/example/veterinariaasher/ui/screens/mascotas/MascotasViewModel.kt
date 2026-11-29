package com.example.veterinariaasher.ui.screens.mascotas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaasher.data.local.MascotaEntity
import com.example.veterinariaasher.data.repository.MascotaRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MascotasViewModel(repo: MascotaRepository) : ViewModel() {
    /** null mientras Room carga por primera vez. */
    val mascotas: StateFlow<List<MascotaEntity>?> = repo.mascotas
        .map<List<MascotaEntity>, List<MascotaEntity>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
