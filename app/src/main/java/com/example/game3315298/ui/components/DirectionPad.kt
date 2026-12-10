package com.example.game3315298.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

private val PadButtonSize = 48.dp

/**
 * Cruceta con cuatro botones direccionales. Mientras un boton esta pulsado
 * informa la direccion (-1, 0 o 1 en cada eje) y al soltarlo informa 0.
 */
@Composable
fun DirectionPad(
    onDirectionChange: (dx: Float, dy: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var up by remember { mutableStateOf(false) }
    var down by remember { mutableStateOf(false) }
    var left by remember { mutableStateOf(false) }
    var right by remember { mutableStateOf(false) }

    fun notifyChange() {
        val dx = (if (right) 1f else 0f) - (if (left) 1f else 0f)
        val dy = (if (down) 1f else 0f) - (if (up) 1f else 0f)
        onDirectionChange(dx, dy)
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        PadButton(rotation = 0f, pressed = up) { up = it; notifyChange() }
        Row(horizontalArrangement = Arrangement.Center) {
            PadButton(rotation = 270f, pressed = left) { left = it; notifyChange() }
            Spacer(modifier = Modifier.size(PadButtonSize))
            PadButton(rotation = 90f, pressed = right) { right = it; notifyChange() }
        }
        PadButton(rotation = 180f, pressed = down) { down = it; notifyChange() }
    }
}

@Composable
private fun PadButton(
    rotation: Float,
    pressed: Boolean,
    onPressedChange: (Boolean) -> Unit
) {
    val currentOnChange by rememberUpdatedState(onPressedChange)
    Box(
        modifier = Modifier
            .size(PadButtonSize)
            .clip(RoundedCornerShape(8.dp))
            .background(if (pressed) Color(0xFF5C6BC0) else Color(0xFF2B2B2B))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        currentOnChange(true)
                        try {
                            tryAwaitRelease()
                        } finally {
                            // Tambien se ejecuta si el boton desaparece mientras esta pulsado
                            currentOnChange(false)
                        }
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val arrow = Path().apply {
                moveTo(size.width / 2f, size.height * 0.25f)
                lineTo(size.width * 0.28f, size.height * 0.70f)
                lineTo(size.width * 0.72f, size.height * 0.70f)
                close()
            }
            rotate(degrees = rotation) {
                drawPath(arrow, color = Color.White)
            }
        }
    }
}