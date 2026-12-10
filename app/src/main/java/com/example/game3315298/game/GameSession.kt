package com.example.game3315298.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.game3315298.model.Bullet
import com.example.game3315298.model.Enemy
import com.example.game3315298.model.Player

/**
 * Estado de una partida. Es el unico lugar donde viven los valores que
 * cambian durante el juego. Al ser estado de Compose, la interfaz se
 * redibuja sola cuando cualquiera de estos valores cambia.
 *
 * El estado de la partida (GameState) solo se puede cambiar mediante los
 * metodos de esta clase, que validan que la transicion este permitida.
 */
class GameSession {
    var state by mutableStateOf(GameState.READY)
        private set

    val isPlaying: Boolean
        get() = state == GameState.PLAYING

    val isFinished: Boolean
        get() = state == GameState.GAME_OVER || state == GameState.VICTORY

    var score by mutableIntStateOf(0)
    var lives by mutableIntStateOf(GameConfig.INITIAL_LIVES)

    var player by mutableStateOf(Player(0f, 0f))
    var enemies by mutableStateOf(listOf<Enemy>())
    var bullets by mutableStateOf(listOf<Bullet>())

    var screenWidth by mutableFloatStateOf(0f)
        private set
    var screenHeight by mutableFloatStateOf(0f)
        private set

    private var initialized = false

    /**
     * Se llama cada vez que el escenario cambia de tamano.
     * La primera vez coloca la nave y la formacion inicial de enemigos.
     */
    fun onStageSizeChanged(width: Float, height: Float) {
        screenWidth = width
        screenHeight = height
        if (!initialized) {
            placeInitialElements()
            initialized = true
        }
    }

    // ---- Cambios de estado ----

    /** READY -> PLAYING. */
    fun start() {
        if (state == GameState.READY) transitionTo(GameState.PLAYING)
    }

    /** PLAYING -> PAUSED. */
    fun pause() {
        transitionTo(GameState.PAUSED)
    }

    /** PAUSED -> PLAYING. */
    fun resume() {
        if (state == GameState.PAUSED) transitionTo(GameState.PLAYING)
    }

    /** PLAYING -> GAME_OVER. */
    fun finish() {
        transitionTo(GameState.GAME_OVER)
    }

    /** PLAYING -> VICTORY. */
    fun win() {
        transitionTo(GameState.VICTORY)
    }

    /**
     * GAME_OVER o VICTORY -> PLAYING. Restablece por completo los valores
     * de la partida antes de empezar.
     */
    fun restart() {
        if (!isFinished) return
        resetValues()
        transitionTo(GameState.PLAYING)
    }

    /** Cambia de estado solo si la transicion esta permitida. */
    private fun transitionTo(next: GameState): Boolean {
        if (!state.canTransitionTo(next)) return false
        state = next
        return true
    }

    // ---- Valores de la partida ----

    private fun resetValues() {
        score = 0
        lives = GameConfig.INITIAL_LIVES
        bullets = emptyList()
        placeInitialElements()
    }

    private fun placeInitialElements() {
        player = Player(
            x = screenWidth / 2f,
            y = screenHeight - GameConfig.SHIP_BOTTOM_MARGIN
        )
        enemies = GameRules.createEnemyFormation(screenWidth, screenHeight)
    }
}