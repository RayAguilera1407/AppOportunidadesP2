package cl.duoc.activaciones.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import cl.duoc.activaciones.ui.screen.LoginScreen
import cl.duoc.activaciones.ui.theme.ActivacionesTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test


/** Pruebas de interfaz del login (usa la base real de la app instalada en el emulador). */
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var entro = false
    private var fueARegistro = false

    private fun mostrar() {
        entro = false
        fueARegistro = false
        composeRule.setContent {
            ActivacionesTheme { LoginScreen(alEntrar = { entro = true }, alRegistrar = { fueARegistro = true }) }
        }
    }

    @Test
    fun muestra_el_titulo_los_campos_y_los_botones() {
        mostrar()

        composeRule.onNodeWithText("Activaciones").assertIsDisplayed()
        composeRule.onNodeWithText("Correo").assertIsDisplayed()
        composeRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeRule.onNodeWithText("INGRESAR").assertIsDisplayed()
        composeRule.onNodeWithText("Crear cuenta").assertIsDisplayed()
    }

    @Test
    fun con_los_campos_vacios_pide_correo_y_contrasena() {
        mostrar()

        composeRule.onNodeWithText("Correo").performTextReplacement("")
        composeRule.onNodeWithText("Contraseña").performTextReplacement("")
        composeRule.onNodeWithText("INGRESAR").performClick()

        composeRule.onNodeWithText("Ingresa correo y contraseña").assertIsDisplayed()
        assertFalse(entro)
    }

    @Test
    fun con_credenciales_incorrectas_muestra_el_error_y_no_entra() {
        mostrar()

        composeRule.onNodeWithText("Correo").performTextReplacement("nadie@demo.cl")
        composeRule.onNodeWithText("Contraseña").performTextReplacement("incorrecta")
        composeRule.onNodeWithText("INGRESAR").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Correo o contraseña incorrectos").fetchSemanticsNodes().isNotEmpty()
        }
        assertFalse(entro)
    }

    @Test
    fun crear_cuenta_navega_al_registro() {
        mostrar()

        composeRule.onNodeWithText("Crear cuenta").performClick()

        assertTrue(fueARegistro)
    }
}

