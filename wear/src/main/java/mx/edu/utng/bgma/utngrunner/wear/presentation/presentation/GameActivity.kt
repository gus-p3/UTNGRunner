package mx.edu.utng.bgma.utngrunner.wear.presentation.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game.GameScreen
import mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game.GameViewModel
import mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game.GameViewModelFactory
import mx.edu.utng.bgma.utngrunner.wear.presentation.theme.UTNGRunnerTheme

/**
 * GameActivity: punto de entrada del juego.
 * Construye el ViewModel con DI manual y lanza GameScreen.
 */
class GameActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            UTNGRunnerTheme {
                val viewModel: GameViewModel = viewModel(
                    factory = GameViewModelFactory(applicationContext)
                )
                GameScreen(viewModel = viewModel)
            }
        }
    }
}
