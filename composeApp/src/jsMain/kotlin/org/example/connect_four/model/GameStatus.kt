package org.example.connect_four.model

data class GameStatus(
    val phase: GamePhase,
    val winner: Player? = null
)
