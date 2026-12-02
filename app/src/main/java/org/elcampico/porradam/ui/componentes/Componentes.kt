package org.elcampico.porradam.ui.componentes

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.elcampico.porradam.data.model.Equipo
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Partido
import org.elcampico.porradam.ui.theme.PorraDAMTheme

// En el JSON el escudo viene como texto ("escudo_betis").
// Esta función busca en res/drawable la imagen con ese nombre y devuelve su número (R.drawable...)
@SuppressLint("DiscouragedApi")
@Composable
fun idEscudo(nombre: String): Int {
    val context = LocalContext.current
    return context.resources.getIdentifier(nombre, "drawable", context.packageName)
}

// Escudo del equipo (imagen de res/drawable)
@Composable
fun EscudoEquipo(escudo: Int) {
    Image(
        painter = painterResource(escudo),
        contentDescription = null,
        contentScale = ContentScale.Fit,     // cabe entero sin recortarse
        modifier = Modifier.size(30.dp)
    )
}

// Escudo + nombre del equipo
@Composable
fun FilaEquipo(nombre: String,
               escudo: Int,
               modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        EscudoEquipo(escudo)
        Spacer(Modifier.width(12.dp))
        Text(nombre, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
    }
}

// Recuadro con los goles + flecha abajo (-1) y flecha arriba (+1)
@Composable
fun SelectorGoles(goles: Int, onCambiar: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.KeyboardArrowDown, contentDescription = "Quitar gol", tint = Color.Gray,
            modifier = Modifier.size(32.dp).clickable { onCambiar(goles - 1) }
        )
        Text(
            goles.toString(),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Icon(
            Icons.Default.KeyboardArrowUp, contentDescription = "Sumar gol", tint = Color.Gray,
            modifier = Modifier.size(32.dp).clickable { onCambiar(goles + 1) }
        )
    }
}

// Tarjeta blanca de un partido de la pantalla Jornada.
// Recibe el partido y "avisa" a la pantalla cuando se pulsa algo (onEditar / onBorrar)
@Composable
fun PartidoCard(
    partido: Partido,
    onEditar: (golesLocal: Int, golesVisitante: Int) -> Unit,
    onBorrar: () -> Unit
) {
    val pronostico = partido.pronostico
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilaEquipo(partido.local.nombre, idEscudo(partido.local.escudo), Modifier.weight(1f))
                    SelectorGoles(pronostico.local) { nuevo -> onEditar(nuevo, pronostico.visitante) }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilaEquipo(partido.visitante.nombre, idEscudo(partido.visitante.escudo), Modifier.weight(1f))
                    SelectorGoles(pronostico.visitante) { nuevo -> onEditar(pronostico.local, nuevo) }
                }
            }
            // Papelera: borra el pronóstico (lo deja en 0 - 0)
            IconButton(onClick = onBorrar) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar pronóstico", tint = Color(0xFFE57373))
            }
        }
    }
}

// Título grande + subtítulo + un "desplegable" que solo es dibujo
@Composable
fun Cabecera(titulo: String,
             subtitulo: String,
             filtro: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Text(
            "$filtro ▾",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PartidoCardPreview() {
    PorraDAMTheme {
        PartidoCard(
            partido = Partido(
                id = 1,
                local = Equipo("Atlético Madrid", "escudo_atletico_madrid"),
                visitante = Equipo("Real Madrid", "escudo_real_madrid"),
                pronostico = Marcador(2, 1)
            ),
            onEditar = { _, _ -> },
            onBorrar = { }
        )
    }
}