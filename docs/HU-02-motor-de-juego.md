# HU-02. Motor de ejecucion del juego

## T01. Que es un Game Loop

Un videojuego es una repeticion constante de tres pasos: leer la entrada del jugador,
actualizar el estado del mundo y dibujarlo. Ese ciclo se repite decenas de veces por segundo.
Si cada elemento tuviera su propio temporizador, los movimientos se desincronizarian y seria
muy dificil detener el juego. Por eso se usa un unico ciclo que actualiza todo en orden.

## T02. Procesos que requieren actualizacion periodica

| Proceso | Que hace en cada cuadro |
|---|---|
| Proyectiles | Suben segun BULLET_SPEED y se eliminan al salir del escenario |
| Enemigos | Bajan segun ENEMY_SPEED |
| Generador de enemigos | Agrega un enemigo cada ENEMY_SPAWN_INTERVAL_MS |
| Colisiones | Disparo contra enemigo, enemigo contra nave, enemigo en el fondo |
| Fin de partida | Si las vidas llegan a 0, termina la partida |

## Funcionamiento del ciclo (T04, T05, T06)

GameEngine.run() es una funcion de suspension que se ejecuta dentro de un LaunchedEffect.
En cada vuelta:

1. delay(FRAME_TIME_MS) espera un cuadro (16 ms, unos 60 por segundo).
2. Se mide el tiempo real transcurrido (delta) con System.nanoTime().
3. El delta se limita a MAX_DELTA_MS para evitar saltos grandes tras un retraso.
4. update(delta) mueve los elementos: distancia = velocidad (px/s) x delta (s).
5. Se genera un enemigo si paso el intervalo y se resuelven las colisiones.

Como el movimiento depende del tiempo transcurrido y no del numero de cuadros, el juego se
mueve a la misma velocidad aunque el dispositivo sea mas lento o mas rapido.

El motor solo cambia el estado (GameSession). El dibujo lo hace GameRenderer leyendo ese estado,
por eso la actualizacion de posiciones esta separada de la representacion grafica.

## Detencion y cancelacion (T07, T08)

- El ciclo vive en `LaunchedEffect(session.gameStarted)`. Cuando gameStarted pasa a false
  (fin de partida), Compose cancela la corrutina y no queda ningun proceso activo.
- Cuando gameStarted pasa a true (START o RESTART), se lanza un ciclo nuevo.
- Si la pantalla sale de la composicion, la corrutina tambien se cancela.
- update() no hace nada si la partida esta detenida.

## T10. Cambios respecto a HU-01

- Antes: dos ciclos independientes (16 ms y 30 ms) llamados desde GameScreen.
- Ahora: un unico ciclo dentro de GameEngine; GameScreen solo lo lanza.
- Las velocidades pasaron de pixeles por tick a pixeles por segundo (500 y 100), que
  equivalen a las anteriores (8 px cada 16 ms y 3 px cada 30 ms).