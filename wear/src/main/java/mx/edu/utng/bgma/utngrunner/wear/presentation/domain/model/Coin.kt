package mx.edu.utng.bgma.utngrunner.wear.presentation.domain.model

data class Coin(
    val x: Float,
    val y: Float,
    val phase: Float = 0f,
    val collected: Boolean = false
)
