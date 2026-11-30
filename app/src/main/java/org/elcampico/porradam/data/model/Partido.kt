package org.elcampico.porradam.data.model

// Un partido de la jornada
data class Partido(
    val id: Int,                           // número para identificar el partido
    val local: Equipo,
    val visitante: Equipo,
    val resultado: Marcador? = null,       // null = el partido todavía no se ha jugado
    val pronostico: Marcador = Marcador()  // lo que tú apuestas. Empieza en 0 - 0
)
