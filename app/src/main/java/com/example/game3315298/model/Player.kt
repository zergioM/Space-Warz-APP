package com.example.game3315298.model

/**
 * Modelo de la nave del jugador. Solo guarda datos, no contiene reglas.
 *
 * x, y     Posicion del centro de la nave.
 * speed    Velocidad de movimiento en pixeles por segundo.
 * energy   Energia de la nave (0 a 100). Se usara con escudos y danos en historias posteriores.
 * status   IDLE o MOVING.
 * tilt     Inclinacion visual entre -1 (izquierda) y 1 (derecha). Solo sirve para animar.
 */
data class Player(
    val x: Float,
    val y: Float,
    val speed: Float = ShipSpeed.NORMAL.pixelsPerSecond,
    val energy: Int = 100,
    val status: ShipStatus = ShipStatus.IDLE,
    val tilt: Float = 0f
)