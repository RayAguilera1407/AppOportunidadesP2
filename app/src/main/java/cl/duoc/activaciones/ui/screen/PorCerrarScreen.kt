package cl.duoc.activaciones.ui.screen

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.activaciones.data.local.OportunidadEntity
import cl.duoc.activaciones.ui.components.OportunidadCard
import cl.duoc.activaciones.ui.components.app
import cl.duoc.activaciones.ui.components.vmFactory
import cl.duoc.activaciones.ui.theme.barraColores
import cl.duoc.activaciones.viewmodel.PorCerrarViewModel

/** Bandeja del coordinador: oportunidades descartadas o confirmadas que esperan su cierre. */
@Composable
fun PorCerrarScreen(alVolver: () -> Unit, alAbrir: (Long) -> Unit) {
    val app = app()
    val vm: PorCerrarViewModel = viewModel(
        factory = vmFactory { PorCerrarViewModel(app.repo, app.oportunidadRepo, app.sesion) }
    )
    val pendientes by vm.pendientes.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = barraColores(),
                title = { Text("Por cerrar (${pendientes.size})") },
                navigationIcon = {
                    IconButton(onClick = alVolver) { Icon(Icons.Default.ArrowBack, contentDescription = "Volver") }
                }
            )
        }
    ) { pad ->
        PorCerrarContenido(pendientes, alAbrir, Modifier.padding(pad))
    }
}

/** Contenido sin estado propio (se prueba directamente en las pruebas de interfaz). */
@Composable
fun PorCerrarContenido(
    pendientes: List<OportunidadEntity>,
    alAbrir: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (pendientes.isEmpty()) {
        Text("No hay oportunidades pendientes de cierre.", modifier.padding(16.dp))
    } else {
        LazyColumn(modifier.fillMaxSize()) {
            item {
                Text(
                    "Descartadas o con participación confirmada. Ábrelas para cerrarlas.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
            items(pendientes, key = { it.id }) { o -> OportunidadCard(o) { alAbrir(o.id) } }
        }
    }
}
