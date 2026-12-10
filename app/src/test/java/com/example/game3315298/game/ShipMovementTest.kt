package com.example.game3315298.game

import com.example.game3315298.engine.GameEngine
import com.example.game3315298.model.Player
import com.example.game3315298.model.ShipSpeed
import com.example.game3315298.model.ShipStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class ShipMovementTest {

    private fun playingSession(width: Float = 1000f, height: Float = 2000f): GameSession {
        val session = GameSession()
        session.onStageSizeChanged(width, height)
        session.start()
        return session
    }

    // ---- Movimiento con la cruceta ----

    @Test
    fun la_cruceta_mueve_la_nave_a_su_velocidad() {
        val session = playingSession()
        val engine = GameEngine(session)
        val startX = session.player.x
        session.padX = 1f
        engine.update(100L)
        assertEquals(
            startX + ShipSpeed.NORMAL.pixelsPerSecond * 0.1f,
            session.player.x,
            0.01f
        )
        assertEquals(ShipStatus.MOVING, session.player.status)
    }

    @Test
    fun sin_direccion_la_nave_queda_quieta() {
        val session = playingSession()
        val engine = GameEngine(session)
        val startX = session.player.x
        engine.update(100L)
        assertEquals(startX, session.player.x, 0.001f)
        assertEquals(ShipStatus.IDLE, session.player.status)
    }

    @Test
    fun el_movimiento_en_diagonal_no_es_mas_rapido() {
        val session = playingSession()
        val engine = GameEngine(session)
        val startX = session.player.x
        val startY = session.player.y
        session.padX = 1f
        session.padY = -1f
        engine.update(100L)
        val dx = session.player.x - startX
        val dy = session.player.y - startY
        assertEquals(40f, sqrt(dx * dx + dy * dy), 0.1f)
    }

    // ---- Limites del escenario ----

    @Test
    fun la_nave_no_sale_por_la_derecha() {
        val session = playingSession()
        val engine = GameEngine(session)
        session.padX = 1f
        repeat(200) { engine.update(16L) }
        assertEquals(1000f - GameConfig.SHIP_WIDTH / 2f, session.player.x, 0.01f)
    }

    @Test
    fun la_nave_no_sale_por_la_izquierda() {
        val session = playingSession()
        val engine = GameEngine(session)
        session.padX = -1f
        repeat(200) { engine.update(16L) }
        assertEquals(GameConfig.SHIP_WIDTH / 2f, session.player.x, 0.01f)
    }

    @Test
    fun keepInBounds_funciona_en_distintos_tamanos_de_pantalla() {
        val sizes = listOf(360f to 640f, 1080f to 2400f, 1600f to 2560f)
        for ((width, height) in sizes) {
            val topLeft = GameRules.keepInBounds(Player(-500f, -500f), width, height)
            assertEquals(GameConfig.SHIP_WIDTH / 2f, topLeft.x, 0.001f)
            assertEquals(GameConfig.SHIP_HEIGHT / 2f, topLeft.y, 0.001f)

            val bottomRight = GameRules.keepInBounds(
                Player(width + 500f, height + 500f), width, height
            )
            assertEquals(width - GameConfig.SHIP_WIDTH / 2f, bottomRight.x, 0.001f)
            assertEquals(height - GameConfig.SHIP_HEIGHT / 2f, bottomRight.y, 0.001f)
        }
    }

    @Test
    fun al_cambiar_el_tamano_la_nave_mantiene_su_posicion_relativa() {
        val session = playingSession(1000f, 2000f)
        // La nave empieza en el centro horizontal, cerca del borde inferior
        session.onStageSizeChanged(500f, 1000f)
        assertEquals(250f, session.player.x, 0.01f)
        assertTrue(session.player.y <= 1000f - GameConfig.SHIP_HEIGHT / 2f)
    }

    // ---- Velocidades ----

    @Test
    fun cambiar_de_velocidad_actualiza_la_nave_y_se_conserva_al_reiniciar() {
        val session = playingSession()
        assertEquals(ShipSpeed.NORMAL.pixelsPerSecond, session.player.speed, 0.001f)

        session.cycleSpeed()
        assertEquals(ShipSpeed.FAST, session.speedLevel)
        assertEquals(ShipSpeed.FAST.pixelsPerSecond, session.player.speed, 0.001f)

        session.finish()
        session.restart()
        assertEquals(ShipSpeed.FAST.pixelsPerSecond, session.player.speed, 0.001f)
    }

    @Test
    fun la_velocidad_da_la_vuelta_despues_de_FAST() {
        assertEquals(ShipSpeed.NORMAL, ShipSpeed.SLOW.next())
        assertEquals(ShipSpeed.FAST, ShipSpeed.NORMAL.next())
        assertEquals(ShipSpeed.SLOW, ShipSpeed.FAST.next())
    }

    // ---- Entrada y estados ----

    @Test
    fun al_pausar_se_borra_el_movimiento_pedido() {
        val session = playingSession()
        session.padX = 1f
        session.pause()
        assertEquals(0f, session.padX, 0.001f)
    }
}