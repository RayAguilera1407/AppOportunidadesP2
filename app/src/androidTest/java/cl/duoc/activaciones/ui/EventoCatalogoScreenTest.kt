package cl.duoc.activaciones.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import cl.duoc.activaciones.data.remote.EventosCatalogoApi
import cl.duoc.activaciones.data.repository.EventoCatalogoRepository
import cl.duoc.activaciones.model.EventoCatalogo
import cl.duoc.activaciones.ui.screen.EventoCatalogoScreen
import cl.duoc.activaciones.ui.theme.ActivacionesTheme
import cl.duoc.activaciones.viewmodel.EventoCatalogoViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import retrofit2.Response


/**
 * Pruebas de interfaz del catálogo conectado con Retrofit.
 * Se usa una API falsa en memoria (implementa la misma interfaz), sin internet ni servidor.
 */
class EventoCatalogoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class ApiFalsa(inicial: List<EventoCatalogo>) : EventosCatalogoApi {
        val datos = inicial.toMutableList()
        var siguienteId = 100

        override suspend fun listar(): List<EventoCatalogo> = datos.toList()
        override suspend fun obtener(id: Int): EventoCatalogo = datos.first { it.id == id }
        override suspend fun crear(evento: EventoCatalogo): EventoCatalogo {
            val nuevo = evento.copy(id = siguienteId++)
            datos.add(nuevo)
            return nuevo
        }
        override suspend fun actualizar(id: Int, evento: EventoCatalogo): EventoCatalogo {
            val i = datos.indexOfFirst { it.id == id }
            datos[i] = evento.copy(id = id)
            return datos[i]
        }
        override suspend fun eliminar(id: Int): Response<Unit> {
            datos.removeAll { it.id == id }
            return Response.success(Unit)
        }
    }

    private class ApiCaida : EventosCatalogoApi {
        override suspend fun listar(): List<EventoCatalogo> = throw RuntimeException("sin conexión")
        override suspend fun obtener(id: Int): EventoCatalogo = error("no se usa")
        override suspend fun crear(evento: EventoCatalogo): EventoCatalogo = error("no se usa")
        override suspend fun actualizar(id: Int, evento: EventoCatalogo): EventoCatalogo = error("no se usa")
        override suspend fun eliminar(id: Int): Response<Unit> = error("no se usa")
    }

    private val inicial = listOf(
        EventoCatalogo(1, "Feria laboral", "Feria institucional", "2026-12-10", "Peñalolén", 40, "Stands"),
        EventoCatalogo(2, "Expo Emprende", "Feria empresarial", "2027-01-20", "Santiago", 60)
    )

    private fun mostrar(api: EventosCatalogoApi) {
        val vm = EventoCatalogoViewModel(EventoCatalogoRepository(api))
        composeRule.setContent { ActivacionesTheme { EventoCatalogoScreen(alVolver = {}, vm = vm) } }
    }

    private fun esperarTexto(texto: String) {
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun muestra_los_eventos_que_entrega_la_api() {
        mostrar(ApiFalsa(inicial))
        esperarTexto("Feria laboral")

        composeRule.onNodeWithText("Feria laboral").assertIsDisplayed()
        composeRule.onNodeWithText("Expo Emprende").assertIsDisplayed()
        composeRule.onNodeWithText("Catálogo de eventos (2)").assertIsDisplayed()
    }

    @Test
    fun si_la_api_no_responde_muestra_el_error_y_el_boton_reintentar() {
        mostrar(ApiCaida())
        esperarTexto("Reintentar")

        composeRule.onNodeWithText("Reintentar").assertIsDisplayed()
        composeRule.onNodeWithText("No se pudo conectar con el servidor", substring = true).assertIsDisplayed()
    }

    @Test
    fun el_formulario_vacio_muestra_los_errores_de_validacion() {
        mostrar(ApiFalsa(inicial))
        esperarTexto("Feria laboral")

        composeRule.onNodeWithContentDescription("Registrar evento").performClick()
        composeRule.onNodeWithText("Guardar").performClick()

        composeRule.onNodeWithText("El nombre es obligatorio").assertIsDisplayed()
    }

    @Test
    fun editar_un_evento_envia_el_cambio_a_la_api_y_actualiza_la_lista() {
        val api = ApiFalsa(inicial)
        mostrar(api)
        esperarTexto("Feria laboral")

        composeRule.onAllNodesWithContentDescription("Editar")[0].performClick()
        composeRule.onNodeWithText("Cupos").performTextReplacement("55")
        composeRule.onNodeWithText("Guardar").performClick()

        esperarTexto("10/12/2026 · 55 cupos")
         assertEquals(55, api.datos.first { it.id == 1 }.cupos)
    }

    @Test
    fun eliminar_un_evento_lo_borra_en_la_api_y_de_la_lista() {
        val api = ApiFalsa(inicial)
        mostrar(api)
        esperarTexto("Feria laboral")

        composeRule.onAllNodesWithContentDescription("Eliminar")[0].performClick()
        composeRule.onNodeWithText("Eliminar").performClick()

        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText("Feria laboral").fetchSemanticsNodes().isEmpty()
        }
        assertEquals(1, api.datos.size)
    }
}

