package org.elcampico.porradam.data.model

// Una persona de la clasificación
data class Participante(
    val id: Int,
    val alias: String,         // "Carlos.V"
    val iniciales: String,     // "CV"
    val puntos: Int,
    val color: Long,           // color del avatar, por ejemplo 0xFFE57373
    val esYo: Boolean = false  // true en tu fila, para pintarla en verde
)
