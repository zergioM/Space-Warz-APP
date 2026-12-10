package com.example.game3315298.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.game3315298.model.Bullet
import com.example.game3315298.model.Enemy
import com.example.game3315298.model.Player
import com.example.game3315298.model.ShipSpeed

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

    /** Velocidad elegida para la nave. Se conserva entre partidas. */
    var speedLevel by mutableStateOf(ShipSpeed.NORMAL)
        private set

    // Intencion de movimiento del jugador. No son estado de Compose:
    // las escribe el controlador y las lee el motor en cada cuadro.
    var padX: Float = 0f          // direccion de la cruceta en X (-1, 0 o 1)
    var padY: Float = 0f          // direccion de la cruceta en Y (-1, 0 o 1)
    var dragIntentX: Float = 0f   // direccion del arrastre en X durante este cuadro
    var dragIntentY: Float = 0f   // direccion del arrastre en Y durante este cuadro

    var screenWidth by mutableFloatStateOf(0f)
        private set
    var screenHeight by mutableFloatStateOf(0f)
        private set

    private var initialized = false

    /**
     * Se llama cada vez que el escenario cambia de tamano.
     * La primera vez coloca la nave y la formacion inicial de enemigos.
     * Despues, mantiene la nave en la misma posicion relativa y dentro de los limites.
     */
    fun onStageSizeChanged(width: Float, height: Float) {
        val oldWidth = screenWidth
        val oldHeight = screenHeight
        screenWidth = width
        screenHeight = height
        if (!initialized) {
            placeInitialElements()
            initialized = true
        } else if (oldWidth > 0f && oldHeight > 0f &&
            (oldWidth != width || oldHeight != height)
        ) {
            player = GameRules.keepInBounds(
                player.copy(
                    x = player.x * width / oldWidth,
                    y = player.y * height / oldHeight
                ),
                width,
                height
            )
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
        clearMoveInput()
        return true
    }

    // ---- Nave ----

    /** Pasa a la siguiente velocidad (SLOW, NORMAL, FAST) y la aplica a la nave. */
    fun cycleSpeed() {
        speedLevel = speedLevel.next()
        player = player.copy(speed = speedLevel.pixelsPerSecond)
    }

    /** Borra cualquier movimiento pedido, para que la nave no siga avanzando sola. */
    fun clearMoveInput() {
        padX = 0f
        padY = 0f
        dragIntentX = 0f
        dragIntentY = 0f
    }

    // ---- Valores de la partida ----

    private fun resetValues() {
        score = 0
        lives = GameConfig.INITIAL_LIVES
        bullets = emptyList()
        clearMoveInput()
        placeInitialElements()
    }

    private fun placeInitialElements() {
        player = Player(
            x = screenWidth / 2f,
            y = screenHeight - GameConfig.SHIP_BOTTOM_MARGIN,
            speed = speedLevel.pixelsPerSecond
        )
        enemies = GameRules.createEnemyFormation(screenWidth, screenHeight)
    }
}