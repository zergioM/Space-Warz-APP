package com.example.game3315298.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Barra superior con la puntuacion y las vidas. */
@Composable
fun GameHud(score: Int, lives: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = "SCORE", color = Color.LightGray, fontSize = 12.sp)
            Text(
                text = "%04d".format(score),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = "LIVES", color = Color.LightGray, fontSize = 12.sp)
            Text(
                text = "x $lives",
                color = Color.Red,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Titulo que se muestra en el estado READY. */
@Composable
fun GameTitle() {
    Text(
        text = "SPACE SHOOTER",
        color = Color.White,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

/** Mensaje del estado PAUSED. */
@Composable
fun GamePausedMessage() {
    CenteredMessage(text = "PAUSA", color = Color.White)
}

/** Mensaje del estado GAME_OVER. */
@Composable
fun GameOverMessage() {
    CenteredMessage(text = "GAME OVER", color = Color.Red)
}

/** Mensaje del estado VICTORY. */
@Composable
fun GameVictoryMessage() {
    CenteredMessage(text = "VICTORIA", color = Color.Green)
}

@Composable
private fun CenteredMessage(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
}