package mx.edu.utng.bgma.utngrunner.wear.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game.GameScreen
import mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game.GameViewModel
import mx.edu.utng.bgma.utngrunner.wear.presentation.presentation.game.GameViewModelFactory
import mx.edu.utng.bgma.utngrunner.wear.presentation.theme.UTNGRunnerTheme

/**
 * MainActivity: actividad principal del reloj.
 * Lanza directamente el juego UTNG Runner.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setTheme(android.R.style.Theme_DeviceDefault)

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