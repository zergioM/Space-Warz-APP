# HU-04. Movimiento y comportamiento de la nave

## Atributos de la nave (T01, T02)

| Atributo | Descripcion |
|---|---|
| x, y | Posicion del centro de la nave |
| speed | Velocidad en pixeles por segundo (SLOW 250, NORMAL 400, FAST 650) |
| energy | Energia de 0 a 100. Se usara con escudos y danos en historias posteriores |
| status | IDLE (quieta) o MOVING (en movimiento) |
| tilt | Inclinacion visual de -1 a 1, solo para la animacion |

## Controles (T03, T05, T06, T07)

| Control | Funcionamiento |
|---|---|
| Arrastre tactil | El dedo mueve la nave en el escenario. La velocidad elegida funciona como sensibilidad |
| Cruceta direccional | Cuatro botones; mientras se mantienen pulsados el motor mueve la nave cada cuadro |
| Boton SPEED | Cambia entre SLOW, NORMAL y FAST. Se conserva al reiniciar |
| Diagonal | El vector se normaliza, por eso ir en diagonal no es mas rapido |

PlayerController recibe las acciones; GameEngine.updatePlayer aplica el movimiento de la cruceta.

## Limites del escenario (T04, T08)

`GameRules.keepInBounds` corrige la posicion para que la nave quede completa dentro del
escenario. Se usa en el arrastre, en el movimiento de la cruceta y cuando el escenario
cambia de tamano (la nave conserva su posicion relativa).

## Animacion (T09)

- La nave se inclina hasta 12 grados hacia el lado al que se mueve, con suavizado.
- La llama del motor parpadea y se alarga cuando la nave esta en MOVING.
- El parpadeo se lee dentro del dibujo para no recomponer toda la pantalla.

## Pruebas en distintas pantallas (T10)

| Dispositivo | Resolucion | Resultado |
|---|---|---|
| (completar) | | |
| (completar) | | |
| (completar) | | |

Pruebas unitarias: ShipMovementTest (velocidad, diagonal, limites en 3 tamanos, cambio de
tamano, velocidades).