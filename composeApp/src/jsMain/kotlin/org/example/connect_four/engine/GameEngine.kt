package org.example.connect_four.engine

import org.example.connect_four.model.*

object GameEngine {
    fun createNewGame(config: GameConfig): GameState {
        val normalized = normalizeConfig(config)
        val board = List(normalized.rows) { List<Player?>(normalized.columns) { null } }
        return GameState(
            config = normalized,
            board = board,
            currentPlayer = Player.RED,
            status = GameStatus(GamePhase.IN_PROGRESS)
        )
    }

    fun normalizeConfig(config: GameConfig): GameConfig {
        val rows = config.rows.coerceIn(4, 20)
        val columns = config.columns.coerceIn(4, 20)
        val maxConnect = maxOf(rows, columns).coerceAtMost(10)
        val connectTarget = config.connectTarget.coerceIn(4, maxConnect)
        return GameConfig(rows = rows, columns = columns, connectTarget = connectTarget)
    }

    fun dropPiece(state: GameState, column: Int): DropResult {
        if (state.status.phase != GamePhase.IN_PROGRESS) return DropResult.GameFinished
        if (column !in 0 until state.config.columns) return DropResult.ColumnFull

        val row = findNextOpenRow(state.board, column) ?: return DropResult.ColumnFull
        val nextBoard = state.board.mapIndexed { rowIndex, currentRow ->
            if (rowIndex != row) {
                currentRow
            } else {
                currentRow.mapIndexed { columnIndex, value ->
                    if (columnIndex == column) state.currentPlayer else value
                }
            }
        }

        val lastMove = CellPosition(row = row, column = column)
        val winningCells = checkWin(nextBoard, state.config, state.currentPlayer, lastMove)

        val nextState = when {
            winningCells.isNotEmpty() -> {
                state.copy(
                    board = nextBoard,
                    status = GameStatus(phase = GamePhase.WON, winner = state.currentPlayer),
                    winningCells = winningCells,
                    lastMove = lastMove
                )
            }

            isDraw(nextBoard) -> {
                state.copy(
                    board = nextBoard,
                    status = GameStatus(phase = GamePhase.DRAW),
                    winningCells = emptySet(),
                    lastMove = lastMove
                )
            }

            else -> {
                state.copy(
                    board = nextBoard,
                    currentPlayer = state.currentPlayer.next(),
                    status = GameStatus(GamePhase.IN_PROGRESS),
                    winningCells = emptySet(),
                    lastMove = lastMove
                )
            }
        }

        return DropResult.Success(nextState)
    }

    fun findNextOpenRow(board: List<List<Player?>>, column: Int): Int? {
        for (row in board.indices.reversed()) {
            if (board[row][column] == null) return row
        }
        return null
    }

    fun checkWin(
        board: List<List<Player?>>,
        config: GameConfig,
        player: Player,
        lastMove: CellPosition
    ): Set<CellPosition> {
        val directions = listOf(
            0 to 1,
            1 to 0,
            1 to 1,
            1 to -1
        )

        for ((dr, dc) in directions) {
            val line = collectLine(board, config, player, lastMove, dr, dc)
            if (line.size >= config.connectTarget) {
                return line.take(config.connectTarget).toSet()
            }
        }

        return emptySet()
    }

    fun detectWinningCells(state: GameState): Set<CellPosition> {
        val winner = state.status.winner ?: return emptySet()
        val config = state.config
        val directions = listOf(
            0 to 1,
            1 to 0,
            1 to 1,
            1 to -1
        )

        for (row in 0 until config.rows) {
            for (column in 0 until config.columns) {
                if (state.board[row][column] != winner) continue
                val origin = CellPosition(row, column)
                for ((dr, dc) in directions) {
                    val forward = mutableListOf(origin)
                    var r = row + dr
                    var c = column + dc
                    while (r in 0 until config.rows && c in 0 until config.columns && state.board[r][c] == winner) {
                        forward.add(CellPosition(r, c))
                        r += dr
                        c += dc
                    }
                    if (forward.size >= config.connectTarget) {
                        return forward.take(config.connectTarget).toSet()
                    }
                }
            }
        }
        return emptySet()
    }

    private fun collectLine(
        board: List<List<Player?>>,
        config: GameConfig,
        player: Player,
        origin: CellPosition,
        dr: Int,
        dc: Int
    ): List<CellPosition> {
        val backward = mutableListOf<CellPosition>()
        var r = origin.row - dr
        var c = origin.column - dc
        while (r in 0 until config.rows && c in 0 until config.columns && board[r][c] == player) {
            backward.add(CellPosition(r, c))
            r -= dr
            c -= dc
        }

        val forward = mutableListOf<CellPosition>()
        r = origin.row
        c = origin.column
        while (r in 0 until config.rows && c in 0 until config.columns && board[r][c] == player) {
            forward.add(CellPosition(r, c))
            r += dr
            c += dc
        }

        return backward.asReversed() + forward
    }

    private fun isDraw(board: List<List<Player?>>): Boolean {
        return board.all { row -> row.all { it != null } }
    }
}