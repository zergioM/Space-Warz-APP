package com.example.game3315298.game

/**
 * Constantes del juego. Todos los valores que antes estaban dispersos
 * dentro de GameScreen.kt quedan centralizados aqui.
 */
object GameConfig {
    // Partida
    const val INITIAL_LIVES = 3
    const val POINTS_PER_ENEMY = 100
    const val MAX_ENEMIES_ON_SCREEN = 8

    // Nave
    const val SHIP_WIDTH = 80f
    const val SHIP_HEIGHT = 80f
    const val SHIP_BOTTOM_MARGIN = 80f
    const val SHIP_FIRE_OFFSET_Y = 40f
    const val SHIP_MAX_TILT_DEGREES = 12f   // inclinacion maxima al moverse
    const val SHIP_TILT_SMOOTHING = 10f     // que tan rapido se inclina (por segundo)

    // Enemigos
    const val ENEMY_WIDTH = 60f
    const val ENEMY_HEIGHT = 40f
    const val ENEMY_SPEED = 100f          // pixeles por segundo
    const val ENEMY_SPAWN_Y = 40f
    const val ENEMY_BOTTOM_LIMIT = 100f
    const val ENEMY_SPAWN_INTERVAL_MS = 30L

    // Proyectiles
    const val BULLET_WIDTH = 8f
    const val BULLET_HEIGHT = 20f
    const val BULLET_SPEED = 500f         // pixeles por segundo

    // Colisiones (distancia maxima entre centros)
    const val BULLET_HIT_X = 34f
    const val BULLET_HIT_Y = 20f
    const val SHIP_HIT_X = 70f
    const val SHIP_HIT_Y = 50f

    // Ciclo de juego (milisegundos)
    const val FRAME_TIME_MS = 16L         // espera entre actualizaciones (~60 por segundo)
    const val MAX_DELTA_MS = 50L          // tope del tiempo transcurrido, evita saltos
}