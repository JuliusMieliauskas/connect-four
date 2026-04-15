package org.example.connect_four.model

sealed interface DropResult {
    data class Success(val state: GameState) : org.example.connect_four.model.DropResult
    data object ColumnFull : org.example.connect_four.model.DropResult
    data object GameFinished : DropResult
}