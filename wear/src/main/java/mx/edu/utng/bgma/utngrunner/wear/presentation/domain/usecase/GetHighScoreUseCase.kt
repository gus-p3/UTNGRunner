package mx.edu.utng.bgma.utngrunner.wear.presentation.domain.usecase

import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.repository.ScoreRepository

/** Caso de uso: encapsula UNA operación de negocio */
class GetHighScoreUseCase(private val repository: ScoreRepository) {
    suspend operator fun invoke(): Int = repository.getHighScore()
}
