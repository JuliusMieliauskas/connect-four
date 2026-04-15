package org.example.connect_four.ui

import androidx.compose.runtime.Composable
import org.example.connect_four.model.GamePhase
import org.example.connect_four.model.GameState
import org.example.connect_four.model.Player
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text

@Composable
fun GamePanel(
    state: GameState,
    onDrop: (Int) -> Unit,
    onReset: () -> Unit,
    onRestart: () -> Unit
) {
    val statusText = when (state.status.phase) {
        GamePhase.IN_PROGRESS -> "${state.currentPlayer.name.lowercase().replaceFirstChar(Char::titlecase)}'s turn"
        GamePhase.WON -> "${state.status.winner?.name?.lowercase()?.replaceFirstChar(Char::titlecase)} wins"
        GamePhase.DRAW -> "Draw"
        GamePhase.SETUP -> ""
    }

    val statusClass = when (state.status.phase) {
        GamePhase.IN_PROGRESS -> if (state.currentPlayer == Player.RED) "cf-turn-red" else "cf-turn-blue"
        GamePhase.WON -> if (state.status.winner == Player.RED) "cf-turn-red" else "cf-turn-blue"
        GamePhase.DRAW,
        GamePhase.SETUP -> "cf-turn-neutral"
    }

    Div(attrs = { classes("cf-game") }) {
        Div(attrs = { classes("cf-header") }) {
            Span(attrs = { classes("cf-pill", statusClass) }) { Text(statusText) }
            Span(attrs = { classes("cf-config") }) {
                Text("${state.config.rows}x${state.config.columns}, connect ${state.config.connectTarget}")
            }
        }

        BoardView(state = state, onDrop = onDrop)

        Div(attrs = { classes("cf-actions") }) {
            Button(attrs = {
                classes("cf-btn", "cf-btn-secondary")
                onClick { onRestart() }
            }) { Text("Play Again") }

            Button(attrs = {
                classes("cf-btn", "cf-btn-secondary")
                onClick { onReset() }
            }) { Text("Change Settings") }
        }
    }
}

