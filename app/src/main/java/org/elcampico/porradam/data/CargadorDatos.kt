package org.elcampico.porradam.data

import android.content.Context
import org.elcampico.porradam.data.model.Equipo
import org.elcampico.porradam.data.model.Marcador
import org.elcampico.porradam.data.model.Participante
import org.elcampico.porradam.data.model.Partido
import org.json.JSONArray
import org.json.JSONObject

// Lee los archivos JSON de la carpeta assets y los convierte en listas de datos.
// Es un object porque solo hace falta uno en toda la app.
object CargadorDatos {

    // Lee partidos.json y devuelve la lista de partidos
    fun cargarPartidos(context: Context): List<Partido> {
        val lista = JSONArray(leerArchivo(context, "partidos.json"))
        val partidos = mutableListOf<Partido>()
        for (i in 0 until lista.length()) {
            val p = lista.getJSONObject(i)
            partidos.add(
                Partido(
                    id = p.getInt("id"),
                    local = leerEquipo(p.getJSONObject("local")),
                    visitante = leerEquipo(p.getJSONObject("visitante")),
                    // Si en el JSON pone "resultado": null, el partido no se ha jugado
                    resultado = if (p.isNull("resultado")) null else leerMarcador(p.getJSONObject("resultado")),
                    pronostico = leerMarcador(p.getJSONObject("pronostico"))
                )
            )
        }
        return partidos
    }

    // Lee participantes.json y devuelve la lista de participantes
    fun cargarParticipantes(context: Context): List<Participante> {
        val lista = JSONArray(leerArchivo(context, "participantes.json"))
        val participantes = mutableListOf<Participante>()
        for (i in 0 until lista.length()) {
            val p = lista.getJSONObject(i)
            participantes.add(
                Participante(
                    id = p.getInt("id"),
                    alias = p.getString("alias"),
                    iniciales = p.getString("iniciales"),
                    puntos = p.getInt("puntos"),
                    color = p.getString("color").toLong(16),  // "FFE57373" → 0xFFE57373
                    esYo = p.optBoolean("esYo", false)        // si no aparece, es false
                )
            )
        }
        return participantes
    }

    // Abre un archivo de assets y devuelve todo su texto
    private fun leerArchivo(context: Context, nombre: String): String {
        return context.assets.open(nombre).bufferedReader().use { it.readText() }
    }

    private fun leerEquipo(json: JSONObject): Equipo {
        return Equipo(
            nombre = json.getString("nombre"),
            escudo = json.getString("escudo")
        )
    }

    private fun leerMarcador(json: JSONObject): Marcador {
        return Marcador(
            local = json.getInt("local"),
            visitante = json.getInt("visitante")
        )
    }
}
