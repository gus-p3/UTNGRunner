package mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Coin
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GamePhase
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GameState
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Obstacle
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.ObstacleType
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Player
import kotlin.math.sin

/**
 * GameRenderer: SOLO dibuja. No toca la lógica de juego.
 * Responsabilidad única: transformar GameState en píxeles en pantalla.
 * Usa DrawScope de Compose (API correcta para Canvas composable).
 */
object GameRenderer {

    fun DrawScope.draw(state: GameState, frame: Long) {
        drawBackground(frame)
        drawStars(frame)
        drawGround()
        if (!state.coins.isEmpty()) drawCoins(state.coins, frame)
        drawObstacles(state.obstacles)
        drawPlayer(state.player, frame)
        drawHUD(state, frame)
        if (state.phase == GamePhase.PLAYING) drawSpeedLines(state.gameSpeed, frame)
    }

    /** Fondo degradado: cielo nocturno azul-índigo */
    private fun DrawScope.drawBackground(frame: Long) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF050D2A), Color(0xFF0D1B4A), Color(0xFF1A237E)),
                startY = 0f,
                endY = size.height
            ),
            size = size
        )
    }

    /** Estrellas animadas */
    private fun DrawScope.drawStars(frame: Long) {
        val starPositions = listOf(
            Offset(30f, 25f), Offset(80f, 15f), Offset(130f, 35f),
            Offset(175f, 20f), Offset(210f, 30f), Offset(50f, 45f),
            Offset(160f, 10f), Offset(95f, 50f), Offset(220f, 50f)
        )
        starPositions.forEachIndexed { i, pos ->
            val twinkle = (sin(frame * 0.05f + i * 1.3f) + 1f) / 2f
            val alpha = 0.4f + twinkle * 0.6f
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = if (i % 3 == 0) 1.5f else 1f,
                center = pos
            )
        }
    }

    /** Suelo con efecto degradado y línea brillante */
    private fun DrawScope.drawGround() {
        val groundY = Player.FLOOR_Y + 18f
        // Superficie del suelo
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1B5E20), Color(0xFF0A2E0D)),
                startY = groundY,
                endY = size.height
            ),
            topLeft = Offset(0f, groundY),
            size = Size(size.width, size.height - groundY)
        )
        // Línea brillante del suelo
        drawLine(
            color = Color(0xFF4CAF50),
            start = Offset(0f, groundY),
            end = Offset(size.width, groundY),
            strokeWidth = 2f
        )
    }

    /** Obstáculos con colores según tipo */
    private fun DrawScope.drawObstacles(obstacles: List<Obstacle>) {
        obstacles.forEach { obs ->
            if (obs.x < -50f) return@forEach
            val groundY = Player.FLOOR_Y + 18f
            val obsTop = groundY - obs.height
            val (bodyColor, accentColor, labelColor) = when (obs.type) {
                ObstacleType.TAREA  -> Triple(Color(0xFFD32F2F), Color(0xFFEF9A9A), Color.White)
                ObstacleType.EXAMEN -> Triple(Color(0xFF7B1FA2), Color(0xFFCE93D8), Color.White)
                ObstacleType.BUG    -> Triple(Color(0xFF1565C0), Color(0xFF90CAF9), Color.White)
                ObstacleType.REPO   -> Triple(Color(0xFF00695C), Color(0xFF80CBC4), Color.White)
            }
            // Cuerpo principal del obstáculo con esquinas redondeadas
            drawRoundRect(
                color = bodyColor,
                topLeft = Offset(obs.x, obsTop),
                size = Size(obs.width.toFloat(), obs.height.toFloat()),
                cornerRadius = CornerRadius(4f, 4f)
            )
            // Borde/acento superior
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(obs.x, obsTop),
                size = Size(obs.width.toFloat(), 5f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }

    /** Monedas animadas con efecto de flotación */
    private fun DrawScope.drawCoins(coins: List<Coin>, frame: Long) {
        coins.forEach { coin ->
            if (coin.collected) return@forEach
            val floatY = coin.y + sin(frame * 0.1f + coin.phase) * 4f
            // Halo exterior
            drawCircle(
                color = Color(0xFFF9A825).copy(alpha = 0.3f),
                radius = 10f,
                center = Offset(coin.x, floatY)
            )
            // Moneda principal
            drawCircle(
                color = Color(0xFFFDD835),
                radius = 7f,
                center = Offset(coin.x, floatY)
            )
            // Brillo interior
            drawCircle(
                color = Color(0xFFFFF9C4),
                radius = 3f,
                center = Offset(coin.x - 2f, floatY - 2f)
            )
        }
    }

    /** Personaje del ingeniero UTNG con animación */
    private fun DrawScope.drawPlayer(player: Player, frame: Long) {
        val alpha = if (player.isInvincible && (frame / 4) % 2 == 0L) 0.35f else 1f
        val x = player.x
        val y = player.y

        // Animación de piernas al correr
        val legSwing = if (player.isJumping || player.isSliding) 0f
                       else sin(frame * 0.35f) * 6f

        if (player.isSliding) {
            drawSliding(x, y, alpha)
        } else {
            drawRunning(x, y, alpha, legSwing, player.isJumping, frame)
        }
    }

    private fun DrawScope.drawRunning(
        x: Float, y: Float, alpha: Float, legSwing: Float, isJumping: Boolean, frame: Long
    ) {
        // Sombra
        drawOval(
            color = Color.Black.copy(alpha = 0.3f * alpha),
            topLeft = Offset(x - 10f, Player.FLOOR_Y + 14f),
            size = Size(26f, 6f)
        )
        // Piernas
        val legColor = Color(0xFF1565C0).copy(alpha = alpha)
        drawRect(
            color = legColor,
            topLeft = Offset(x - 2f, y + 8f),
            size = Size(5f, 12f + legSwing.coerceAtLeast(0f))
        )
        drawRect(
            color = legColor,
            topLeft = Offset(x + 6f, y + 8f),
            size = Size(5f, 12f + (-legSwing).coerceAtLeast(0f))
        )
        // Cuerpo (overol naranja UTNG)
        drawRoundRect(
            color = Color(0xFFE65100).copy(alpha = alpha),
            topLeft = Offset(x - 6f, y - 12f),
            size = Size(20f, 22f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Logo UTNG en el cuerpo
        drawRect(
            color = Color(0xFFFFF9C4).copy(alpha = alpha * 0.8f),
            topLeft = Offset(x - 1f, y - 7f),
            size = Size(10f, 2f)
        )
        // Cabeza
        drawCircle(
            color = Color(0xFFFFCC80).copy(alpha = alpha),
            radius = 8f,
            center = Offset(x + 4f, y - 20f)
        )
        // Casco UTNG (azul marino)
        drawRoundRect(
            color = Color(0xFF0D47A1).copy(alpha = alpha),
            topLeft = Offset(x - 5f, y - 30f),
            size = Size(18f, 12f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Brillo del casco
        drawRoundRect(
            color = Color(0xFF42A5F5).copy(alpha = alpha * 0.6f),
            topLeft = Offset(x - 3f, y - 29f),
            size = Size(8f, 3f),
            cornerRadius = CornerRadius(2f, 2f)
        )
        // Brazos
        val armSwing = if (isJumping) -4f else sin(frame * 0.35f + Math.PI.toFloat()) * 5f
        drawRect(
            color = Color(0xFFE65100).copy(alpha = alpha),
            topLeft = Offset(x - 10f, y - 10f + armSwing),
            size = Size(5f, 12f)
        )
        drawRect(
            color = Color(0xFFE65100).copy(alpha = alpha),
            topLeft = Offset(x + 13f, y - 10f - armSwing),
            size = Size(5f, 12f)
        )
    }

    private fun DrawScope.drawSliding(x: Float, y: Float, alpha: Float) {
        // En deslizamiento el personaje queda agachado
        drawRoundRect(
            color = Color(0xFFE65100).copy(alpha = alpha),
            topLeft = Offset(x - 6f, y - 6f),
            size = Size(26f, 10f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawCircle(
            color = Color(0xFFFFCC80).copy(alpha = alpha),
            radius = 7f,
            center = Offset(x + 14f, y - 7f)
        )
        drawRoundRect(
            color = Color(0xFF0D47A1).copy(alpha = alpha),
            topLeft = Offset(x + 8f, y - 13f),
            size = Size(14f, 8f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }

    /** HUD: puntuación, vidas, nivel, frecuencia cardíaca */
    private fun DrawScope.drawHUD(state: GameState, frame: Long) {
        val cx = size.width / 2f

        // Puntuación centrada en la parte superior
        drawScore(state.score, cx)

        // Vidas (corazones) – lado izquierdo superior
        drawLives(state.lives)

        // Nivel – lado derecho superior
        drawLevel(state.level)

        // FC en parte inferior si se está jugando
        if (state.phase == GamePhase.PLAYING || state.phase == GamePhase.PAUSED) {
            drawHeartRate(state.heartRate)
        }
    }

    private fun DrawScope.drawScore(score: Int, cx: Float) {
        // Fondo semitransparente para score
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(cx - 32f, 4f),
            size = Size(64f, 18f),
            cornerRadius = CornerRadius(9f, 9f)
        )
    }

    private fun DrawScope.drawLives(lives: Int) {
        repeat(lives.coerceAtMost(3)) { i ->
            val cx = 14f + i * 16f
            val cy = 16f
            val path = Path().apply {
                moveTo(cx, cy + 4f)
                cubicTo(cx - 7f, cy - 3f, cx - 10f, cy + 2f, cx, cy + 9f)
                cubicTo(cx + 10f, cy + 2f, cx + 7f, cy - 3f, cx, cy + 4f)
            }
            drawPath(path = path, color = Color(0xFFE53935))
        }
    }

    private fun DrawScope.drawLevel(level: Int) {
        drawRoundRect(
            color = Color(0xFF1565C0).copy(alpha = 0.7f),
            topLeft = Offset(size.width - 28f, 6f),
            size = Size(24f, 14f),
            cornerRadius = CornerRadius(7f, 7f)
        )
    }

    private fun DrawScope.drawHeartRate(bpm: Int) {
        // Indicador de FC en la parte inferior
        drawRoundRect(
            color = Color(0xFFB71C1C).copy(alpha = 0.6f),
            topLeft = Offset(size.width / 2f - 20f, size.height - 22f),
            size = Size(40f, 16f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }

    /** Líneas de velocidad para efecto de movimiento rápido */
    private fun DrawScope.drawSpeedLines(speed: Float, frame: Long) {
        if (speed < 4.5f) return
        val lineColor = Color.White.copy(alpha = ((speed - 4.5f) / 4f).coerceAtMost(0.15f))
        val offset = (frame * speed * 2f) % size.width
        listOf(20f, 45f, 65f, 90f, 120f).forEach { y ->
            val x1 = size.width - offset
            drawLine(
                color = lineColor,
                start = Offset(x1 % size.width, y),
                end = Offset((x1 + 30f) % size.width, y),
                strokeWidth = 1f
            )
        }
    }
}
