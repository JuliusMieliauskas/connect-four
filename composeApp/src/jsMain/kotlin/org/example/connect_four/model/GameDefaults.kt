package org.example.connect_four.model

object GameDefaults {
    const val rows: Int = 8
    const val columns: Int = 8
    const val connectTarget: Int = 4

    val config: org.example.connect_four.model.GameConfig = GameConfig(rows, columns, connectTarget)
}