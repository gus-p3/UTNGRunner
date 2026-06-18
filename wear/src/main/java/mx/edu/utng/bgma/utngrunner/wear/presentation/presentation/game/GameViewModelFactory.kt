package mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game

import android.content.Context
import androidx.health.services.client.HealthServices
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import mx.edu.utng.bgma.utngrunner.wear.presentation.data.datasource.PreferencesDataSource
import mx.edu.utng.bgma.utngrunner.wear.presentation.data.health.HeartRateDataSource
import mx.edu.utng.bgma.utngrunner.wear.presentation.data.repository.ScoreRepositoryImpl
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.usecase.GetHighScoreUseCase
import mx.edu.utng.bgma.utngrunner.wear.presentation.domain.usecase.SaveHighScoreUseCase

/**
 * GameViewModelFactory: inyección de dependencias manual (sin Hilt).
 * Construye el grafo de dependencias explícitamente.
 */
class GameViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Grafo de dependencias completo
        val healthClient  = HealthServices.getClient(context)
        val heartRateDs   = HeartRateDataSource(healthClient)
        val prefsDs       = PreferencesDataSource(context)
        val repository    = ScoreRepositoryImpl(prefsDs)
        return GameViewModel(
            getHighScore    = GetHighScoreUseCase(repository),
            saveHighScore   = SaveHighScoreUseCase(repository),
            heartRateSource = heartRateDs
        ) as T
    }
}
