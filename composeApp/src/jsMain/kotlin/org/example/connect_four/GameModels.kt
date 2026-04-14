package org.example.connect_four

enum class Player {
    RED,
    BLUE;

    fun next(): Player = if (this == RED) BLUE else RED
}

enum class GamePhase {
    SETUP,
    IN_PROGRESS,
    WON,
    DRAW
}

data class GameConfig(
    val rows: Int,
    val columns: Int,
    val connectTarget: Int
)

data class CellPosition(
    val row: Int,
    val column: Int
)

data class GameStatus(
    val phase: GamePhase,
    val winner: Player? = null
)

data class GameState(
    val config: GameConfig,
    val board: List<List<Player?>>, // row-major, 0 at top
    val currentPlayer: Player,
    val status: GameStatus,
    val winningCells: Set<CellPosition> = emptySet(),
    val lastMove: CellPosition? = null
)

sealed interface DropResult {
    data class Success(val state: GameState) : DropResult
    data object ColumnFull : DropResult
    data object GameFinished : DropResult
}

object GameDefaults {
    const val rows: Int = 8
    const val columns: Int = 8
    const val connectTarget: Int = 4

    val config: GameConfig = GameConfig(rows, columns, connectTarget)
}

