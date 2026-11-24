package cl.duoc.activaciones.model

import cl.duoc.activaciones.data.local.OportunidadEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Estado del envío de una oportunidad a la API externa (Retrofit). */
data class EnvioCatalogo(
    val enviando: Boolean = false,
    val mensaje: String? = null
)

/**
 * Convierte una oportunidad en el evento que espera la API del catálogo.
 * Devuelve null si la oportunidad no tiene fecha de inicio (la API la exige).
 */
fun OportunidadEntity.aEventoCatalogo(): EventoCatalogo? {
    val inicio = fechaInicio ?: return null
    val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(inicio))
    val lugar = listOf(comuna, region).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Por definir" }
    return EventoCatalogo(
        nombre = nombre.trim().take(120),
        tipo = tipo.etiqueta.take(60),
        fecha = fecha,
        lugar = lugar.take(120),
        cupos = publicoEsperado,
        descripcion = descripcion.trim()
    )
}
