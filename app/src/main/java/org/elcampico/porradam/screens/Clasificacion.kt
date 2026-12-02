package org.elcampico.porradam.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.elcampico.porradam.R
import org.elcampico.porradam.data.model.Participante
import org.elcampico.porradam.viewmodel.ClasificacionViewModel

@Composable
fun Clasificacion(
    modifier: Modifier = Modifier,
    viewModel: ClasificacionViewModel = viewModel()
) {
    // Participante que estamos editando. null = el cuadro de editar está cerrado
    var editando by remember { mutableStateOf<Participante?>(null) }

    Box(modifier.fillMaxSize()) {
        // Capa 1: la foto de la pelota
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
            contentPadding = PaddingValues(12.dp)
        ) {
            item { CabeceraClasificacion() }
            item { Spacer(Modifier.height(8.dp)) }
            // Buscador por nombre
            item {
                OutlinedTextField(
                    value = viewModel.busqueda,
                    onValueChange = { viewModel.cambiarBusqueda(it) },
                    placeholder = { Text("Buscar participante") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { Spacer(Modifier.height(12.dp)) }
            // Parte de arriba de la tabla blanca (esquinas de arriba redondeadas)
            item { TitulosTabla() }

            // Una fila por cada participante que cumple la búsqueda
            items(viewModel.participantesFiltrados(), key = { it.id }) { participante ->
                FilaClasificacion(
                    // La posición es la real, aunque estés buscando
                    posicion = viewModel.posicionDe(participante),
                    participante = participante,
                    onEditar = { editando = participante },
                    onBorrar = { viewModel.borrarParticipante(participante.id) }
                )
            }

            // Si nadie coincide con la búsqueda, lo decimos dentro de la tabla
            if (viewModel.participantesFiltrados().isEmpty()) {
                item {
                    Text(
                        "Nadie se llama así",
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(16.dp)
                    )
                }
            }

            // Parte de abajo de la tabla blanca (esquinas de abajo redondeadas)
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(Color.White, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                )
            }
        }
    }

    // Si hay alguien en "editando", enseñamos el cuadro para cambiarle el alias
    val participanteEditando = editando
    if (participanteEditando != null) {
        DialogoEditarAlias(
            participante = participanteEditando,
            onGuardar = { nuevoAlias ->
                viewModel.editarAlias(participanteEditando.id, nuevoAlias)
                editando = null
            },
            onCancelar = { editando = null }
        )
    }
}

// Títulos en blanco y grandes, igual que en Resultados
@Composable
private fun CabeceraClasificacion() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Clasificación", color = Color.White, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium)
            Text("Puntos de toda la temporada", color = Color.White,
                style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            "General ▾",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .border(1.dp, Color.White, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

// Títulos de las columnas, arriba de la tabla blanca
@Composable
private fun TitulosTabla() {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(top = 8.dp, start = 4.dp, end = 4.dp)
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text("#", Modifier.width(38.dp), color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            Text("Participante", Modifier.weight(1f), color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            Text("Puntos", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        }
        HorizontalDivider(color = Color(0xFFEEEEEE))
    }
}

@Composable
private fun FilaClasificacion(
    posicion: Int,
    participante: Participante,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    // Los 3 primeros llevan medalla: oro, plata y bronce
    val colorMedalla = when (posicion) {
        1 -> Color(0xFFFFD54F)
        2 -> Color(0xFFCFD8DC)
        3 -> Color(0xFFFFAB91)
        else -> Color.Transparent
    }
    // Tu fila: fondo verde y en negrita
    val fondo = if (participante.esYo) Color(0xFFE8F5E9) else Color.Transparent
    val negrita = if (participante.esYo) FontWeight.Bold else FontWeight.Normal

    // Caja blanca de fondo para que todas las filas formen una sola tabla
    Box(
        Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 4.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(fondo, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Número de posición (con circulito de color si es medalla)
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(colorMedalla),
                contentAlignment = Alignment.Center
            ) {
                Text(posicion.toString(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(12.dp))
            // Avatar de color con las iniciales
            Box(
                Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(participante.color)),
                contentAlignment = Alignment.Center
            ) {
                Text(participante.iniciales, color = Color.White, fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.width(12.dp))
            Text(participante.alias, Modifier.weight(1f), fontWeight = negrita)
            Text(participante.puntos.toString(), fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            // Lápiz: editar el alias
            Icon(
                Icons.Default.Edit, contentDescription = "Editar", tint = Color.Gray,
                modifier = Modifier.size(22.dp).clickable { onEditar() }
            )
            Spacer(Modifier.width(8.dp))
            // Papelera: borrar al participante
            Icon(
                Icons.Default.Delete, contentDescription = "Borrar", tint = Color(0xFFE57373),
                modifier = Modifier.size(22.dp).clickable { onBorrar() }
            )
        }
    }
}

// Cuadro que sale encima de la pantalla para cambiar el alias
@Composable
private fun DialogoEditarAlias(
    participante: Participante,
    onGuardar: (String) -> Unit,
    onCancelar: () -> Unit
) {
    // Empieza con el alias que ya tenía
    var texto by remember { mutableStateOf(participante.alias) }

    AlertDialog(
        onDismissRequest = onCancelar,   // tocar fuera del cuadro = cancelar
        title = { Text("Editar participante") },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Alias") },
                singleLine = true
            )
        },
        confirmButton = {
            // No dejamos guardar si el alias está vacío
            TextButton(onClick = { onGuardar(texto) }, enabled = texto.isNotBlank()) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
