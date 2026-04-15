package org.example.connect_four.model

data class GameState(
    val config: GameConfig,
    val board: List<List<Player?>>, // row-major, 0 at top
    val currentPlayer: Player,
    val status: GameStatus,
    val winningCells: Set<CellPosition> = emptySet(),
    val lastMove: CellPosition? = null
)