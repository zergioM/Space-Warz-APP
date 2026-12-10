package com.example.game3315298.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import com.example.game3315298.game.GameSession
import com.example.game3315298.game.GameState
import com.example.game3315298.ui.components.GameControls
import com.example.game3315298.ui.components.GameHud
import com.example.game3315298.ui.components.GameOverMessage
import com.example.game3315298.ui.components.GamePausedMessage
import com.example.game3315298.ui.components.GameTitle
import com.example.game3315298.ui.components.GameVictoryMessage
import com.example.game3315298.ui.render.drawGame

/**
 * Pantalla principal del juego. Solo conecta las piezas:
 * estado (GameSession), motor (GameEngine), controles (PlayerController)
 * y componentes visuales. No contiene reglas del juego.
 */
@Composable
fun GameScreen() {
    val session = remember { GameSession() }
    val engine = remember(session) { GameEngine(session) }
    val controller = remember(session) { PlayerController(session) }

    // Un unico ciclo de juego. Se cancela automaticamente cuando la partida
    // deja de estar en PLAYING (pausa o fin) o cuando la pantalla sale de la composicion.
    LaunchedEffect(session.isPlaying) {
        if (session.isPlaying) engine.run()
    }

    // Parpadeo de la llama del motor. Se lee dentro del dibujo (flameFlicker.value),
    // asi solo se vuelve a dibujar el escenario y no toda la pantalla.
    val flameFlicker = rememberInfiniteTransition(label = "flame").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flameFlicker"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GameHud(score = session.score, lives = session.lives)

        when (session.state) {
            GameState.READY -> GameTitle()
            GameState.PAUSED -> GamePausedMessage()
            GameState.GAME_OVER -> GameOverMessage()
            GameState.VICTORY -> GameVictoryMessage()
            GameState.PLAYING -> Unit
        }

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
                drawGame(
                    session = session,
                    flicker = if (session.isPlaying) flameFlicker.value else 0.5f
                )
            }
        }

        GameControls(
            state = session.state,
            speed = session.speedLevel,
            onStart = session::start,
            onPause = session::pause,
            onResume = session::resume,
            onRestart = session::restart,
            onFire = controller::fire,
            onDirectionChange = controller::setDirection,
            onSpeedChange = controller::cycleSpeed
        )
    }
}