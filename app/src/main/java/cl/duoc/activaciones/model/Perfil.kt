package cl.duoc.activaciones.model

/**
 * Perfiles del caso 007D. "Gestión de activaciones" pasa a ser el perfil COORDINADOR:
 * coordina la participación, asigna responsables y es el único que cierra oportunidades.
 */
enum class Perfil(val etiqueta: String) {
    EJECUTIVO("Ejecutivo comercial"),
    SUPERVISOR("Supervisor comercial"),
    COORDINADOR("Coordinador de activaciones");

    /** Ve todas las oportunidades (el ejecutivo solo ve las suyas). */
    val veTodas: Boolean get() = this != EJECUTIVO

    /** Puede elegir o cambiar el responsable de una oportunidad. */
    val asignaResponsable: Boolean get() = this != EJECUTIVO

    /** Solo el coordinador cierra y reabre oportunidades. */
    val cierraOportunidades: Boolean get() = this == COORDINADOR
}