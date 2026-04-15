package org.example.connect_four.ui

import androidx.compose.runtime.Composable
import org.example.connect_four.model.CellPosition
import org.example.connect_four.model.GameState
import org.example.connect_four.model.Player
import org.jetbrains.compose.web.dom.Div

@Composable
fun BoardView(state: GameState, onDrop: (Int) -> Unit) {
    Div(attrs = { classes("cf-board", "cf-cols-${state.config.columns}", "cf-rows-${state.config.rows}") }) {
        for (row in 0 until state.config.rows) {
            for (column in 0 until state.config.columns) {
                val cell = state.board[row][column]
                val isWinningCell = CellPosition(row, column) in state.winningCells
                val isLatest = state.lastMove?.row == row && state.lastMove.column == column

                Div(attrs = {
                    classes("cf-cell")
                    onClick { onDrop(column) }
                }) {
                    val pieceClass = when (cell) {
                        Player.RED -> "cf-piece-red"
                        Player.BLUE -> "cf-piece-blue"
                        null -> "cf-piece-empty"
                    }

                    Div(attrs = {
                        classes("cf-piece", pieceClass)
                        if (isWinningCell) classes("cf-piece-winning")
                        if (isLatest) classes("cf-piece-drop", "cf-drop-from-row-$row")
                    })
                }
            }
        }
    }
}

