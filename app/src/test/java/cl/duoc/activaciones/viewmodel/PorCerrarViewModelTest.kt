package cl.duoc.activaciones.viewmodel

import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.data.repository.OportunidadRepository
import cl.duoc.activaciones.data.repository.Repositorio
import cl.duoc.activaciones.model.EstadoOportunidad
import cl.duoc.activaciones.model.Perfil
import cl.duoc.activaciones.model.Potencial
import cl.duoc.activaciones.model.Prioridad
import cl.duoc.activaciones.model.TipoEvento
import cl.duoc.activaciones.model.Usuario
import cl.duoc.activaciones.util.Sesion
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals

class PorCerrarViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<Repositorio>(relaxed = true)
    private val oportunidadRepo = mockk<OportunidadRepository>(relaxed = true)
    private val sesion = mockk<Sesion>(relaxed = true)

    private fun usuario(id: Long, perfil: Perfil) = Usuario(id, "U$id", "u$id@demo.cl", "x", perfil, "RM")

    private fun op(id: Long, estado: EstadoOportunidad, responsable: Long = 1, cierre: Long? = null) = OportunidadEntity(
        id = id, nombre = "Op $id", tipo = TipoEvento.FERIA_EMPRESARIAL, descripcion = "desc", fuente = "web",
        fechaDeteccion = 0, prioridad = Prioridad.MEDIA, potencial = Potencial.MEDIO, estado = estado,
        fechaCambioEstado = 0, responsableId = responsable, fechaCierre = cierre
    )

    private fun TestScope.crearVm(actual: Usuario, ops: List<OportunidadEntity>): PorCerrarViewModel {
        every { sesion.usuarioId } returns MutableStateFlow<Long?>(actual.id)
        every { repo.usuario(any()) } returns flowOf(actual)
        every { oportunidadRepo.oportunidades() } returns flowOf(ops)
        val vm = PorCerrarViewModel(repo, oportunidadRepo, sesion)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.pendientes.collect {} }
        advanceUntilIdle()
        return vm
    }

    private val ops = listOf(
        op(1, EstadoOportunidad.DESCARTADA, responsable = 1),
        op(2, EstadoOportunidad.PARTICIPACION_CONFIRMADA, responsable = 2),
        op(3, EstadoOportunidad.PROPUESTA_ENVIADA, responsable = 1),
        op(4, EstadoOportunidad.DESCARTADA, responsable = 1, cierre = 100L)
    )

    @Test
    fun `el coordinador ve las descartadas y confirmadas abiertas de todos`() = runTest {
        val vm = crearVm(usuario(5, Perfil.COORDINADOR), ops)
        assertEquals(listOf(1L, 2L), vm.pendientes.value.map { it.id })
    }

    @Test
    fun `un ejecutivo solo ve las suyas`() = runTest {
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), ops)
        assertEquals(listOf(1L), vm.pendientes.value.map { it.id })
    }
}

