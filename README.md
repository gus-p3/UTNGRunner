# 🎮 UTNG Runner

> **Endless runner nativo para Wear OS** — El ingeniero de la UTNG corre por el campus esquivando obstáculos y recogiendo créditos académicos.

<div align="center">

![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Wear OS](https://img.shields.io/badge/Wear%20OS-3.0+-4285F4?style=for-the-badge&logo=wear-os&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-1.6-4285F4?style=for-the-badge&logo=jetpack-compose&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-30-green?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

**Alumno:** Brandon Gustavo Mendoza Amaro | **Grupo:** GIDS6092  
**Materia:** Desarrollo para Dispositivos Inteligentes · UTNG 2025

</div>

---

## 🕹️ Descripción del Juego

**UTNG Runner** es un juego *endless runner* que corre **nativamente** en la pantalla circular del reloj inteligente. El personaje (un ingeniero de la UTNG con overol naranja y casco azul marino) corre automáticamente por el campus esquivando obstáculos académicos y recogiendo monedas de créditos.

### Mecánicas de juego

| Acción | Control |
|---|---|
| **Iniciar / Saltar** | Toca la pantalla |
| **Saltar** | Gira la corona del reloj ↑ |
| **Deslizarse** | Gira la corona del reloj ↓ |
| **Reiniciar** | Toca en la pantalla de Game Over |

### Obstáculos

| Obstáculo | Color | Altura | Descripción |
|---|---|---|---|
| 📋 **TAREA** | Rojo | 35px | Trabajo sin entregar |
| 📝 **EXAMEN** | Morado | 50px | El más alto — agáchate |
| 🐛 **BUG** | Azul | 22px | Error en el código |
| 📦 **REPO** | Verde azulado | 18px | Commit olvidado |

### Sistema de puntuación

- **+1 punto** por frame sobrevivido
- **+5 puntos** por moneda de crédito recogida
- El **mejor puntaje** se guarda localmente con DataStore
- La **frecuencia cardíaca** real se muestra en el HUD (requiere permiso `BODY_SENSORS`)

### Niveles de dificultad

| Nivel | Puntos requeridos | Velocidad |
|---|---|---|
| 1 | 0 | 3.6 px/frame |
| 2 | 300 | 4.2 px/frame |
| 3 | 600 | 4.8 px/frame |
| 4 | 900 | 5.4 px/frame |
| 5 (máx) | 1200+ | 6.0 px/frame |

---

## 🏗️ Arquitectura

El proyecto sigue **Clean Architecture** con tres capas bien delimitadas y flujo de datos unidireccional (UDF).

```
UTNGRunner/
└── wear/src/main/java/mx/edu/utng/bgma/utngrunner/wear/presentation/
    ├── domain/                  ← Kotlin puro, sin Android
    │   ├── model/
    │   │   ├── GameState.kt     ← Estado inmutable del juego
    │   │   ├── Player.kt        ← Entidad jugador con física
    │   │   ├── Obstacle.kt      ← Entidad obstáculo + enum ObstacleType
    │   │   └── Coin.kt          ← Entidad moneda animada
    │   ├── usecase/
    │   │   ├── GetHighScoreUseCase.kt
    │   │   └── SaveHighScoreUseCase.kt
    │   └── repository/
    │       └── ScoreRepository.kt   ← Interfaz (inversión de dependencias)
    │
    ├── data/                    ← Conoce Android SDK
    │   ├── datasource/
    │   │   └── PreferencesDataSource.kt   ← DataStore Preferences
    │   ├── health/
    │   │   └── HeartRateDataSource.kt     ← Health Services API
    │   └── repository/
    │       └── ScoreRepositoryImpl.kt     ← Implementa interfaz de dominio
    │
    └── presentation/            ← Composables + ViewModel
        ├── game/
        │   ├── GameEngine.kt    ← Función pura: GameState → GameState
        │   ├── GameRenderer.kt  ← DrawScope: solo dibuja, SRP
        │   ├── GameViewModel.kt ← StateFlow + loop 60fps + haptics
        │   ├── GameScreen.kt    ← Composable principal + rotary input
        │   └── GameViewModelFactory.kt  ← DI manual
        ├── menu/
        │   └── MenuScreen.kt
        └── theme/
            └── Theme.kt
```

### Reglas de arquitectura limpia

- ✅ `domain/` **NO** importa nada de `android.*`
- ✅ `GameEngine` es una **función pura** — dado el mismo `GameState` siempre retorna el mismo resultado
- ✅ `GameState` es **inmutable** (`data class` con `.copy()`)
- ✅ `GameRenderer` tiene **única responsabilidad**: dibujar
- ✅ `StateFlow` expuesto como `val` — la UI no modifica el estado directamente
- ✅ La interfaz `ScoreRepository` vive en `domain`, la implementación en `data`

---

## 🛠️ Stack Tecnológico

| Componente | Tecnología |
|---|---|
| Lenguaje | Kotlin 1.9+ |
| UI Framework | Compose for Wear OS (`androidx.wear.compose`) |
| Arquitectura | MVVM + Clean Architecture (3 capas) |
| Motor de juego | Canvas + Coroutines (loop a 60 fps) |
| Estado | `StateFlow` + `rememberStateOf` |
| Persistencia | DataStore Preferences (best score) |
| Sensor de FC | Health Services API (`PassiveMonitoringClient`) |
| Haptics | `LocalHapticFeedback` (Compose) |
| Testing | JUnit 4 + sin emulador (dominio puro) |
| Build | Gradle KTS · `minSdk 30` (Wear OS 3.0) |

---

## 🚀 Configuración y Ejecución

### Requisitos

- **Android Studio** Hedgehog o superior
- **Wear OS Emulator** o reloj físico con Wear OS 3.0+ (API 30+)
- **JDK**: se usa el JBR de Android Studio (configurado en `gradle.properties`)

### Clonar y ejecutar

```bash
git clone https://github.com/[usuario]/UTNGRunner.git
cd UTNGRunner

# Compilar módulo wear
./gradlew :wear:assembleDebug

# Instalar en dispositivo/emulador conectado
./gradlew :wear:installDebug

# Ejecutar tests unitarios (sin emulador)
./gradlew :wear:test
```

### Permisos requeridos

```xml
<uses-permission android:name="android.permission.VIBRATE" />
<uses-permission android:name="android.permission.BODY_SENSORS" />
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />
```

> **Nota:** Los permisos de sensor cardíaco se solicitan en runtime en Wear OS 3+. Si el reloj no tiene sensor de FC, el juego funciona igualmente mostrando 72 bpm como valor por defecto.

---

## 🧪 Tests Unitarios

Los tests cubren el `GameEngine` (función pura) y no requieren emulador:

```bash
./gradlew :wear:test
```

| Test | Verifica |
|---|---|
| `player falls due to gravity` | La física de caída funciona |
| `score increases every frame` | El puntaje aumenta cada frame |
| `level increases at score 300` | El nivel sube correctamente |
| `lives decrease on obstacle collision` | AABB collision detection |
| `game over when lives reach zero` | Transición a fase DEAD |
| `player lands on floor correctly` | Aterrizaje en `FLOOR_Y` |
| `engine does not update when paused` | Estado PAUSED inmutable |
| `engine does not update when idle` | Estado IDLE inmutable |
| `invincible player is not damaged` | Frames de invencibilidad |
| `level caps at 5` | Nivel máximo = 5 |

---

## ✅ Checklist de Calidad

| # | Criterio | Estado |
|---|---|---|
| 1 | La capa `domain/` NO importa nada de `android.*` | ✅ |
| 2 | `GameEngine` es función pura — mismo input = mismo output | ✅ |
| 3 | `GameState` es inmutable (`data class` con `copy`) | ✅ |
| 4 | `GameRenderer` tiene única responsabilidad: dibujar | ✅ |
| 5 | `GameViewModel` no contiene código de dibujo ni Canvas | ✅ |
| 6 | `StateFlow` expuesto como `val` (no `MutableStateFlow`) | ✅ |
| 7 | Tests unitarios del `GameEngine` pasan sin emulador | ✅ |
| 8 | Rotary Input funcional: corona del reloj hace saltar | ✅ |
| 9 | Health Services conectado: FC mostrada en HUD | ✅ |
| 10 | Haptic feedback al saltar y al recibir impacto | ✅ |
| 11 | Loop de juego a 60fps con `delay(16L)` | ✅ |
| 12 | README, tag `v1.0.0`, Conventional Commits | ✅ |

---

## 📐 Patrones y Buenas Prácticas

- **Inmutabilidad de estado** — `GameState` nunca se muta, solo se reemplaza con `.copy()`
- **SRP por clase** — `GameEngine` solo procesa lógica, `GameRenderer` solo dibuja
- **Función pura** — `GameEngine.update(state, frame)` sin efectos secundarios
- **UDF (Unidirectional Data Flow)** — Estado fluye ViewModel → UI, eventos fluyen UI → ViewModel
- **Inversión de dependencias** — La interfaz `ScoreRepository` vive en `domain`, la implementación `ScoreRepositoryImpl` en `data`
- **DI manual** — `GameViewModelFactory` construye el grafo de dependencias explícitamente sin Hilt

---

## 📄 Licencia

```
MIT License — Brandon Gustavo Mendoza Amaro · UTNG 2025
```
