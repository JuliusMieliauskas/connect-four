package org.example.connect_four.persistence

import kotlinx.browser.window
import org.example.connect_four.engine.*
import org.example.connect_four.model.*

private const val storageKey = "connect-four-state-v1"

object GamePersistence {
	fun save(state: GameState) {
		val boardString = buildString {
			state.board.forEach { row ->
				row.forEach { cell ->
					append(
						when (cell) {
							Player.RED -> 'R'
							Player.BLUE -> 'B'
							null -> '.'
						}
					)
				}
			}
		}

		val winner = state.status.winner?.name ?: "-"
		val lastMove = state.lastMove?.let { "${it.row},${it.column}" } ?: "-"
		val winning = state.winningCells.joinToString(";") { "${it.row},${it.column}" }

		val payload = listOf(
			state.config.rows,
			state.config.columns,
			state.config.connectTarget,
			state.currentPlayer.name,
			state.status.phase.name,
			winner,
			lastMove,
			boardString,
			winning
		).joinToString("|")

		window.localStorage.setItem(storageKey, payload)
	}

	fun load(): GameState? {
		val payload = window.localStorage.getItem(storageKey) ?: return null
		val parts = payload.split("|")
		if (parts.size < 9) return null

		val rows = parts[0].toIntOrNull() ?: return null
		val columns = parts[1].toIntOrNull() ?: return null
		val connect = parts[2].toIntOrNull() ?: return null
		val config = GameEngine.normalizeConfig(GameConfig(rows, columns, connect))
		val currentPlayer = runCatching { enumValueOf<Player>(parts[3]) }.getOrNull() ?: return null
		val phase = runCatching { enumValueOf<GamePhase>(parts[4]) }.getOrNull() ?: return null
		val winner = parts[5].takeIf { it != "-" }?.let { runCatching { enumValueOf<Player>(it) }.getOrNull() }
		val lastMove = parseCell(parts[6])
		val boardEncoded = parts[7]
		if (boardEncoded.length != config.rows * config.columns) return null

		val board = List(config.rows) { row ->
			List(config.columns) { column ->
				when (boardEncoded[row * config.columns + column]) {
					'R' -> Player.RED
					'B' -> Player.BLUE
					else -> null
				}
			}
		}

		val storedWinning = parts[8]
			.takeIf { it.isNotBlank() }
			?.split(";")
			?.mapNotNull(::parseCell)
			?.toSet()
			?: emptySet()

		val recovered = GameState(
			config = config,
			board = board,
			currentPlayer = currentPlayer,
			status = GameStatus(phase = phase, winner = winner),
			winningCells = storedWinning,
			lastMove = lastMove
		)

		return if (recovered.status.phase == GamePhase.WON && recovered.winningCells.isEmpty()) {
			recovered.copy(winningCells = GameEngine.detectWinningCells(recovered))
		} else {
			recovered
		}
	}

	fun clear() {
		window.localStorage.removeItem(storageKey)
	}

	private fun parseCell(value: String): CellPosition? {
		if (value == "-") return null
		val split = value.split(",")
		if (split.size != 2) return null
		val row = split[0].toIntOrNull() ?: return null
		val column = split[1].toIntOrNull() ?: return null
		return CellPosition(row, column)
	}
}

