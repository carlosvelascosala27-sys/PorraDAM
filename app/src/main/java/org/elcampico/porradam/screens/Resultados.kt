package org.elcampico.porradam.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.elcampico.porradam.R
import org.elcampico.porradam.data.model.Partido
import org.elcampico.porradam.ui.componentes.FilaEquipo
import org.elcampico.porradam.ui.componentes.idEscudo
import org.elcampico.porradam.viewmodel.JornadaViewModel

@Composable
fun Resultados(
    modifier: Modifier = Modifier,
    // Es el MISMO ViewModel que usa Jornada: si cambias un pronóstico allí,
    // aquí se recalculan los puntos
    viewModel: JornadaViewModel = viewModel()
) {
    Box(modifier.fillMaxSize()) {
        // Capa 1: la foto de la pelota, ocupando toda la pantalla
        Image(
            painter = painterResource(R.drawable.fondo_pantalla_hd),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        // Capa 2: velo negro semitransparente
        Box(
            Modifier
                .matchParentSize()
                .background(Color(0x99000000))
        )

        // Capa 3: el contenido
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()     // hueco para la hora y la batería
                .padding(top = 64.dp),   // hueco para la barra "Porra DAM"
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { CabeceraResultados() }
            // Botones del filtro
            item {
                FiltroResultados(
                    seleccionado = viewModel.filtro,
                    onElegir = { viewModel.cambiarFiltro(it) }
                )
            }
            // Una tarjeta por cada partido que cumple el filtro
            items(viewModel.partidosFiltrados(), key = { it.id }) { partido ->
                ResultadoCard(partido)
            }
            // Si el filtro no deja ningún partido, lo decimos
            if (viewModel.partidosFiltrados().isEmpty()) {
                item {
                    Text("No hay partidos con este filtro", color = Color.White,
                        modifier = Modifier.padding(8.dp))
                }
            }
            item { TotalJornada(viewModel.totalPuntos()) }
        }
    }
}

// Tres botones: Todos / Acertados / Fallados.
// El elegido sale en blanco con letra negra; los demás, solo con borde blanco
@Composable
private fun FiltroResultados(seleccionado: String, onElegir: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (opcion in listOf("Todos", "Acertados", "Fallados")) {
            val elegido = opcion == seleccionado
            Text(
                opcion,
                color = if (elegido) Color.Black else Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(if (elegido) Color.White else Color.Transparent, RoundedCornerShape(20.dp))
                    .border(1.dp, Color.White, RoundedCornerShape(20.dp))
                    .clickable { onElegir(opcion) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

// Títulos en blanco y grandes, como en Jornada, y el selector más grande
@Composable
private fun CabeceraResultados() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Resultados", color = Color.White, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium)
            Text("Resultados oficiales y puntos obtenidos", color = Color.White,
                style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "Jornada 1 ▾",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .border(1.dp, Color.White, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

// Tarjeta de un partido ya jugado, con las esquinas más redondeadas
@Composable
private fun ResultadoCard(partido: Partido) {
    // "!!" = estamos seguros de que no es null, porque solo pintamos partidos jugados
    val resultado = partido.resultado!!
    val pronostico = partido.pronostico
    val puntos = partido.calcularPuntos()
    // Verde si sacas puntos, rojo si sacas 0
    val colorPuntos = if (puntos > 0) Color(0xFF2E7D32) else Color(0xFFC62828)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilaEquipo(partido.local.nombre, idEscudo(partido.local.escudo), Modifier.weight(1f))
                    Text(resultado.local.toString(), fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilaEquipo(partido.visitante.nombre, idEscudo(partido.visitante.escudo), Modifier.weight(1f))
                    Text(resultado.visitante.toString(), fontWeight = FontWeight.Bold)
                }
                // Etiqueta verde con mi pronóstico
                Text(
                    "Tu porra: ${pronostico.local} - ${pronostico.visitante}",
                    color = Color(0xFF2E7D32),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .background(Color(0x1F2E7D32), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            // Cuadrado redondeado con los puntos
            Box(
                Modifier
                    .size(48.dp)
                    .background(colorPuntos.copy(alpha = 0.12f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("+$puntos", color = colorPuntos, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TotalJornada(total: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF9A825))
            Spacer(Modifier.width(8.dp))
            Text("Total jornada", Modifier.weight(1f))
            Text("+$total pts",color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium)
        }
    }
}