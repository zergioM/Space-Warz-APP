package com.example.game3315298.game

/**
 * Estados posibles de una partida.
 *
 * READY     Pantalla de inicio, esperando que el jugador pulse START.
 * PLAYING   Partida en curso.
 * PAUSED    Partida detenida temporalmente.
 * GAME_OVER El jugador perdio todas sus vidas.
 * VICTORY   El jugador completo el juego.
 */
enum class GameState {
    READY,
    PLAYING,
    PAUSED,
    GAME_OVER,
    VICTORY;

    /** Indica si desde este estado se puede pasar al estado indicado. */
    fun canTransitionTo(next: GameState): Boolean = when (this) {
        READY -> next == PLAYING
        PLAYING -> next == PAUSED || next == GAME_OVER || next == VICTORY
        PAUSED -> next == PLAYING
        GAME_OVER -> next == PLAYING
        VICTORY -> next == PLAYING
    }
}