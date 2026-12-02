package org.elcampico.porradam.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.elcampico.porradam.data.CargadorDatos
import org.elcampico.porradam.data.model.Participante

// Guarda los participantes de la clasificación.
class ClasificacionViewModel(app: Application) : AndroidViewModel(app) {

    val participantes = mutableStateListOf<Participante>()

    // FILTRO: lo que escribes en el buscador
    var busqueda by mutableStateOf("")
        private set

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    // Participantes cuyo alias contiene lo buscado (sin importar mayúsculas)
    fun participantesFiltrados(): List<Participante> {
        return participantes.filter { it.alias.contains(busqueda, ignoreCase = true) }
    }

    // Posición real en la clasificación (1, 2, 3...), aunque haya un filtro puesto
    fun posicionDe(participante: Participante): Int {
        return participantes.indexOf(participante) + 1
    }

    init {
        // Los cargamos ordenados de más a menos puntos
        participantes.addAll(
            CargadorDatos.cargarParticipantes(app).sortedByDescending { it.puntos }
        )
    }

    // EDITAR: cambia el alias de un participante
    fun editarAlias(id: Int, nuevoAlias: String) {
        val posicion = participantes.indexOfFirst { it.id == id }
        if (posicion == -1) return
        if (nuevoAlias.isBlank()) return  // no dejamos alias vacíos
        participantes[posicion] = participantes[posicion].copy(alias = nuevoAlias)
    }

    // BORRAR: quita a un participante de la lista
    fun borrarParticipante(id: Int) {
        participantes.removeAll { it.id == id }
    }
}
