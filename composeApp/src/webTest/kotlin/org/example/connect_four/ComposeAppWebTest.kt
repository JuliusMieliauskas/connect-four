package org.example.connect_four

import org.example.connect_four.engine.GameEngine
import org.example.connect_four.model.DropResult
import org.example.connect_four.model.GameConfig
import org.example.connect_four.model.GamePhase
import org.example.connect_four.model.GameState
import org.example.connect_four.model.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.fail

class ComposeAppWebTest {

    @Test
    fun gravityStacksFromBottom() {
        var state = GameEngine.createNewGame(GameConfig(rows = 6, columns = 7, connectTarget = 4))

        state = applyMove(state, 3) // Red
        state = applyMove(state, 3) // Blue

        assertEquals(Player.RED, state.board[5][3])
        assertEquals(Player.BLUE, state.board[4][3])
        assertEquals(GamePhase.IN_PROGRESS, state.status.phase)
    }

    @Test
    fun turnsAlternateAfterValidMoves() {
        var state = GameEngine.createNewGame(GameConfig(rows = 6, columns = 7, connectTarget = 4))
        assertEquals(Player.RED, state.currentPlayer)

        state = applyMove(state, 0)
        assertEquals(Player.BLUE, state.currentPlayer)

        state = applyMove(state, 1)
        assertEquals(Player.RED, state.currentPlayer)
    }

    @Test
    fun detectsHorizontalWin() {
        var state = GameEngine.createNewGame(GameConfig(rows = 6, columns = 7, connectTarget = 4))

        state = applyMoves(state, listOf(0, 0, 1, 1, 2, 2, 3))

        assertEquals(GamePhase.WON, state.status.phase)
        assertEquals(Player.RED, state.status.winner)
        assertTrue(state.winningCells.isNotEmpty())
    }

    @Test
    fun detectsVerticalWinOnCustomBoardWithConnectFive() {
        var state = GameEngine.createNewGame(GameConfig(rows = 8, columns = 8, connectTarget = 5))

        state = applyMoves(state, listOf(0, 1, 0, 1, 0, 1, 0, 1, 0))

        assertEquals(GamePhase.WON, state.status.phase)
        assertEquals(Player.RED, state.status.winner)
    }

    @Test
    fun detectsDrawOnFilledBoardWithoutWinner() {
        var state = GameEngine.createNewGame(GameConfig(rows = 4, columns = 5, connectTarget = 5))

        state = applyMoves(
            state,
            listOf(
                1, 0, 3, 2, 1, 4,
                0, 2, 3, 4, 1, 0,
                2, 3, 4, 0, 2, 3,
                4, 1
            )
        )

        assertEquals(GamePhase.DRAW, state.status.phase)
        assertNull(state.status.winner)
    }

    @Test
    fun normalizeConfigClampsOutOfRangeValues() {
        val normalized = GameEngine.normalizeConfig(GameConfig(rows = 30, columns = 2, connectTarget = 99))

        assertEquals(20, normalized.rows)
        assertEquals(4, normalized.columns)
        assertEquals(10, normalized.connectTarget)
    }

    private fun applyMoves(initial: GameState, columns: List<Int>): GameState {
        var state = initial
        for (column in columns) {
            state = applyMove(state, column)
        }
        return state
    }

    private fun applyMove(state: GameState, column: Int): GameState {
        return when (val result = GameEngine.dropPiece(state, column)) {
            is DropResult.Success -> result.state
            DropResult.ColumnFull -> fail("Expected successful move in column $column but column was full")
            DropResult.GameFinished -> fail("Expected successful move in column $column but game was already finished")
        }
    }
}