# HU-01. Reestructuracion de la arquitectura

## T01. Analisis de GameScreen.kt (antes de la refactorizacion)

El archivo original concentraba seis responsabilidades en una sola funcion composable.

| Responsabilidad | Donde estaba | Destino |
|---|---|---|
| Estado de la partida (puntos, vidas, listas, posicion) | Variables `remember` al inicio | `game/GameSession.kt` |
| Constantes (tamanos, velocidades, distancias de colision) | Numeros sueltos en todo el archivo | `game/GameConfig.kt` |
| Reglas (colisiones, creacion de enemigos) | Dentro de los `LaunchedEffect` | `game/GameRules.kt` |
| Actualizacion periodica (proyectiles, enemigos, colisiones) | Cuatro `LaunchedEffect` | `engine/GameEngine.kt` |
| Entrada del jugador (arrastre y disparo) | `pointerInput` y boton FIRE | `controller/PlayerController.kt` |
| Dibujo y componentes visuales | `Canvas`, `Text`, `Button` | `ui/render`, `ui/components`, `ui/GameScreen.kt` |

## T02 a T07. Estructura de paquetes

```
com.example.game3315298
  MainActivity.kt
  model/        Player, Enemy, Bullet (solo datos)
  game/         GameConfig, GameSession, GameRules (estado y reglas)
  controller/   PlayerController (acciones del jugador)
  engine/       GameEngine (actualizacion del estado)
  ui/           GameScreen
    components/ GameHud, GameControls
    render/     GameRenderer (dibujo en Canvas)
    theme/      Color, Type, Theme
```

## T10. Responsabilidad de cada componente

| Componente | Responsabilidad | No debe hacer |
|---|---|---|
| model | Representar datos de los objetos del juego | Contener reglas |
| GameConfig | Centralizar constantes | Tener estado |
| GameSession | Guardar el estado de la partida y reiniciarlo | Dibujar o decidir colisiones |
| GameRules | Funciones puras de colision y creacion de enemigos | Modificar el estado |
| GameEngine | Avanzar el estado un paso | Conocer Compose |
| PlayerController | Convertir acciones del jugador en cambios de estado | Dibujar |
| GameRenderer | Dibujar el estado actual | Modificar el estado |
| GameScreen | Conectar las piezas anteriores | Contener reglas del juego |

## Cambios de comportamiento respecto al original

1. Se elimino el bloque de movimiento vertical de enemigos que asignaba `y` a `x`
   (`enemy.copy(x = enemy.y + dropDistance)`) y usaba `enemyDirection *= 1f`.
   Los enemigos ahora descienden en linea recta a 3 px por tick, que era el
   comportamiento visible cuando el error no se activaba.
2. Las vidas se muestran como `x 3` en lugar del simbolo de calavera.
3. Los botones FIRE y el arrastre solo actuan con la partida en curso.