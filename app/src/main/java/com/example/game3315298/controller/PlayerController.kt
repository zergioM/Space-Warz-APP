package com.example.game3315298.controller

import com.example.game3315298.game.GameConfig
import com.example.game3315298.game.GameSession
import com.example.game3315298.model.Bullet
import com.example.game3315298.model.Player

/**
 * Traduce las acciones del jugador (arrastrar y disparar) en cambios
 * sobre el estado de la partida. No dibuja nada ni conoce Compose.
 * Las acciones solo se ejecutan mientras la partida esta en curso.
 */
class PlayerController(private val session: GameSession) {

    /** Mueve la nave segun el arrastre, sin dejarla salir del escenario. */
    fun drag(dx: Float, dy: Float) {
        if (!session.isPlaying) return
        val half = GameConfig.SHIP_WIDTH / 2f
        val current = session.player
        session.player = Player(
            x = (current.x + dx).coerceIn(half, session.screenWidth - half),
            y = (current.y + dy).coerceIn(half, session.screenHeight - half)
        )
    }

    /** Crea un proyectil justo delante de la nave. */
    fun fire() {
        if (!session.isPlaying) return
        val player = session.player
        session.bullets = session.bullets + Bullet(
            x = player.x,
            y = player.y - GameConfig.SHIP_FIRE_OFFSET_Y
        )
    }
}