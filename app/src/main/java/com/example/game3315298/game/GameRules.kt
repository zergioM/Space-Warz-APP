package com.example.game3315298.game

import com.example.game3315298.model.Bullet
import com.example.game3315298.model.Enemy
import com.example.game3315298.model.Player
import kotlin.math.abs
import kotlin.random.Random

/**
 * Reglas puras del juego: no dependen de Compose ni de la pantalla,
 * solo reciben datos y devuelven resultados. Esto las hace faciles de probar.
 */
object GameRules {

    /** Tres enemigos alineados en la parte superior del escenario. */
    fun createEnemyFormation(width: Float, height: Float): List<Enemy> = listOf(
        Enemy(width * 0.25f, height * 0.18f),
        Enemy(width * 0.50f, height * 0.18f),
        Enemy(width * 0.75f, height * 0.18f)
    )

    /** Enemigo nuevo en una posicion horizontal aleatoria, arriba del escenario. */
    fun createRandomEnemy(screenWidth: Float): Enemy {
        val randomX = Random.nextFloat() *
                (screenWidth - GameConfig.ENEMY_WIDTH) + GameConfig.ENEMY_WIDTH / 2f
        return Enemy(x = randomX, y = GameConfig.ENEMY_SPAWN_Y)
    }

    /**
     * Limites del escenario: devuelve la nave con su posicion corregida para que
     * quede completamente dentro de una pantalla del tamano indicado.
     */
    fun keepInBounds(player: Player, width: Float, height: Float): Player {
        val halfWidth = GameConfig.SHIP_WIDTH / 2f
        val halfHeight = GameConfig.SHIP_HEIGHT / 2f
        return player.copy(
            x = player.x.coerceIn(halfWidth, (width - halfWidth).coerceAtLeast(halfWidth)),
            y = player.y.coerceIn(halfHeight, (height - halfHeight).coerceAtLeast(halfHeight))
        )
    }

    fun bulletHitsEnemy(bullet: Bullet, enemy: Enemy): Boolean =
        abs(bullet.x - enemy.x) < GameConfig.BULLET_HIT_X &&
                abs(bullet.y - enemy.y) < GameConfig.BULLET_HIT_Y

    fun enemyHitsPlayer(enemy: Enemy, player: Player): Boolean =
        abs(enemy.x - player.x) < GameConfig.SHIP_HIT_X &&
                abs(enemy.y - player.y) < GameConfig.SHIP_HIT_Y

    fun enemyReachedBottom(enemy: Enemy, screenHeight: Float): Boolean =
        enemy.y + GameConfig.ENEMY_BOTTOM_LIMIT >= screenHeight
}