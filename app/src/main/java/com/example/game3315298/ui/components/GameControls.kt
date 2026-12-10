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

/** Fila de botones inferior. Muestra START, FIRE o RESTART segun el estado. */
@Composable
fun GameControls(
    gameStarted: Boolean,
    gameOver: Boolean,
    onStart: () -> Unit,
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
        when {
            gameOver -> WeightedButton(text = "RESTART", onClick = onRestart)
            !gameStarted -> WeightedButton(text = "START", onClick = onStart)
            else -> WeightedButton(text = "FIRE", onClick = onFire)
        }
    }
}

@Composable
private fun RowScope.WeightedButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.weight(1f)) {
        Text(text = text)
    }
}