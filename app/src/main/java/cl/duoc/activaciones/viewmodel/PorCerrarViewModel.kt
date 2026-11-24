package cl.duoc.activaciones.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.data.repository.OportunidadRepository
import cl.duoc.activaciones.data.repository.Repositorio
import cl.duoc.activaciones.model.Usuario
import cl.duoc.activaciones.model.porCerrar
import cl.duoc.activaciones.model.visibles
import cl.duoc.activaciones.util.Sesion
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/** Bandeja del coordinador: oportunidades abiertas listas para cerrar. */
@OptIn(ExperimentalCoroutinesApi::class)
class PorCerrarViewModel(
    repo: Repositorio,
    oportunidadRepo: OportunidadRepository,
    sesion: Sesion
) : ViewModel() {

    private val usuario: StateFlow<Usuario?> = sesion.usuarioId
        .flatMapLatest { id -> if (id == null) flowOf<Usuario?>(null) else repo.usuario(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val pendientes: StateFlow<List<OportunidadEntity>> =
        combine(oportunidadRepo.oportunidades(), usuario) { ops, u -> porCerrar(visibles(ops, u)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

