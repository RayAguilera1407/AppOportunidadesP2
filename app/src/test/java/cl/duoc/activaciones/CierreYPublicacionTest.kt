package cl.duoc.activaciones

import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.model.EstadoOportunidad
import cl.duoc.activaciones.model.Potencial
import cl.duoc.activaciones.model.Prioridad
import cl.duoc.activaciones.model.TipoEvento
import cl.duoc.activaciones.model.aEventoCatalogo
import cl.duoc.activaciones.model.porCerrar
import cl.duoc.activaciones.util.parsearFecha
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CierreYPublicacionTest {

    private fun op(
        id: Long, estado: EstadoOportunidad, cierre: Long? = null, inicio: Long? = parsearFecha("20/01/2030"),
        comuna: String = "Santiago", region: String = "Metropolitana", nombre: String = "Feria demo"
    ) = OportunidadEntity(
        id = id, nombre = nombre, tipo = TipoEvento.FERIA_EMPRESARIAL, descripcion = "  Stand informativo  ",
        fuente = "web", fechaDeteccion = 0, prioridad = Prioridad.MEDIA, potencial = Potencial.MEDIO,
        estado = estado, fechaCambioEstado = 0, responsableId = 1, fechaInicio = inicio,
        comuna = comuna, region = region, publicoEsperado = 80, fechaCierre = cierre
    )

    // ---------- porCerrar ----------
    @Test
    fun `por cerrar incluye descartadas y confirmadas abiertas`() {
        val ops = listOf(
            op(1, EstadoOportunidad.DESCARTADA),
            op(2, EstadoOportunidad.PARTICIPACION_CONFIRMADA),
            op(3, EstadoOportunidad.PROPUESTA_ENVIADA)
        )
        assertEquals(listOf(1L, 2L), porCerrar(ops).map { it.id })
    }

    @Test
    fun `por cerrar excluye las que ya estan cerradas`() {
        val ops = listOf(
            op(1, EstadoOportunidad.DESCARTADA, cierre = 100L),
            op(2, EstadoOportunidad.PARTICIPACION_CONFIRMADA)
        )
        assertEquals(listOf(2L), porCerrar(ops).map { it.id })
    }

    // ---------- aEventoCatalogo ----------
    @Test
    fun `la oportunidad se convierte en un evento del catalogo`() {
        val e = op(1, EstadoOportunidad.CONTACTO_REALIZADO).aEventoCatalogo()
        assertNotNull(e)
        assertEquals("Feria demo", e!!.nombre)
        assertEquals("Feria empresarial", e.tipo)
        assertEquals("2030-01-20", e.fecha)
        assertEquals("Santiago, Metropolitana", e.lugar)
        assertEquals(80, e.cupos)
        assertEquals("Stand informativo", e.descripcion)
        assertEquals(0, e.id)
    }

    @Test
    fun `sin fecha de inicio no se puede enviar`() {
        assertNull(op(1, EstadoOportunidad.CONTACTO_REALIZADO, inicio = null).aEventoCatalogo())
    }

    @Test
    fun `sin comuna ni region el lugar queda por definir`() {
        val e = op(1, EstadoOportunidad.CONTACTO_REALIZADO, comuna = "", region = "").aEventoCatalogo()
        assertEquals("Por definir", e!!.lugar)
    }

    @Test
    fun `un nombre muy largo se recorta al maximo del servidor`() {
        val e = op(1, EstadoOportunidad.CONTACTO_REALIZADO, nombre = "A".repeat(200)).aEventoCatalogo()
        assertEquals(120, e!!.nombre.length)
    }
}

