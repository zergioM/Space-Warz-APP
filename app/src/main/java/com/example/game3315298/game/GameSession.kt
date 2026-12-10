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
 */
class GameSession {
    var gameStarted by mutableStateOf(false)
    var gameOver by mutableStateOf(false)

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

    /** Restaura todos los valores y empieza una partida nueva. */
    fun restart() {
        score = 0
        lives = GameConfig.INITIAL_LIVES
        bullets = emptyList()
        placeInitialElements()
        gameOver = false
        gameStarted = true
    }

    /** Pasa de la pantalla de inicio a la partida. */
    fun start() {
        gameStarted = true
    }

    /** Termina la partida actual. */
    fun finish() {
        gameStarted = false
        gameOver = true
    }

    private fun placeInitialElements() {
        player = Player(
            x = screenWidth / 2f,
            y = screenHeight - GameConfig.SHIP_BOTTOM_MARGIN
        )
        enemies = GameRules.createEnemyFormation(screenWidth, screenHeight)
    }
}