package cl.duoc.activaciones

import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.model.EstadoOportunidad
import cl.duoc.activaciones.model.Perfil
import cl.duoc.activaciones.model.Potencial
import cl.duoc.activaciones.model.Prioridad
import cl.duoc.activaciones.model.TipoEvento
import cl.duoc.activaciones.model.Usuario
import cl.duoc.activaciones.model.visibles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PerfilTest {

    private fun op(id: Long, responsable: Long) = OportunidadEntity(
        id = id, nombre = "Op $id", tipo = TipoEvento.FERIA_EMPRESARIAL, descripcion = "desc", fuente = "web",
        fechaDeteccion = 0, prioridad = Prioridad.MEDIA, potencial = Potencial.MEDIO,
        estado = EstadoOportunidad.EVENTO_IDENTIFICADO, fechaCambioEstado = 0, responsableId = responsable
    )

    private fun usuario(id: Long, perfil: Perfil) = Usuario(id, "U$id", "u$id@demo.cl", "x", perfil, "RM")

    @Test
    fun `el ejecutivo no ve todo, no asigna y no cierra`() {
        assertFalse(Perfil.EJECUTIVO.veTodas)
        assertFalse(Perfil.EJECUTIVO.asignaResponsable)
        assertFalse(Perfil.EJECUTIVO.cierraOportunidades)
    }

    @Test
    fun `el supervisor ve todo y asigna pero no cierra`() {
        assertTrue(Perfil.SUPERVISOR.veTodas)
        assertTrue(Perfil.SUPERVISOR.asignaResponsable)
        assertFalse(Perfil.SUPERVISOR.cierraOportunidades)
    }

    @Test
    fun `el coordinador ve todo, asigna y es el unico que cierra`() {
        assertTrue(Perfil.COORDINADOR.veTodas)
        assertTrue(Perfil.COORDINADOR.asignaResponsable)
        assertTrue(Perfil.COORDINADOR.cierraOportunidades)
    }

    @Test
    fun `cada perfil tiene su etiqueta`() {
        assertEquals("Ejecutivo comercial", Perfil.EJECUTIVO.etiqueta)
        assertEquals("Supervisor comercial", Perfil.SUPERVISOR.etiqueta)
        assertEquals("Coordinador de activaciones", Perfil.COORDINADOR.etiqueta)
    }

    @Test
    fun `el coordinador ve todas las oportunidades`() {
        val ops = listOf(op(1, responsable = 1), op(2, responsable = 2))
        assertEquals(2, visibles(ops, usuario(5, Perfil.COORDINADOR)).size)
        assertEquals(1, visibles(ops, usuario(1, Perfil.EJECUTIVO)).size)
    }
}

