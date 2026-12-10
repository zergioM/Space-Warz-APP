package com.example.game3315298.controller

import com.example.game3315298.game.GameConfig
import com.example.game3315298.game.GameRules
import com.example.game3315298.game.GameSession
import com.example.game3315298.model.Bullet
import com.example.game3315298.model.ShipSpeed
import kotlin.math.sign

/**
 * Traduce las acciones del jugador (arrastrar, cruceta, velocidad y disparo)
 * en cambios sobre el estado de la partida. No dibuja nada ni conoce Compose.
 * Las acciones solo se ejecutan mientras la partida esta en curso.
 */
class PlayerController(private val session: GameSession) {

    /**
     * Control tactil: mueve la nave siguiendo el dedo. La velocidad elegida
     * actua como sensibilidad (SLOW mueve menos que el dedo, FAST mas).
     */
    fun drag(dx: Float, dy: Float) {
        if (!session.isPlaying) return
        val player = session.player
        val factor = player.speed / ShipSpeed.NORMAL.pixelsPerSecond
        session.player = GameRules.keepInBounds(
            player.copy(x = player.x + dx * factor, y = player.y + dy * factor),
            session.screenWidth,
            session.screenHeight
        )
        session.dragIntentX = sign(dx)
        session.dragIntentY = sign(dy)
    }

    /**
     * Cruceta direccional: dx y dy valen -1, 0 o 1. Mientras el boton este
     * pulsado, el motor mueve la nave en cada cuadro.
     */
    fun setDirection(dx: Float, dy: Float) {
        if (!session.isPlaying) {
            session.clearMoveInput()
            return
        }
        session.padX = dx
        session.padY = dy
    }

    /** Cambia entre las velocidades SLOW, NORMAL y FAST. */
    fun cycleSpeed() {
        session.cycleSpeed()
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