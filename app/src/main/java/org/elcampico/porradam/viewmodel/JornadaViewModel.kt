package org.elcampico.porradam.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    // FILTRO de Resultados: "Todos", "Acertados" o "Fallados".
    // Es un mutableStateOf: cuando cambia, la pantalla se repinta
    var filtro by mutableStateOf("Todos")
        private set   // solo el ViewModel puede cambiarlo (con cambiarFiltro)

    // init se ejecuta una sola vez, al crear el ViewModel
    init {
        partidos.addAll(CargadorDatos.cargarPartidos(app))
    }

    fun cambiarFiltro(nuevo: String) {
        filtro = nuevo
    }

    // Partidos jugados que cumplen el filtro elegido
    //  - Acertados: te han dado algún punto
    //  - Fallados: te han dado 0 puntos
    fun partidosFiltrados(): List<Partido> {
        return when (filtro) {
            "Acertados" -> partidosJugados().filter { it.calcularPuntos() > 0 }
            "Fallados" -> partidosJugados().filter { it.calcularPuntos() == 0 }
            else -> partidosJugados()
        }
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

    // Partidos que ya tienen resultado (los que salen en la pantalla Resultados)
    fun partidosJugados(): List<Partido> {
        return partidos.filter { it.resultado != null }
    }

    // Suma los puntos de todos los partidos jugados
    fun totalPuntos(): Int {
        return partidosJugados().sumOf { it.calcularPuntos() }
    }

    // BORRAR: deja el pronóstico de un partido otra vez en 0 - 0
    fun borrarPronostico(id: Int) {
        editarPronostico(id, 0, 0)
    }
}
