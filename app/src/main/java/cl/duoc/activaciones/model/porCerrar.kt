package cl.duoc.activaciones.model

import cl.duoc.activaciones.data.local.OportunidadEntity

/**
 * Oportunidades abiertas que ya pueden pasar a cierre: las descartadas y las que tienen
 * la participación confirmada. (El detalle exige además el resultado antes de cerrar.)
 */
fun porCerrar(ops: List<OportunidadEntity>): List<OportunidadEntity> = ops.filter {
    it.fechaCierre == null &&
            (it.estado == EstadoOportunidad.DESCARTADA || it.estado == EstadoOportunidad.PARTICIPACION_CONFIRMADA)
}

