package cl.duoc.activaciones.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.model.EstadoOportunidad
import cl.duoc.activaciones.model.Potencial
import cl.duoc.activaciones.model.Prioridad
import cl.duoc.activaciones.model.TipoEvento
import cl.duoc.activaciones.ui.components.OportunidadCard
import cl.duoc.activaciones.ui.theme.ActivacionesTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test


/** Prueba de interfaz: la tarjeta de oportunidad muestra sus datos y responde a los toques. */
class OportunidadCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun oportunidad() = OportunidadEntity(
        id = 1, nombre = "Feria demo", tipo = TipoEvento.FERIA_EMPRESARIAL, descripcion = "desc", fuente = "web",
        fechaDeteccion = 0, prioridad = Prioridad.ALTA, potencial = Potencial.ALTO,
        estado = EstadoOportunidad.PROPUESTA_ENVIADA, fechaCambioEstado = 0, responsableId = 1,
        comuna = "Peñalolén", region = "Metropolitana"
    )

    @Test
    fun la_tarjeta_muestra_nombre_tipo_estado_y_prioridad() {
        composeRule.setContent { ActivacionesTheme { OportunidadCard(oportunidad()) { } } }

        composeRule.onNodeWithText("Feria demo").assertIsDisplayed()
        composeRule.onNodeWithText("Feria empresarial · Peñalolén, Metropolitana").assertIsDisplayed()
        composeRule.onNodeWithText("Propuesta enviada").assertIsDisplayed()
        composeRule.onNodeWithText("Prioridad Alta").assertIsDisplayed()
    }

    @Test
    fun sin_callbacks_no_se_muestran_los_botones_de_editar_y_eliminar() {
        composeRule.setContent { ActivacionesTheme { OportunidadCard(oportunidad()) { } } }

        composeRule.onNodeWithContentDescription("Editar").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Eliminar").assertDoesNotExist()
    }

    @Test
    fun con_callbacks_los_botones_existen_y_responden() {
        var editado = false
        var eliminado = false
        composeRule.setContent {
            ActivacionesTheme {
                OportunidadCard(
                    o = oportunidad(),
                    onEditar = { editado = true },
                    onEliminar = { eliminado = true },
                    onClick = { }
                )
            }
        }

        composeRule.onNodeWithContentDescription("Editar").performClick()
        composeRule.onNodeWithContentDescription("Eliminar").performClick()

        assertTrue(editado)
        assertTrue(eliminado)
    }

    @Test
    fun tocar_la_tarjeta_llama_a_onClick() {
        var abierta = false
        composeRule.setContent { ActivacionesTheme { OportunidadCard(oportunidad()) { abierta = true } } }

        composeRule.onNodeWithText("Feria demo").performClick()

        assertTrue(abierta)
    }
}

