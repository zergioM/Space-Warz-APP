package com.example.game3315298.ui.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.game3315298.game.GameConfig
import com.example.game3315298.game.GameSession

/** Dibuja todo el escenario. Solo lee el estado, nunca lo modifica. */
fun DrawScope.drawGame(session: GameSession) {
    drawRect(color = Color.Black)
    drawPlayer(session)
    drawEnemies(session)
    drawBullets(session)
}

private fun DrawScope.drawPlayer(session: GameSession) {
    val player = session.player
    val left = player.x - GameConfig.SHIP_WIDTH / 2
    val right = player.x + GameConfig.SHIP_WIDTH / 2
    val top = player.y - GameConfig.SHIP_HEIGHT / 2
    val bottom = player.y + GameConfig.SHIP_HEIGHT / 2
    val shipPath = Path().apply {
        moveTo(player.x, top)
        lineTo(left, bottom)
        lineTo(player.x, bottom - 15f)
        lineTo(right, bottom)
        close()
    }
    drawPath(shipPath, color = Color.White)
}

private fun DrawScope.drawEnemies(session: GameSession) {
    session.enemies.forEach { enemy ->
        drawRect(
            color = Color.Red,
            topLeft = Offset(
                enemy.x - GameConfig.ENEMY_WIDTH / 2,
                enemy.y - GameConfig.ENEMY_HEIGHT / 2
            ),
            size = Size(GameConfig.ENEMY_WIDTH, GameConfig.ENEMY_HEIGHT)
        )
    }
}

private fun DrawScope.drawBullets(session: GameSession) {
    session.bullets.forEach { bullet ->
        drawRect(
            color = Color.Yellow,
            topLeft = Offset(
                bullet.x - GameConfig.BULLET_WIDTH / 2,
                bullet.y - 15f
            ),
            size = Size(GameConfig.BULLET_WIDTH, GameConfig.BULLET_HEIGHT)
        )
    }
}