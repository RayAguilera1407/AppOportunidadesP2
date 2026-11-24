package cl.duoc.activaciones.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.model.EstadoOportunidad
import cl.duoc.activaciones.model.Potencial
import cl.duoc.activaciones.model.Prioridad
import cl.duoc.activaciones.model.TipoEvento
import cl.duoc.activaciones.ui.screen.PorCerrarContenido
import cl.duoc.activaciones.ui.theme.ActivacionesTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Pruebas de interfaz de la bandeja "Por cerrar" del coordinador. */
class PorCerrarContenidoTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun op(id: Long, nombre: String, estado: EstadoOportunidad) = OportunidadEntity(
        id = id, nombre = nombre, tipo = TipoEvento.FERIA_EMPRESARIAL, descripcion = "desc", fuente = "web",
        fechaDeteccion = 0, prioridad = Prioridad.MEDIA, potencial = Potencial.MEDIO,
        estado = estado, fechaCambioEstado = 0, responsableId = 1
    )

    @Test
    fun sin_pendientes_muestra_el_mensaje_vacio() {
        composeRule.setContent { ActivacionesTheme { PorCerrarContenido(emptyList(), alAbrir = {}) } }

        composeRule.onNodeWithText("No hay oportunidades pendientes de cierre.").assertIsDisplayed()
    }

    @Test
    fun con_pendientes_muestra_las_tarjetas_y_la_ayuda() {
        val lista = listOf(
            op(1, "Seminario de empleabilidad", EstadoOportunidad.PARTICIPACION_CONFIRMADA),
            op(2, "Feria navideña municipal", EstadoOportunidad.DESCARTADA)
        )
        composeRule.setContent { ActivacionesTheme { PorCerrarContenido(lista, alAbrir = {}) } }

        composeRule.onNodeWithText("Seminario de empleabilidad").assertIsDisplayed()
        composeRule.onNodeWithText("Feria navideña municipal").assertIsDisplayed()
        composeRule.onNodeWithText("Descartadas o con participación confirmada. Ábrelas para cerrarlas.")
            .assertIsDisplayed()
    }

    @Test
    fun tocar_una_tarjeta_abre_esa_oportunidad() {
        var abierta = -1L
        val lista = listOf(op(7, "Seminario de empleabilidad", EstadoOportunidad.PARTICIPACION_CONFIRMADA))
        composeRule.setContent { ActivacionesTheme { PorCerrarContenido(lista, alAbrir = { abierta = it }) } }

        composeRule.onNodeWithText("Seminario de empleabilidad").performClick()

        assertEquals(7L, abierta)
    }
}

