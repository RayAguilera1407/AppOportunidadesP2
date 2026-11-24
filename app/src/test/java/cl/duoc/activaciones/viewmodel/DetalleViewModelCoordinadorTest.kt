package cl.duoc.activaciones.viewmodel

import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.data.repository.EventoCatalogoRepository
import cl.duoc.activaciones.data.repository.OportunidadRepository
import cl.duoc.activaciones.data.repository.Repositorio
import cl.duoc.activaciones.model.Contacto
import cl.duoc.activaciones.model.EstadoOportunidad
import cl.duoc.activaciones.model.EventoCatalogo
import cl.duoc.activaciones.model.Organizacion
import cl.duoc.activaciones.model.Perfil
import cl.duoc.activaciones.model.Potencial
import cl.duoc.activaciones.model.Prioridad
import cl.duoc.activaciones.model.ResultadoActivacion
import cl.duoc.activaciones.model.Seguimiento
import cl.duoc.activaciones.model.TipoEvento
import cl.duoc.activaciones.model.Usuario
import cl.duoc.activaciones.util.Sesion
import cl.duoc.activaciones.util.parsearFecha
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Pruebas del perfil coordinador (cierre, asignación) y del envío a la API con Retrofit. */
class DetalleViewModelCoordinadorTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<Repositorio>(relaxed = true)
    private val oportunidadRepo = mockk<OportunidadRepository>(relaxed = true)
    private val catalogoRepo = mockk<EventoCatalogoRepository>(relaxed = true)
    private val sesion = mockk<Sesion>(relaxed = true)

    private val inicio = parsearFecha("20/01/2030")

    private fun usuario(id: Long, perfil: Perfil) = Usuario(id, "Usuario $id", "u$id@demo.cl", "x", perfil, "RM")

    private fun op(
        estado: EstadoOportunidad, responsable: Long = 1L, cierre: Long? = null, fechaInicio: Long? = inicio
    ) = OportunidadEntity(
        id = 10L, nombre = "Feria demo", tipo = TipoEvento.FERIA_EMPRESARIAL, descripcion = "Stand informativo",
        fuente = "web", fechaDeteccion = 0, prioridad = Prioridad.MEDIA, potencial = Potencial.MEDIO,
        estado = estado, fechaCambioEstado = 0, responsableId = responsable, fechaInicio = fechaInicio,
        comuna = "Santiago", region = "Metropolitana", publicoEsperado = 80, fechaCierre = cierre
    )

    private fun <T> TestScope.suscribir(flujo: StateFlow<T>) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flujo.collect {} }
    }

    private fun TestScope.crearVm(
        actual: Usuario, o: OportunidadEntity, resultado: ResultadoActivacion? = null
    ): DetalleViewModel {
        every { sesion.usuarioId } returns MutableStateFlow<Long?>(actual.id)
        every { repo.usuario(any()) } returns flowOf(actual)
        every { repo.usuarios() } returns flowOf(listOf(actual))
        every { repo.organizacion(any()) } returns flowOf<Organizacion?>(null)
        every { repo.contactos(any()) } returns flowOf(emptyList<Contacto>())
        every { oportunidadRepo.oportunidad(10L) } returns flowOf<OportunidadEntity?>(o)
        every { oportunidadRepo.historial(10L) } returns flowOf(emptyList<Seguimiento>())
        every { oportunidadRepo.resultado(10L) } returns flowOf<ResultadoActivacion?>(resultado)
        val vm = DetalleViewModel(repo, oportunidadRepo, sesion, 10L, catalogoRepo)
        suscribir(vm.oportunidad)
        suscribir(vm.puedeCerrar)
        suscribir(vm.esCoordinador)
        suscribir(vm.esSupervisor)
        suscribir(vm.puedeAsignar)
        advanceUntilIdle()
        return vm
    }

    // ---------- Cierre: solo el coordinador ----------
    @Test
    fun `el coordinador puede cerrar una oportunidad descartada`() = runTest {
        val vm = crearVm(usuario(5, Perfil.COORDINADOR), op(EstadoOportunidad.DESCARTADA))
        vm.cerrar()
        advanceUntilIdle()
        coVerify { oportunidadRepo.cerrar(any()) }
    }

    @Test
    fun `el supervisor no puede cerrar aunque se cumpla la regla`() = runTest {
        val vm = crearVm(usuario(9, Perfil.SUPERVISOR), op(EstadoOportunidad.DESCARTADA))
        vm.cerrar()
        advanceUntilIdle()
        coVerify(exactly = 0) { oportunidadRepo.cerrar(any()) }
    }

    @Test
    fun `el ejecutivo no puede cerrar su propia oportunidad`() = runTest {
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), op(EstadoOportunidad.DESCARTADA, responsable = 1))
        vm.cerrar()
        advanceUntilIdle()
        coVerify(exactly = 0) { oportunidadRepo.cerrar(any()) }
    }

    @Test
    fun `el coordinador no cierra si no se cumple la regla de cierre`() = runTest {
        val vm = crearVm(usuario(5, Perfil.COORDINADOR), op(EstadoOportunidad.PROPUESTA_ENVIADA))
        vm.cerrar()
        advanceUntilIdle()
        coVerify(exactly = 0) { oportunidadRepo.cerrar(any()) }
    }

    @Test
    fun `el coordinador cierra una confirmada solo si ya tiene resultado`() = runTest {
        val resultado = ResultadoActivacion(10L, 120, 30, 10, "Buen impacto")
        val vm = crearVm(usuario(5, Perfil.COORDINADOR), op(EstadoOportunidad.PARTICIPACION_CONFIRMADA), resultado)
        vm.cerrar()
        advanceUntilIdle()
        coVerify { oportunidadRepo.cerrar(any()) }
    }

    @Test
    fun `solo el coordinador reabre una oportunidad cerrada`() = runTest {
        val coordinador = crearVm(usuario(5, Perfil.COORDINADOR), op(EstadoOportunidad.DESCARTADA, cierre = 5L))
        coordinador.reabrir()
        advanceUntilIdle()
        coVerify { oportunidadRepo.reabrir(any()) }
    }

    @Test
    fun `el ejecutivo no puede reabrir`() = runTest {
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), op(EstadoOportunidad.DESCARTADA, responsable = 1, cierre = 5L))
        vm.reabrir()
        advanceUntilIdle()
        coVerify(exactly = 0) { oportunidadRepo.reabrir(any()) }
    }

    @Test
    fun `una oportunidad cerrada no permite cambiar el estado`() = runTest {
        val vm = crearVm(usuario(5, Perfil.COORDINADOR), op(EstadoOportunidad.DESCARTADA, cierre = 5L))
        vm.cambiarEstado(EstadoOportunidad.PROPUESTA_ENVIADA)
        advanceUntilIdle()
        coVerify(exactly = 0) { oportunidadRepo.cambiarEstado(any(), any()) }
    }

    // ---------- Asignación de responsable y prioridad ----------
    @Test
    fun `el coordinador y el supervisor reasignan el responsable`() = runTest {
        val coordinador = crearVm(usuario(5, Perfil.COORDINADOR), op(EstadoOportunidad.CONTACTO_REALIZADO))
        coordinador.reasignar(2L)
        advanceUntilIdle()
        coVerify { oportunidadRepo.guardar(match { it.responsableId == 2L }) }
    }

    @Test
    fun `el ejecutivo no puede reasignar`() = runTest {
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), op(EstadoOportunidad.CONTACTO_REALIZADO, responsable = 1))
        vm.reasignar(2L)
        advanceUntilIdle()
        coVerify(exactly = 0) { oportunidadRepo.guardar(any()) }
    }

    @Test
    fun `la prioridad la cambia el supervisor y no el coordinador`() = runTest {
        val coordinador = crearVm(usuario(5, Perfil.COORDINADOR), op(EstadoOportunidad.CONTACTO_REALIZADO))
        coordinador.cambiarPrioridad(Prioridad.ALTA)
        advanceUntilIdle()
        coVerify(exactly = 0) { oportunidadRepo.guardar(any()) }
    }

    @Test
    fun `el supervisor cambia la prioridad`() = runTest {
        val supervisor = crearVm(usuario(9, Perfil.SUPERVISOR), op(EstadoOportunidad.CONTACTO_REALIZADO))
        supervisor.cambiarPrioridad(Prioridad.ALTA)
        advanceUntilIdle()
        coVerify { oportunidadRepo.guardar(match { it.prioridad == Prioridad.ALTA }) }
    }

    // ---------- Envío de datos a la API (Retrofit POST) ----------
    @Test
    fun `enviar al catalogo manda el evento y deja registro en el historial`() = runTest {
        coEvery { catalogoRepo.guardar(any()) } returns
                EventoCatalogo(id = 55, nombre = "Feria demo", tipo = "Feria empresarial", fecha = "2030-01-20", lugar = "Santiago, Metropolitana", cupos = 80)
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), op(EstadoOportunidad.CONTACTO_REALIZADO))

        vm.enviarAlCatalogo()
        advanceUntilIdle()

        coVerify {
            catalogoRepo.guardar(match {
                it.id == 0 && it.nombre == "Feria demo" && it.cupos == 80 &&
                        it.lugar == "Santiago, Metropolitana" && it.fecha == "2030-01-20"
            })
        }
        coVerify { oportunidadRepo.agregarSeguimiento(match { it.resultado.contains("55") }) }
        assertTrue(vm.envio.value.mensaje!!.contains("55"))
        assertEquals(false, vm.envio.value.enviando)
    }

    @Test
    fun `enviar sin fecha de inicio avisa y no llama al servidor`() = runTest {
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), op(EstadoOportunidad.CONTACTO_REALIZADO, fechaInicio = null))

        vm.enviarAlCatalogo()
        advanceUntilIdle()

        coVerify(exactly = 0) { catalogoRepo.guardar(any()) }
        assertNotNull(vm.envio.value.mensaje)
    }

    @Test
    fun `si el servidor falla muestra un mensaje y no registra nada`() = runTest {
        coEvery { catalogoRepo.guardar(any()) } throws RuntimeException("sin servidor")
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), op(EstadoOportunidad.CONTACTO_REALIZADO))

        vm.enviarAlCatalogo()
        advanceUntilIdle()

        assertTrue(vm.envio.value.mensaje!!.startsWith("No se pudo enviar"))
        coVerify(exactly = 0) { oportunidadRepo.agregarSeguimiento(any()) }
    }

    @Test
    fun `el aviso del envio se puede descartar`() = runTest {
        coEvery { catalogoRepo.guardar(any()) } throws RuntimeException("sin servidor")
        val vm = crearVm(usuario(1, Perfil.EJECUTIVO), op(EstadoOportunidad.CONTACTO_REALIZADO))
        vm.enviarAlCatalogo()
        advanceUntilIdle()

        vm.mensajeEnvioMostrado()

        assertEquals(null, vm.envio.value.mensaje)
    }
}

