package org.example.connect_four.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.example.connect_four.engine.GameEngine
import org.example.connect_four.model.DropResult
import org.example.connect_four.model.GameConfig
import org.example.connect_four.model.GameDefaults
import org.example.connect_four.model.GameState
import org.example.connect_four.persistence.GamePersistence
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.Text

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
                val activeState = gameState!!
                GamePanel(
                    state = activeState,
                    onDrop = { column ->
                        when (val result = GameEngine.dropPiece(activeState, column)) {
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
                        gameState = GameEngine.createNewGame(activeState.config)
                    }
                )
            }
        }
    }
}

