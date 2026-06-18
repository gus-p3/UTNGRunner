package mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game

import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GamePhase
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GameState
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Obstacle
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.ObstacleType
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests unitarios del GameEngine.
 * No requieren emulador porque el dominio es Kotlin puro.
 */
class GameEngineTest {

    @Test
    fun `player falls due to gravity when jumping`() {
        val state = GameState(
            phase  = GamePhase.PLAYING,
            player = Player(y = 100f, velocityY = 0f, isJumping = true)
        )
        val next = GameEngine.update(state, frame = 0)
        assertTrue("El jugador debe caer por gravedad", next.player.y > 100f)
    }

    @Test
    fun `score increases every frame`() {
        val state = GameState(phase = GamePhase.PLAYING, score = 0)
        val next = GameEngine.update(state, frame = 0)
        assertTrue("El puntaje debe aumentar cada frame", next.score > 0)
    }

    @Test
    fun `level increases at score 300`() {
        val state = GameState(phase = GamePhase.PLAYING, score = 299)
        val next  = GameEngine.update(state, frame = 0)
        assertEquals("Nivel debe ser 2 al llegar a 300", 2, next.level)
    }

    @Test
    fun `lives decrease on obstacle collision`() {
        val playerX = Player().x
        // Obstáculo centrado en el jugador
        val obstacle = Obstacle(
            x      = playerX - 5f,
            width  = 20,
            height = 45, // Alto suficiente para colisionar al nivel del suelo
            type   = ObstacleType.TAREA
        )
        val state = GameState(
            phase     = GamePhase.PLAYING,
            player    = Player(y = Player.FLOOR_Y, isInvincible = false, invincibleFrames = 0),
            obstacles = listOf(obstacle),
            lives     = 3
        )
        val next = GameEngine.update(state, frame = 0)
        assertTrue("Las vidas deben reducirse al colisionar", next.lives < 3)
    }

    @Test
    fun `game over when lives reach zero`() {
        val state = GameState(phase = GamePhase.PLAYING, lives = 0)
        val next  = GameEngine.update(state, frame = 0)
        assertEquals("Fase debe ser DEAD con 0 vidas", GamePhase.DEAD, next.phase)
    }

    @Test
    fun `player lands on floor correctly`() {
        val state = GameState(
            phase  = GamePhase.PLAYING,
            player = Player(y = Player.FLOOR_Y - 1f, velocityY = 5f, isJumping = true)
        )
        val next = GameEngine.update(state, frame = 0)
        assertEquals("Jugador debe aterrizar en FLOOR_Y", Player.FLOOR_Y, next.player.y, 0.01f)
        assertTrue("isJumping debe ser false al aterrizar", !next.player.isJumping)
    }

    @Test
    fun `engine does not update when paused`() {
        val state = GameState(phase = GamePhase.PAUSED, score = 42)
        val next  = GameEngine.update(state, frame = 0)
        assertEquals("Score no debe cambiar en PAUSED", 42, next.score)
    }

    @Test
    fun `engine does not update when idle`() {
        val state = GameState(phase = GamePhase.IDLE, score = 10)
        val next  = GameEngine.update(state, frame = 0)
        assertEquals("Score no debe cambiar en IDLE", 10, next.score)
    }

    @Test
    fun `invincible player is not damaged by obstacles`() {
        val playerX = Player().x
        val obstacle = Obstacle(
            x = playerX - 5f, width = 20, height = 45, type = ObstacleType.EXAMEN
        )
        val state = GameState(
            phase     = GamePhase.PLAYING,
            player    = Player(y = Player.FLOOR_Y, isInvincible = true, invincibleFrames = 50),
            obstacles = listOf(obstacle),
            lives     = 3
        )
        val next = GameEngine.update(state, frame = 0)
        assertEquals("Jugador invencible no debe perder vidas", 3, next.lives)
    }

    @Test
    fun `level caps at 5`() {
        val state = GameState(phase = GamePhase.PLAYING, score = 10000)
        val next  = GameEngine.update(state, frame = 0)
        assertTrue("El nivel máximo es 5", next.level <= 5)
    }
}
