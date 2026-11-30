package org.elcampico.porradam.data.model

// Los goles de un partido. Si no se ponen, es un 0 - 0
data class Marcador(
    val local: Int = 0,
    val visitante: Int = 0
) {
    // Dice quién gana: '1' gana el local, 'X' empate, '2' gana el visitante
    fun signo(): Char {
        if (local > visitante) return '1'
        if (local < visitante) return '2'
        return 'X'
    }
}
