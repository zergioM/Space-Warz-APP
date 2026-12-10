package com.example.game3315298.game

import com.example.game3315298.model.Bullet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSessionTest {

    // ---- Transiciones permitidas segun GameState ----

    @Test
    fun ready_solo_puede_ir_a_playing() {
        assertTrue(GameState.READY.canTransitionTo(GameState.PLAYING))
        assertFalse(GameState.READY.canTransitionTo(GameState.PAUSED))
        assertFalse(GameState.READY.canTransitionTo(GameState.GAME_OVER))
        assertFalse(GameState.READY.canTransitionTo(GameState.VICTORY))
    }

    @Test
    fun playing_puede_ir_a_paused_game_over_o_victory() {
        assertTrue(GameState.PLAYING.canTransitionTo(GameState.PAUSED))
        assertTrue(GameState.PLAYING.canTransitionTo(GameState.GAME_OVER))
        assertTrue(GameState.PLAYING.canTransitionTo(GameState.VICTORY))
        assertFalse(GameState.PLAYING.canTransitionTo(GameState.READY))
    }

    @Test
    fun paused_solo_puede_volver_a_playing() {
        assertTrue(GameState.PAUSED.canTransitionTo(GameState.PLAYING))
        assertFalse(GameState.PAUSED.canTransitionTo(GameState.GAME_OVER))
        assertFalse(GameState.PAUSED.canTransitionTo(GameState.VICTORY))
    }

    @Test
    fun estados_finales_solo_pueden_ir_a_playing() {
        assertTrue(GameState.GAME_OVER.canTransitionTo(GameState.PLAYING))
        assertFalse(GameState.GAME_OVER.canTransitionTo(GameState.PAUSED))
        assertTrue(GameState.VICTORY.canTransitionTo(GameState.PLAYING))
        assertFalse(GameState.VICTORY.canTransitionTo(GameState.PAUSED))
    }

    // ---- Comportamiento de GameSession ----

    @Test
    fun la_partida_empieza_en_ready() {
        assertEquals(GameState.READY, GameSession().state)
    }

    @Test
    fun flujo_completo_start_pause_resume_finish() {
        val session = GameSession()
        session.start()
        assertEquals(GameState.PLAYING, session.state)
        session.pause()
        assertEquals(GameState.PAUSED, session.state)
        session.resume()
        assertEquals(GameState.PLAYING, session.state)
        session.finish()
        assertEquals(GameState.GAME_OVER, session.state)
    }

    @Test
    fun pausar_fuera_de_playing_se_ignora() {
        val session = GameSession()
        session.pause()
        assertEquals(GameState.READY, session.state)
    }

    @Test
    fun terminar_sin_estar_jugando_se_ignora() {
        val session = GameSession()
        session.finish()
        assertEquals(GameState.READY, session.state)
    }

    @Test
    fun victoria_solo_desde_playing() {
        val session = GameSession()
        session.win()
        assertEquals(GameState.READY, session.state)
        session.start()
        session.win()
        assertEquals(GameState.VICTORY, session.state)
    }

    @Test
    fun restart_se_ignora_mientras_se_juega() {
        val session = GameSession()
        session.start()
        session.score = 300
        session.restart()
        assertEquals(300, session.score)
        assertEquals(GameState.PLAYING, session.state)
    }

    @Test
    fun restart_restablece_todos_los_valores() {
        val session = GameSession()
        session.onStageSizeChanged(1000f, 2000f)
        session.start()
        session.score = 500
        session.lives = 0
        session.bullets = listOf(Bullet(10f, 10f))
        session.enemies = emptyList()
        session.finish()

        session.restart()

        assertEquals(GameState.PLAYING, session.state)
        assertEquals(0, session.score)
        assertEquals(GameConfig.INITIAL_LIVES, session.lives)
        assertTrue(session.bullets.isEmpty())
        assertEquals(3, session.enemies.size)
        assertEquals(500f, session.player.x, 0.001f)
    }
}