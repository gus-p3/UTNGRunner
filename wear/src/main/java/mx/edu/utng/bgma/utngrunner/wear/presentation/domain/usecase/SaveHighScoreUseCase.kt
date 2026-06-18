package mx.edu.utng.bgma.utngrunner.wear.presentation.domain.usecase

import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.repository.ScoreRepository

class SaveHighScoreUseCase(private val repository: ScoreRepository) {
    suspend operator fun invoke(score: Int) {
        val current = repository.getHighScore()
        if (score > current) repository.saveHighScore(score)
    }
}
