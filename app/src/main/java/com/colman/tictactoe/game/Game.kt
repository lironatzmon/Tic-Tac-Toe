package com.colman.tictactoe.game

/** The two players. X always plays first. */
enum class Player { X, O }

/** Where a game stands. It is computed from the cells, never stored on its own. */
sealed interface Outcome {
    /** The game is on, and it is [turn]'s move. */
    data class Playing(val turn: Player) : Outcome

    /** [winner] has three in a row on [line] (three cell indexes). */
    data class Won(val winner: Player, val line: List<Int>) : Outcome

    /** The board is full and nobody has a line. */
    data object Draw : Outcome
}

private const val CELL_COUNT = 9

/**
 * Cells are numbered row by row:
 *   0 | 1 | 2
 *   3 | 4 | 5
 *   6 | 7 | 8
 */
val WinningLines: List<List<Int>> = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
    listOf(0, 4, 8), listOf(2, 4, 6),                  // diagonals
)

/**
 * One game of Tic Tac Toe. Immutable: [play] returns a new Game and never changes this one.
 * [cells] holds 9 cells, row by row; null is an empty cell.
 */
data class Game(val cells: List<Player?> = List(CELL_COUNT) { null }) {

    init {
        require(cells.size == CELL_COUNT) { "A board has $CELL_COUNT cells, not ${cells.size}" }
    }

    /** Computed once from the cells. A Game never changes, so it never needs computing again. */
    val outcome: Outcome = outcomeOf(cells)

    /**
     * Puts the current player's mark on cell [index]. Returns this same Game, unchanged,
     * if the game is over, the cell is taken, or [index] is not on the board.
     */
    fun play(index: Int): Game {
        val turn = when (val current = outcome) {
            is Outcome.Playing -> current.turn
            is Outcome.Won, Outcome.Draw -> return this
        }
        if (index !in cells.indices || cells[index] != null) return this
        return Game(cells.mapIndexed { i, cell -> if (i == index) turn else cell })
    }

    /** Nine characters, row by row: X, O or - for an empty cell. Used to save the game in a Bundle. */
    fun toBoardString(): String = cells.joinToString(separator = "") { cell ->
        when (cell) {
            Player.X -> "X"
            Player.O -> "O"
            null -> "-"
        }
    }
}

/**
 * Reads back what [Game.toBoardString] wrote. Returns null if [text] is not 9 characters of X, O and -,
 * or if no real game could reach it (X plays first, so X has as many marks as O, or one more).
 */
fun gameFromBoardString(text: String): Game? {
    if (text.length != CELL_COUNT) return null
    val cells = text.map { char ->
        when (char) {
            'X' -> Player.X
            'O' -> Player.O
            '-' -> null
            else -> return null
        }
    }
    val xCount = cells.count { it == Player.X }
    val oCount = cells.count { it == Player.O }
    if (xCount - oCount !in 0..1) return null
    return Game(cells)
}

/** The win is checked before the full board, so a ninth move that makes a line is a win, not a draw. */
private fun outcomeOf(cells: List<Player?>): Outcome {
    for (line in WinningLines) {
        val first = cells[line[0]]
        if (first != null && line.all { cells[it] == first }) return Outcome.Won(first, line)
    }
    if (cells.all { it != null }) return Outcome.Draw
    return Outcome.Playing(turnOf(cells))
}

/** X when both have the same number of marks, otherwise O. */
private fun turnOf(cells: List<Player?>): Player {
    val xCount = cells.count { it == Player.X }
    val oCount = cells.count { it == Player.O }
    return if (xCount == oCount) Player.X else Player.O
}
