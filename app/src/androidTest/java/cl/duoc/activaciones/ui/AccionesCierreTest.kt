package cl.duoc.activaciones.ui


import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import cl.duoc.activaciones.ui.screen.AccionesCierre
import cl.duoc.activaciones.ui.theme.ActivacionesTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test


/** Pruebas de interfaz del cierre: solo el coordinador de activaciones cierra y reabre. */
class AccionesCierreTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun mostrar(
        cerrada: Boolean, esCoordinador: Boolean, puedeCerrar: Boolean,
        alCerrar: () -> Unit = {}, alReabrir: () -> Unit = {}
    ) {
        composeRule.setContent {
            ActivacionesTheme { AccionesCierre(cerrada, esCoordinador, puedeCerrar, alCerrar, alReabrir) }
        }
    }

    @Test
    fun el_coordinador_con_las_condiciones_cumplidas_puede_cerrar() {
        var cerro = false
        mostrar(cerrada = false, esCoordinador = true, puedeCerrar = true, alCerrar = { cerro = true })

        composeRule.onNodeWithText("Cerrar oportunidad").assertIsEnabled()
        composeRule.onNodeWithText("Cerrar oportunidad").performClick()

        assertTrue(cerro)
    }

    @Test
    fun el_coordinador_sin_resultado_ve_el_boton_bloqueado_y_la_ayuda() {
        mostrar(cerrada = false, esCoordinador = true, puedeCerrar = false)

        composeRule.onNodeWithText("Cerrar oportunidad").assertIsNotEnabled()
        composeRule.onNodeWithText(
            "Para cerrar: descártala, o confirma la participación y registra el resultado."
        ).assertIsDisplayed()
    }

    @Test
    fun quien_no_es_coordinador_no_ve_el_boton_de_cerrar() {
        mostrar(cerrada = false, esCoordinador = false, puedeCerrar = true)

        composeRule.onNodeWithText("Cerrar oportunidad").assertDoesNotExist()
        composeRule.onNodeWithText(
            "Solo el coordinador de activaciones puede cerrar oportunidades."
        ).assertIsDisplayed()
    }

    @Test
    fun el_coordinador_puede_reabrir_una_oportunidad_cerrada() {
        var reabrio = false
        mostrar(cerrada = true, esCoordinador = true, puedeCerrar = true, alReabrir = { reabrio = true })

        composeRule.onNodeWithText("Oportunidad cerrada").assertIsDisplayed()
        composeRule.onNodeWithText("Reabrir oportunidad").performClick()

        assertTrue(reabrio)
    }

    @Test
    fun quien_no_es_coordinador_no_puede_reabrir() {
        mostrar(cerrada = true, esCoordinador = false, puedeCerrar = true)

        composeRule.onNodeWithText("Oportunidad cerrada").assertIsDisplayed()
        composeRule.onNodeWithText("Reabrir oportunidad").assertDoesNotExist()
    }
}
