package org.example.connect_four.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.attributes.disabled
import org.jetbrains.compose.web.dom.Button
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Text

@Composable
fun SetupPanel(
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

        ConfigField(label = "Rows", value = rows, placeholderText = "8", onInput = onRowsChange)
        ConfigField(label = "Columns", value = columns, placeholderText = "8", onInput = onColumnsChange)
        ConfigField(label = "Connect Target", value = connect, placeholderText = "4", onInput = onConnectChange)

        P(attrs = { classes("cf-help") }) {
            Text("Rows/Columns: 4-20. Connect target: 4-10 (and not greater than board dimensions).")
        }

        Button(
            attrs = {
                classes("cf-btn", "cf-btn-primary")
                if (!isValid) disabled()
                onClick { onStart() }
            }
        ) {
            Text("Start Game")
        }
    }
}

