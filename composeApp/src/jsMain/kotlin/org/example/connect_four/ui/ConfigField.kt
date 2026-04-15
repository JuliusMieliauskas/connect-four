package org.example.connect_four.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Label
import org.jetbrains.compose.web.dom.Text

@Composable
fun ConfigField(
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

