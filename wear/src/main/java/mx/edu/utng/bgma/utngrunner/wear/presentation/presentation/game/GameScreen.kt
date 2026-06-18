package mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import kotlinx.coroutines.delay
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GamePhase
import mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game.GameRenderer.draw

@Composable
fun GameScreen(
    viewModel: GameViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    var frame by remember { mutableLongStateOf(0L) }
    val hapticFeedback = LocalHapticFeedback.current

    // Loop de renderizado a ~60fps
    LaunchedEffect(state.phase) {
        while (state.phase == GamePhase.PLAYING) {
            delay(16L)
            frame++
        }
    }

    // Consumir eventos hápticos del ViewModel
    LaunchedEffect(Unit) {
        viewModel.hapticEvents.collect { type ->
            when (type) {
                HapticType.JUMP      -> hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticType.HIT       -> hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                HapticType.COIN      -> hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticType.GAME_OVER -> hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                if (event.verticalScrollPixels < 0) viewModel.onJump()
                else viewModel.onSlide()
                true
            }
            // Usar clickable con indication = null para evitar crash con PlatformRipple
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { viewModel.onJump() }
    ) {
        // Canvas principal
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val capturedFrame = frame
                    val capturedState = state
                    onDrawBehind {
                        draw(capturedState, capturedFrame)
                    }
                }
        )

        // Puntuación centrada superior
        if (state.phase == GamePhase.PLAYING || state.phase == GamePhase.PAUSED) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "${state.score}",
                    modifier = Modifier.padding(top = 8.dp),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Nivel – esquina superior derecha
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopEnd
            ) {
                Text(
                    text = "Nv${state.level}",
                    modifier = Modifier.padding(top = 9.dp, end = 4.dp),
                    color = Color(0xFF90CAF9),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Frecuencia cardíaca – parte inferior
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Text(
                    text = "♥ ${state.heartRate} bpm",
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = Color(0xFFEF9A9A),
                    fontSize = 9.sp
                )
            }
        }

        // Overlays de estado
        when (state.phase) {
            GamePhase.IDLE   -> IdleOverlay(onStart = viewModel::onJump)
            GamePhase.DEAD   -> GameOverOverlay(
                score     = state.score,
                highScore = state.highScore,
                onRetry   = viewModel::onJump
            )
            GamePhase.PAUSED -> PausedOverlay(onResume = viewModel::onJump)
            else             -> Unit
        }
    }
}

@Composable
private fun IdleOverlay(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onStart
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "UTNG Runner",
                style = MaterialTheme.typography.title3,
                color = Color(0xFFF9A825),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Ingeniero en Fuga",
                color = Color(0xFF90CAF9),
                fontSize = 11.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "▶  Toca para comenzar",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "↻ Corona = saltar / deslizar",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 9.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun GameOverOverlay(
    score: Int,
    highScore: Int,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDD000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onRetry
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "¡GAME OVER!",
                style = MaterialTheme.typography.title3,
                color = Color(0xFFEF5350),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Puntos: $score",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (score >= highScore && score > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Nuevo record!",
                    color = Color(0xFFF9A825),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Record: $highScore",
                    color = Color(0xFF90CAF9),
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Toca para reintentar",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun PausedOverlay(onResume: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onResume
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "PAUSA",
                style = MaterialTheme.typography.title3,
                color = Color(0xFFF9A825),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Toca para continuar",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 10.sp
            )
        }
    }
}
