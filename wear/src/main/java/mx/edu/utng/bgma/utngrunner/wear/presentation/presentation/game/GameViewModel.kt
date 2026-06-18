package mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.edu.utng.bgma.utngrunner.wear.presentation.data.health.HeartRateDataSource
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GamePhase
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.GameState
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model.Player
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.usecase.GetHighScoreUseCase
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.usecase.SaveHighScoreUseCase

/** Tipos de eventos hápticos que el juego puede emitir */
enum class HapticType { JUMP, HIT, COIN, GAME_OVER }

/**
 * GameViewModel: conecta el motor de juego con la UI mediante StateFlow.
 * - No contiene lógica de dibujado.
 * - Expone estado de solo lectura a la UI.
 */
class GameViewModel(
    private val getHighScore: GetHighScoreUseCase,
    private val saveHighScore: SaveHighScoreUseCase,
    private val heartRateSource: HeartRateDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val _hapticEvents = Channel<HapticType>(Channel.BUFFERED)
    val hapticEvents = _hapticEvents.receiveAsFlow()

    private var gameFrame = 0L
    private var gameJob: Job? = null
    private var previousLives = 3

    init {
        loadHighScore()
        observeHeartRate()
    }

    fun startGame() {
        gameJob?.cancel()
        previousLives = 3
        _state.value = GameState(
            phase     = GamePhase.PLAYING,
            highScore = _state.value.highScore
        )
        gameFrame = 0L
        gameJob = viewModelScope.launch {
            while (_state.value.phase == GamePhase.PLAYING) {
                delay(16L) // ~60 fps
                val prev = _state.value
                _state.update { GameEngine.update(it, gameFrame++) }
                val curr = _state.value

                // Emitir háptico si perdió una vida
                if (curr.lives < prev.lives) {
                    _hapticEvents.trySend(
                        if (curr.phase == GamePhase.DEAD) HapticType.GAME_OVER
                        else HapticType.HIT
                    )
                }
            }
            // Guardar highscore al terminar
            if (_state.value.phase == GamePhase.DEAD) {
                saveHighScore(_state.value.score)
                _hapticEvents.trySend(HapticType.GAME_OVER)
                // Actualizar el highScore en pantalla
                val saved = getHighScore()
                _state.update { it.copy(highScore = saved) }
            }
        }
    }

    fun onJump() {
        val s = _state.value
        when (s.phase) {
            GamePhase.IDLE, GamePhase.DEAD -> startGame()
            GamePhase.PLAYING -> {
                // Solo saltar si está en el suelo
                if (!s.player.isJumping && s.player.y >= Player.FLOOR_Y - 5f) {
                    _state.update {
                        it.copy(
                            player = it.player.copy(
                                velocityY = Player.JUMP_VELOCITY,
                                isJumping = true
                            )
                        )
                    }
                    _hapticEvents.trySend(HapticType.JUMP)
                }
            }
            GamePhase.PAUSED -> resumeGame()
        }
    }

    fun onSlide() {
        val s = _state.value
        if (s.phase != GamePhase.PLAYING || s.player.isJumping) return
        _state.update {
            it.copy(
                player = it.player.copy(slideFrames = Player.SLIDE_DURATION)
            )
        }
    }

    fun pauseGame() {
        if (_state.value.phase == GamePhase.PLAYING) {
            gameJob?.cancel()
            _state.update { it.copy(phase = GamePhase.PAUSED) }
        }
    }

    private fun resumeGame() {
        if (_state.value.phase != GamePhase.PAUSED) return
        _state.update { it.copy(phase = GamePhase.PLAYING) }
        gameJob = viewModelScope.launch {
            while (_state.value.phase == GamePhase.PLAYING) {
                delay(16L)
                _state.update { GameEngine.update(it, gameFrame++) }
            }
        }
    }

    private fun loadHighScore() {
        viewModelScope.launch {
            val hs = getHighScore()
            _state.update { it.copy(highScore = hs) }
        }
    }

    private fun observeHeartRate() {
        heartRateSource.startMonitoring()
        viewModelScope.launch {
            heartRateSource.heartRate.collect { bpm ->
                _state.update { it.copy(heartRate = bpm) }
            }
        }
    }

    override fun onCleared() {
        gameJob?.cancel()
        heartRateSource.stopMonitoring()
    }
}
