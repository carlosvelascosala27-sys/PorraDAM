package org.elcampico.porradam.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import org.elcampico.porradam.data.CargadorDatos
import org.elcampico.porradam.data.model.Participante

// Guarda los participantes de la clasificación.
class ClasificacionViewModel(app: Application) : AndroidViewModel(app) {

    val participantes = mutableStateListOf<Participante>()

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
