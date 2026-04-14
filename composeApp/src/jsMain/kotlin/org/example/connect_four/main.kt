package org.example.connect_four

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.document
import org.jetbrains.compose.web.attributes.*
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.renderComposable

fun main() {
    ensureStylesInjected()
    renderComposable(rootElementId = "root") {
        ConnectFourApp()
    }
}

@Composable
fun ConnectFourApp() {
    var rowsInput by remember { mutableStateOf(GameDefaults.rows.toString()) }
    var columnsInput by remember { mutableStateOf(GameDefaults.columns.toString()) }
    var connectInput by remember { mutableStateOf(GameDefaults.connectTarget.toString()) }
    var gameState by remember { mutableStateOf<GameState?>(GamePersistence.load()) }

    LaunchedEffect(gameState) {
        gameState?.let(GamePersistence::save)
    }

    Div(attrs = { classes("cf-page") }) {
        Div(attrs = { classes("cf-card") }) {
            H1(attrs = { classes("cf-title") }) { Text("Connect Four") }

            if (gameState == null) {
                SetupPanel(
                    rows = rowsInput,
                    columns = columnsInput,
                    connect = connectInput,
                    onRowsChange = { rowsInput = it.filter(Char::isDigit) },
                    onColumnsChange = { columnsInput = it.filter(Char::isDigit) },
                    onConnectChange = { connectInput = it.filter(Char::isDigit) },
                    onStart = {
                        val config = GameEngine.normalizeConfig(
                            GameConfig(
                                rows = rowsInput.toIntOrNull() ?: GameDefaults.rows,
                                columns = columnsInput.toIntOrNull() ?: GameDefaults.columns,
                                connectTarget = connectInput.toIntOrNull() ?: GameDefaults.connectTarget
                            )
                        )
                        rowsInput = config.rows.toString()
                        columnsInput = config.columns.toString()
                        connectInput = config.connectTarget.toString()
                        gameState = GameEngine.createNewGame(config)
                    }
                )
            } else {
                GamePanel(
                    state = gameState!!,
                    onDrop = { column ->
                        when (val result = GameEngine.dropPiece(gameState!!, column)) {
                            is DropResult.Success -> gameState = result.state
                            DropResult.ColumnFull -> Unit
                            DropResult.GameFinished -> Unit
                        }
                    },
                    onReset = {
                        gameState = null
                        GamePersistence.clear()
                    },
                    onRestart = {
                        gameState = GameEngine.createNewGame(gameState!!.config)
                    }
                )
            }
        }
    }
}

@Composable
private fun SetupPanel(
    rows: String,
    columns: String,
    connect: String,
    onRowsChange: (String) -> Unit,
    onColumnsChange: (String) -> Unit,
    onConnectChange: (String) -> Unit,
    onStart: () -> Unit
) {
    val rowsValue = rows.toIntOrNull()
    val columnsValue = columns.toIntOrNull()
    val connectValue = connect.toIntOrNull()
    val isValid = rowsValue != null && columnsValue != null && connectValue != null &&
        rowsValue >= 4 && columnsValue >= 4 && connectValue >= 4 &&
        connectValue <= maxOf(rowsValue, columnsValue) && connectValue <= 10

    Div(attrs = { classes("cf-setup") }) {
        H2(attrs = { classes("cf-section-title") }) { Text("Start a New Game") }

        Field(label = "Rows", value = rows, placeholderText = "8", onInput = onRowsChange)
        Field(label = "Columns", value = columns, placeholderText = "8", onInput = onColumnsChange)
        Field(label = "Connect Target", value = connect, placeholderText = "4", onInput = onConnectChange)

        P(attrs = { classes("cf-help") }) {
            Text("Rows/Columns: 4-20. Connect target: 4-10 (and not greater than board dimensions).")
        }

        Button(
            attrs = {
                classes("cf-btn", "cf-btn-primary")
                if (!isValid) disabled()
                onClick { onStart() }
            }
        ) { Text("Start Game") }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    placeholderText: String,
    onInput: (String) -> Unit
) {
    Div(attrs = { classes("cf-field") }) {
        Label(attrs = { classes("cf-label") }) { Text(label) }
        Input(type = InputType.Text, attrs = {
            classes("cf-input")
            value(value)
            placeholder(placeholderText)
            onInput { onInput(it.value) }
        })
    }
}

@Composable
private fun GamePanel(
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
        GamePhase.IN_PROGRESS -> {
            if (state.currentPlayer == Player.RED) "cf-turn-red" else "cf-turn-blue"
        }

        GamePhase.WON -> {
            if (state.status.winner == Player.RED) "cf-turn-red" else "cf-turn-blue"
        }

        else -> "cf-turn-neutral"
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

@Composable
private fun BoardView(state: GameState, onDrop: (Int) -> Unit) {
    Div(attrs = {
        classes("cf-board", "cf-cols-${state.config.columns}")
    }) {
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
                        if (isLatest) classes("cf-piece-drop")
                    }) {}
                }
            }
        }
    }
}

