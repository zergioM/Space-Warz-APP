package com.example.game3315298.model

/** Velocidades que el jugador puede elegir para su nave (pixeles por segundo). */
enum class ShipSpeed(val label: String, val pixelsPerSecond: Float) {
    SLOW("SLOW", 250f),
    NORMAL("NORMAL", 400f),
    FAST("FAST", 650f);

    /** Siguiente velocidad; despues de la mas rapida vuelve a la mas lenta. */
    fun next(): ShipSpeed = entries[(ordinal + 1) % entries.size]
}