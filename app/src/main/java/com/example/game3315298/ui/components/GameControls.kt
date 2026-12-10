package com.example.game3315298.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3315298.game.GameState
import com.example.game3315298.model.ShipSpeed

/** Fila de controles inferior. Muestra los botones que corresponden al estado actual. */
@Composable
fun GameControls(
    state: GameState,
    speed: ShipSpeed,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onFire: () -> Unit,
    onDirectionChange: (dx: Float, dy: Float) -> Unit,
    onSpeedChange: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (state) {
            GameState.READY -> WeightedButton(text = "START", onClick = onStart)
            GameState.PLAYING -> {
                DirectionPad(onDirectionChange = onDirectionChange)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallButton(
                            text = "PAUSE",
                            onClick = onPause,
                            modifier = Modifier.weight(1f)
                        )
                        SmallButton(
                            text = "SPEED: ${speed.label}",
                            onClick = onSpeedChange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = onFire,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                    ) {
                        Text(text = "FIRE")
                    }
                }
            }
            GameState.PAUSED -> WeightedButton(text = "RESUME", onClick = onResume)
            GameState.GAME_OVER,
            GameState.VICTORY -> WeightedButton(text = "RESTART", onClick = onRestart)
        }
    }
}

@Composable
private fun RowScope.WeightedButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.weight(1f)) {
        Text(text = text)
    }
}

@Composable
private fun SmallButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Text(text = text, fontSize = 12.sp, maxLines = 1)
    }
}