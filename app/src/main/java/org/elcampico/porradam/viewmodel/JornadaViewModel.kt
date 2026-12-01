package org.elcampico.porradam.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import org.elcampico.porradam.data.CargadorDatos
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Partido

// Guarda los partidos de la jornada y tus pronósticos.
// Es AndroidViewModel (y no ViewModel normal) porque necesita el contexto
// de la app para poder leer el JSON de assets.
class JornadaViewModel(app: Application) : AndroidViewModel(app) {

    // Lista "observable": cuando cambia, la pantalla se vuelve a pintar sola
    val partidos = mutableStateListOf<Partido>()

    // init se ejecuta una sola vez, al crear el ViewModel
    init {
        partidos.addAll(CargadorDatos.cargarPartidos(app))
    }

    // EDITAR: cambia los goles del pronóstico de un partido
    fun editarPronostico(id: Int, golesLocal: Int, golesVisitante: Int) {
        val posicion = partidos.indexOfFirst { it.id == id }
        if (posicion == -1) return
        // Los goles no pueden ser negativos
        if (golesLocal < 0 || golesVisitante < 0) return
        val partido = partidos[posicion]
        // copy() crea un partido igual pero con el pronóstico nuevo
        partidos[posicion] = partido.copy(pronostico = Marcador(golesLocal, golesVisitante))
    }

    // BORRAR: deja el pronóstico de un partido otra vez en 0 - 0
    fun borrarPronostico(id: Int) {
        editarPronostico(id, 0, 0)
    }
}
