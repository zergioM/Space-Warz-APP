# HU-03. Estados del videojuego

## Estados (T01, T02)

| Estado | Significado | Botones visibles |
|---|---|---|
| READY | Pantalla de inicio | START |
| PLAYING | Partida en curso | PAUSE y FIRE |
| PAUSED | Partida detenida temporalmente | RESUME |
| GAME_OVER | El jugador perdio todas las vidas | RESTART |
| VICTORY | El jugador completo el juego (se activa con los niveles de HU-07) | RESTART |

## Tabla de transiciones permitidas (T03, T04)

| Desde | Hacia | Evento |
|---|---|---|
| READY | PLAYING | El jugador pulsa START |
| PLAYING | PAUSED | El jugador pulsa PAUSE |
| PLAYING | GAME_OVER | Las vidas llegan a 0 |
| PLAYING | VICTORY | Se completa el juego |
| PAUSED | PLAYING | El jugador pulsa RESUME |
| GAME_OVER | PLAYING | El jugador pulsa RESTART (con reinicio de valores) |
| VICTORY | PLAYING | El jugador pulsa RESTART (con reinicio de valores) |

Cualquier otra transicion se rechaza: GameSession no cambia de estado y no hace nada.

## Acciones segun el estado (T05, T06, T08)

- Disparar y mover la nave solo funciona en PLAYING (PlayerController).
- El motor solo actualiza en PLAYING (GameEngine.update).
- El ciclo de juego vive en un LaunchedEffect cuya clave es `isPlaying`. Al salir de PLAYING
  (pausa, fin de partida) la corrutina se cancela y no queda ningun proceso activo.
- Al reanudar se crea un ciclo nuevo, con el cronometro reiniciado, por eso no hay saltos.

## Reinicio completo (T07)

`GameSession.restart()` solo funciona desde GAME_OVER o VICTORY y restablece:
puntuacion, vidas, proyectiles, enemigos (formacion inicial) y posicion de la nave.
El temporizador de aparicion de enemigos se reinicia al arrancar cada ciclo.

## Pruebas de transicion (T09)

Pruebas unitarias en `GameSessionTest`: transiciones permitidas y rechazadas por estado,
flujo completo START, PAUSE, RESUME, GAME_OVER, y reinicio completo de valores.
Prueba manual: ver el video de transiciones entregado como evidencia.

## Nota

El estado VICTORY y su pantalla ya existen y estan probados por pruebas unitarias,
pero solo se activara en el juego cuando se implemente el sistema de niveles (HU-07).