package com.example.game3315298.engine

import com.example.game3315298.game.GameConfig
import com.example.game3315298.game.GameRules
import com.example.game3315298.game.GameSession
import com.example.game3315298.model.Bullet
import com.example.game3315298.model.Enemy
import kotlinx.coroutines.delay

/**
 * Motor del juego. Tiene un unico ciclo (game loop) que actualiza todo el
 * estado de la partida de forma coordinada:
 *
 *   1. Espera un cuadro (FRAME_TIME_MS).
 *   2. Mide cuanto tiempo real paso desde el cuadro anterior (delta).
 *   3. Mueve proyectiles y enemigos segun ese tiempo.
 *   4. Genera enemigos nuevos si corresponde.
 *   5. Resuelve las colisiones.
 *
 * El motor solo modifica el estado (GameSession). Dibujar es trabajo del renderer.
 */
class GameEngine(private val session: GameSession) {

    private var spawnTimerMs = 0L

    /**
     * Ejecuta el ciclo mientras la partida este en curso (PLAYING). Es una
     * funcion de suspension: si la corrutina que la llama se cancela, el
     * ciclo termina en el siguiente delay sin dejar procesos activos.
     */
    suspend fun run() {
        spawnTimerMs = 0L
        var lastFrameNanos = System.nanoTime()
        while (session.isPlaying) {
            delay(GameConfig.FRAME_TIME_MS)
            val now = System.nanoTime()
            val deltaMs = ((now - lastFrameNanos) / 1_000_000L)
                .coerceIn(0L, GameConfig.MAX_DELTA_MS)
            lastFrameNanos = now
            update(deltaMs)
        }
    }

    /** Avanza la partida el tiempo indicado. No hace nada si no se esta jugando. */
    fun update(deltaMs: Long) {
        if (!session.isPlaying) return
        val deltaSeconds = deltaMs / 1000f
        updateBullets(deltaSeconds)
        updateEnemies(deltaSeconds)
        updateSpawner(deltaMs)
        resolveCollisions()
    }

    /** Avanza los proyectiles hacia arriba y elimina los que salen del escenario. */
    private fun updateBullets(deltaSeconds: Float) {
        session.bullets = session.bullets
            .map { it.copy(y = it.y - GameConfig.BULLET_SPEED * deltaSeconds) }
            .filter { it.y > 0f }
    }

    /** Hace descender a los enemigos. */
    private fun updateEnemies(deltaSeconds: Float) {
        if (session.screenWidth <= 0f || session.enemies.isEmpty()) return
        session.enemies = session.enemies.map {
            it.copy(y = it.y + GameConfig.ENEMY_SPEED * deltaSeconds)
        }
    }

    /** Cuenta el tiempo y agrega un enemigo cada ENEMY_SPAWN_INTERVAL_MS. */
    private fun updateSpawner(deltaMs: Long) {
        spawnTimerMs += deltaMs
        if (spawnTimerMs >= GameConfig.ENEMY_SPAWN_INTERVAL_MS) {
            spawnTimerMs = 0L
            spawnEnemy()
        }
    }

    /** Agrega un enemigo nuevo mientras no se supere el maximo en pantalla. */
    private fun spawnEnemy() {
        if (session.screenWidth <= 0f) return
        if (session.enemies.size <= GameConfig.MAX_ENEMIES_ON_SCREEN) {
            session.enemies = session.enemies + GameRules.createRandomEnemy(session.screenWidth)
        }
    }

    /** Resuelve todas las colisiones y el fin de la partida. */
    private fun resolveCollisions() {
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