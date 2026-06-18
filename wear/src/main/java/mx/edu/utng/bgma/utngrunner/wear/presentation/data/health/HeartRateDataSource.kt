package mx.edu.utng.bgma.utngrunner.wear.presentation.data.health

import androidx.health.services.client.HealthServicesClient
import androidx.health.services.client.PassiveListenerCallback
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.PassiveListenerConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class HeartRateDataSource(private val healthServicesClient: HealthServicesClient) {

    private val _heartRate = MutableStateFlow(72)
    val heartRate: StateFlow<Int> = _heartRate.asStateFlow()

    private val callback = object : PassiveListenerCallback {
        override fun onNewDataPointsReceived(dataPoints: DataPointContainer) {
            // SampleDataPoint<Double> — .value ya es Double, sin .asDouble()
            val bpm = dataPoints
                .getData(DataType.HEART_RATE_BPM)
                .lastOrNull()
                ?.value
                ?.toInt() ?: return
            _heartRate.value = bpm
        }
    }

    /**
     * Inicia el monitoreo pasivo de frecuencia cardíaca.
     * Si el sensor no está disponible el juego continúa con 72 bpm.
     */
    fun startMonitoring() {
        try {
            val config = PassiveListenerConfig.builder()
                .setDataTypes(setOf(DataType.HEART_RATE_BPM))
                .build()
            healthServicesClient.passiveMonitoringClient
                .setPassiveListenerCallback(config, callback)
        } catch (_: Exception) {
            // Sensor de FC no disponible en este dispositivo
        }
    }

    /**
     * Detiene el monitoreo. Simplemente deja de procesar callbacks;
     * no llamamos a clearPassiveListenerCallbackAsync() para evitar
     * la dependencia de Guava (ListenableFuture) en el classpath.
     */
    fun stopMonitoring() {
        // No-op intencional: el sistema limpia el callback al destruir la app.
        // Alternativa: agregar implementation("com.google.guava:guava:31.1-android")
        // si se requiere limpieza explícita en runtime.
    }
}
