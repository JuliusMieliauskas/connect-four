package org.example.connect_four.model

enum class Player {
    RED,
    BLUE;

    fun next(): Player = if (this == RED) BLUE else RED
}