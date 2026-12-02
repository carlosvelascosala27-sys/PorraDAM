package org.elcampico.porradam.data.model

// Un partido de la jornada
data class Partido(
    val id: Int,                           // número para identificar el partido
    val local: Equipo,
    val visitante: Equipo,
    val resultado: Marcador? = null,       // null = el partido todavía no se ha jugado
    val pronostico: Marcador = Marcador()  // lo que tú apuestas. Empieza en 0 - 0
) {
    // Puntos que te da este partido:
    //  - Resultado exacto: 8 puntos
    //  - Si no: +2 si aciertas quién gana (1 X 2)
    //           +2 si aciertas los goles del local
    //           +2 si aciertas los goles del visitante
    // Si el partido no se ha jugado todavía, devuelve 0
    fun calcularPuntos(): Int {
        if (resultado == null) return 0
        if (resultado == pronostico) return 8   // data class: compara local y visitante

        var puntos = 0
        if (resultado.signo() == pronostico.signo()) puntos += 2
        if (resultado.local == pronostico.local) puntos += 2
        if (resultado.visitante == pronostico.visitante) puntos += 2
        return puntos
    }
}
