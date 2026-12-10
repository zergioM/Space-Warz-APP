package com.example.game3315298.engine

import com.example.game3315298.game.GameConfig
import com.example.game3315298.game.GameRules
import com.example.game3315298.game.GameSession
import com.example.game3315298.model.Bullet
import com.example.game3315298.model.Enemy

/**
 * Centraliza la actualizacion del estado del juego. Cada funcion avanza
 * una parte de la partida un paso; quien la llama decide cada cuanto tiempo.
 *
 * En HU-02 estas llamadas se unificaran en un unico ciclo de juego.
 */
class GameEngine(private val session: GameSession) {

    /** Avanza los proyectiles hacia arriba y elimina los que salen del escenario. */
    fun updateBullets() {
        session.bullets = session.bullets
            .map { it.copy(y = it.y - GameConfig.BULLET_SPEED) }
            .filter { it.y > 0f }
    }

    /** Hace descender a los enemigos. */
    fun updateEnemies() {
        if (session.screenWidth <= 0f || session.enemies.isEmpty()) return
        session.enemies = session.enemies.map {
            it.copy(y = it.y + GameConfig.ENEMY_SPEED)
        }
    }

    /** Agrega un enemigo nuevo mientras no se supere el maximo en pantalla. */
    fun spawnEnemy() {
        if (session.screenWidth <= 0f) return
        if (session.enemies.size <= GameConfig.MAX_ENEMIES_ON_SCREEN) {
            session.enemies = session.enemies + GameRules.createRandomEnemy(session.screenWidth)
        }
    }

    /** Resuelve todas las colisiones y el fin de la partida. */
    fun resolveCollisions() {
        resolveBulletsVsEnemies()
        resolveEnemiesVsPlayer()
        resolveEnemiesAtBottom()
        if (session.lives == 0) session.finish()
    }

    private fun resolveBulletsVsEnemies() {
        val hitBullets = mutableSetOf<Bullet>()
        val hitEnemies = mutableSetOf<Enemy>()
        session.bullets.forEach { bullet ->
            session.enemies.forEach { enemy ->
                if (GameRules.bulletHitsEnemy(bullet, enemy)) {
                    hitBullets.add(bullet)
                    hitEnemies.add(enemy)
                }
            }
        }
        if (hitBullets.isNotEmpty()) {
            session.bullets = session.bullets.filterNot { it in hitBullets }
            session.enemies = session.enemies.filterNot { it in hitEnemies }
            session.score += hitEnemies.size * GameConfig.POINTS_PER_ENEMY
        }
    }

    private fun resolveEnemiesVsPlayer() {
        val hitShip = session.enemies.filter { GameRules.enemyHitsPlayer(it, session.player) }
        if (hitShip.isNotEmpty()) {
            session.enemies = session.enemies.filterNot { it in hitShip }
            session.lives = (session.lives - hitShip.size).coerceAtLeast(0)
        }
    }

    private fun resolveEnemiesAtBottom() {
        val atBottom = session.enemies.filter {
            GameRules.enemyReachedBottom(it, session.screenHeight)
        }
        if (atBottom.isNotEmpty()) {
            session.enemies = session.enemies.filterNot { it in atBottom }
            session.lives = (session.lives - atBottom.size).coerceAtLeast(0)
        }
    }
}