package com.example.game3315298.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.game3315298.game.GameState

/** Fila de botones inferior. Muestra los botones que corresponden al estado actual. */
@Composable
fun GameControls(
    state: GameState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onFire: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (state) {
            GameState.READY -> WeightedButton(text = "START", onClick = onStart)
            GameState.PLAYING -> {
                WeightedButton(text = "PAUSE", onClick = onPause, weight = 1f)
                WeightedButton(text = "FIRE", onClick = onFire, weight = 2f)
            }
            GameState.PAUSED -> WeightedButton(text = "RESUME", onClick = onResume)
            GameState.GAME_OVER,
            GameState.VICTORY -> WeightedButton(text = "RESTART", onClick = onRestart)
        }
    }
}

@Composable
private fun RowScope.WeightedButton(
    text: String,
    onClick: () -> Unit,
    weight: Float = 1f
) {
    Button(onClick = onClick, modifier = Modifier.weight(weight)) {
        Text(text = text)
    }
}