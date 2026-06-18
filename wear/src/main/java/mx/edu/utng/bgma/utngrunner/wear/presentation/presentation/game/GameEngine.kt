package mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game

import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Coin
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GamePhase
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GameState
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Obstacle
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.ObstacleType
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Player

/**
 * GameEngine: FUNCIÓN PURA.
 * - No conoce Canvas, Composables ni Android.
 * - Recibe un GameState y retorna el siguiente GameState.
 * - Fácil de testear unitariamente.
 */
object GameEngine {

    fun update(state: GameState, frame: Long): GameState {
        if (state.phase != GamePhase.PLAYING) return state

        val updatedPlayer = updatePlayer(state.player)
        val newScore      = state.score + 1
        val newLevel      = calculateLevel(newScore)
        val newSpeed      = 3f + newLevel * 0.6f
        val updatedObs    = updateObstacles(state.obstacles, newSpeed, frame)
        val updatedCoins  = updateCoins(state.coins, newSpeed, frame)
        val afterCollision = checkCollisions(
            updatedPlayer, updatedObs, updatedCoins, state.lives
        )

        return state.copy(
            player    = afterCollision.player,
            score     = newScore + afterCollision.coinsCollected * 5,
            level     = newLevel,
            lives     = afterCollision.lives,
            gameSpeed = newSpeed,
            obstacles = afterCollision.obstacles,
            coins     = afterCollision.coins,
            phase     = if (afterCollision.lives <= 0) GamePhase.DEAD
                        else GamePhase.PLAYING
        )
    }

    private fun updatePlayer(p: Player): Player {
        val newVelY = p.velocityY + Player.GRAVITY
        val newY    = (p.y + newVelY).coerceAtMost(Player.FLOOR_Y)
        val landed  = newY >= Player.FLOOR_Y
        return p.copy(
            y                = newY,
            velocityY        = if (landed) 0f else newVelY,
            isJumping        = !landed && p.isJumping,
            isSliding        = p.slideFrames > 0,
            slideFrames      = (p.slideFrames - 1).coerceAtLeast(0),
            isInvincible     = p.invincibleFrames > 0,
            invincibleFrames = (p.invincibleFrames - 1).coerceAtLeast(0)
        )
    }

    private fun calculateLevel(score: Int): Int =
        (1 + score / 300).coerceAtMost(5)

    private fun updateObstacles(
        obstacles: List<Obstacle>, speed: Float, frame: Long
    ): List<Obstacle> {
        val moved = obstacles
            .map { it.copy(x = it.x - speed) }
            .filter { it.x > -60f }

        // Spawn cada ~90 frames con variabilidad
        return if (frame % 90 == 0L && Math.random() < 0.65) {
            val type = ObstacleType.values().random()
            moved + Obstacle(x = 250f, width = type.w, height = type.h, type = type)
        } else moved
    }

    private fun updateCoins(
        coins: List<Coin>, speed: Float, frame: Long
    ): List<Coin> {
        val moved = coins
            .map { it.copy(x = it.x - speed) }
            .filter { !it.collected && it.x > -20f }

        // Spawn de moneda cada ~120 frames
        return if (frame % 120 == 0L && Math.random() < 0.5) {
            val coinY = Player.FLOOR_Y - 20f - (Math.random() * 40f).toFloat()
            moved + Coin(x = 250f, y = coinY, phase = (Math.random() * Math.PI * 2).toFloat())
        } else moved
    }

    /** Detección AABB (Axis-Aligned Bounding Box) */
    private fun checkCollisions(
        player: Player,
        obstacles: List<Obstacle>,
        coins: List<Coin>,
        currentLives: Int
    ): CollisionResult {
        val groundY = Player.FLOOR_Y + 20f
        val cLeft   = player.x - 8f
        val cRight  = player.x + 16f
        val cTop    = player.y - (if (player.isSliding) 8f else 28f)
        val cBot    = player.y + 18f

        val hitObs = obstacles.filter { o ->
            !player.isInvincible &&
                cRight > o.x + 4f && cLeft < o.x + o.width - 4f &&
                cBot > groundY - o.height && cTop < groundY
        }

        val updatedCoins = coins.map { cn ->
            if (!cn.collected &&
                Math.hypot((player.x - cn.x).toDouble(), (player.y - cn.y).toDouble()) < 20.0
            ) cn.copy(collected = true) else cn
        }

        val newLives = (currentLives - hitObs.size).coerceAtLeast(0)

        return CollisionResult(
            player         = if (hitObs.isNotEmpty())
                player.copy(invincibleFrames = Player.INVINCIBLE_FRAMES) else player,
            lives          = newLives,
            obstacles      = obstacles.map { if (it in hitObs) it.copy(x = -999f) else it },
            coins          = updatedCoins,
            coinsCollected = updatedCoins.count { it.collected } - coins.count { it.collected }
        )
    }
}

data class CollisionResult(
    val player: Player,
    val lives: Int,
    val obstacles: List<Obstacle>,
    val coins: List<Coin>,
    val coinsCollected: Int = 0
)