private fun ensureStylesInjected() {
    if (document.getElementById("cf-inline-styles") != null) return
    val styleElement = document.createElement("style")
    styleElement.id = "cf-inline-styles"
    val columnsCss = (4..20).joinToString("\n") { ".cf-cols-$it { grid-template-columns: repeat($it, minmax(0, 1fr)); }" }
    styleElement.textContent = """
        .cf-page {
          min-height: 100vh;
          display: flex;
          justify-content: center;
          align-items: center;
          padding: 16px;
          box-sizing: border-box;
          background: linear-gradient(180deg, #eef2ff, #e2e8f0);
          font-family: Inter, system-ui, sans-serif;
          color: #1b2a4a;
        }
        .cf-card {
          width: min(920px, 100%);
          background: #f8faff;
          border-radius: 18px;
          padding: 24px;
          box-sizing: border-box;
          box-shadow: 0 16px 40px rgba(15, 23, 42, 0.15);
        }
        .cf-title { margin: 0 0 14px 0; font-size: clamp(1.6rem, 3vw, 2.1rem); }
        .cf-setup, .cf-game { display: flex; flex-direction: column; gap: 12px; }
        .cf-section-title { margin: 0 0 8px 0; font-size: 1.25rem; }
        .cf-field { display: flex; flex-direction: column; gap: 6px; }
        .cf-label { font-size: 0.85rem; font-weight: 700; text-transform: uppercase; color: #64748b; }
        .cf-input {
          font-size: 1rem;
          padding: 10px;
          border: 1px solid #cbd5e1;
          border-radius: 10px;
          background: #fff;
          box-sizing: border-box;
        }
        .cf-help { margin: 0; font-size: 0.92rem; color: #64748b; }
        .cf-btn {
          border: none;
          border-radius: 10px;
          padding: 11px 14px;
          cursor: pointer;
          font-weight: 700;
          transition: transform 0.15s ease;
        }
        .cf-btn:hover { transform: translateY(-1px); }
        .cf-btn:disabled { cursor: not-allowed; opacity: 0.55; transform: none; }
        .cf-btn-primary { background: #3b82f6; color: #fff; }
        .cf-btn-secondary { background: #fff; color: #1f2937; border: 1px solid #cbd5e1; }
        .cf-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          gap: 10px;
          flex-wrap: wrap;
        }
        .cf-pill {
          border-radius: 999px;
          color: #fff;
          font-weight: 700;
          padding: 8px 14px;
        }
        .cf-turn-red { background: #dc3545; }
        .cf-turn-blue { background: #2563eb; }
        .cf-turn-neutral { background: #64748b; }
        .cf-config { color: #475569; font-weight: 600; }
        .cf-board {
          display: grid;
          gap: 8px;
          width: 100%;
          max-width: min(78vw, 680px);
          margin: 0 auto;
          background: #142452;
          border-radius: 14px;
          padding: 12px;
          box-sizing: border-box;
          aspect-ratio: 1 / 1;
        }
        $columnsCss
        .cf-cell {
          aspect-ratio: 1 / 1;
          cursor: pointer;
        }
        .cf-piece {
          width: 100%;
          height: 100%;
          border-radius: 50%;
          border: 2px solid rgba(15, 23, 42, 0.18);
          box-sizing: border-box;
        }
        .cf-piece-empty { background: #e2e8f0; }
        .cf-piece-red { background: #ef4444; }
        .cf-piece-blue { background: #3b82f6; }
        .cf-piece-winning { box-shadow: 0 0 0 4px #fff; }
        .cf-piece-drop { animation: cf-drop 180ms ease-out; }
        .cf-actions { display: flex; justify-content: center; gap: 10px; }
        @keyframes cf-drop {
          from { transform: translateY(-80%); }
          to { transform: translateY(0); }
        }
        @media (max-width: 700px) {
          .cf-page { padding: 8px; }
          .cf-card { padding: 12px; }
          .cf-board { max-width: 96vw; gap: 6px; padding: 8px; }
        }
    """.trimIndent()
    document.head?.appendChild(styleElement)
}