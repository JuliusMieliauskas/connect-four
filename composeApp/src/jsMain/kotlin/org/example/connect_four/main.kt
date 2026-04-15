package org.example.connect_four

import org.example.connect_four.ui.ConnectFourApp
import org.jetbrains.compose.web.renderComposable

fun main() {
    renderComposable(rootElementId = "root") {
        ConnectFourApp()
    }
}
