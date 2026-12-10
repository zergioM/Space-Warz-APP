package com.example.game3315298.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.example.game3315298.controller.PlayerController
import com.example.game3315298.engine.GameEngine
import com.example.game3315298.game.GameConfig
import com.example.game3315298.game.GameSession
import com.example.game3315298.ui.components.GameControls
import com.example.game3315298.ui.components.GameHud
import com.example.game3315298.ui.components.GameOverMessage
import com.example.game3315298.ui.components.GameTitle
import com.example.game3315298.ui.render.drawGame
import kotlinx.coroutines.delay

/**
 * Pantalla principal del juego. Solo conecta las piezas:
 * estado (GameSession), actualizacion (GameEngine), controles (PlayerController)
 * y componentes visuales. No contiene reglas del juego.
 */
@Composable
fun GameScreen() {
    val session = remember { GameSession() }
    val engine = remember(session) { GameEngine(session) }
    val controller = remember(session) { PlayerController(session) }

    // Proyectiles y colisiones (se unificara con el resto en HU-02)
    LaunchedEffect(session.gameStarted) {
        while (session.gameStarted) {
            engine.updateBullets()
            engine.resolveCollisions()
            delay(GameConfig.BULLET_TICK_MS)
        }
    }

    // Enemigos: movimiento y aparicion
    LaunchedEffect(session.gameStarted) {
        while (session.gameStarted) {
            delay(GameConfig.ENEMY_TICK_MS)
            engine.updateEnemies()
            engine.spawnEnemy()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameHud(score = session.score, lives = session.lives)

        if (!session.gameStarted) GameTitle()
        if (session.gameOver) GameOverMessage()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { size ->
                        session.onStageSizeChanged(
                            size.width.toFloat(),
                            size.height.toFloat()
                        )
                    }
                    .pointerInput(controller) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            controller.drag(dragAmount.x, dragAmount.y)
                        }
                    }
            ) {
                drawGame(session)
            }
        }

        GameControls(
            gameStarted = session.gameStarted,
            gameOver = session.gameOver,
            onStart = session::start,
            onRestart = session::restart,
            onFire = controller::fire
        )
    }
}