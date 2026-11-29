package com.colman.tictactoe.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * The rules of SPEC.md "Must have" 1, 3, 4 and 5, and the board string used to survive rotation (6).
 *
 * Cells are numbered row by row:
 *   0 | 1 | 2
 *   3 | 4 | 5
 *   6 | 7 | 8
 */
class GameTest {

    /** Plays the moves in order, starting from a new game. */
    private fun playAll(vararg moves: Int): Game = moves.fold(Game()) { game, index -> game.play(index) }

    /** The 8 lines written out by hand, so the test does not just repeat WinningLines from Game.kt. */
    private val expectedLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
        listOf(0, 4, 8), listOf(2, 4, 6),                  // diagonals
    )

    // New game: SPEC acceptance 1

    @Test
    fun newGame_hasAnEmptyBoardAndXToPlay() {
        val game = Game()

        assertEquals(List(9) { null }, game.cells)
        assertEquals(Outcome.Playing(Player.X), game.outcome)
    }

    // Turns: SPEC must have 1 and 3, acceptance 2

    @Test
    fun firstMove_placesXAndGivesTheTurnToO() {
        val game = Game().play(4)

        assertEquals(Player.X, game.cells[4])
        assertEquals(Outcome.Playing(Player.O), game.outcome)
    }

    @Test
    fun turns_alternateXThenO() {
        val game = playAll(0, 1, 2)

        assertEquals(listOf(Player.X, Player.O, Player.X), game.cells.take(3))
        assertEquals(Outcome.Playing(Player.O), game.outcome)
    }

    @Test
    fun play_doesNotChangeTheOldGame() {
        val before = Game()
        before.play(0)

        assertEquals(Game(), before)
    }

    // Moves that do nothing: SPEC must have 3

    @Test
    fun takenCell_returnsTheSameGame() {
        val game = playAll(4)

        assertSame(game, game.play(4))
    }

    @Test
    fun indexOffTheBoard_returnsTheSameGame() {
        val game = playAll(4)

        assertSame(game, game.play(-1))
        assertSame(game, game.play(9))
    }

    // Winning: SPEC must have 4, acceptance 3

    @Test
    fun winningLines_areTheThreeRowsThreeColumnsAndTwoDiagonals() {
        assertEquals(expectedLines.toSet(), WinningLines.toSet())
        assertEquals(8, WinningLines.size)
    }

    @Test
    fun xWins_onEveryLine() {
        for (line in expectedLines) {
            // O plays two cells off the line: two cells can never make a line, so O cannot win first.
            val oCells = (0..8).filter { it !in line }.take(2)
            val game = playAll(line[0], oCells[0], line[1], oCells[1], line[2])

            assertEquals("line $line", Outcome.Won(Player.X, line), game.outcome)
        }
    }

    @Test
    fun oWins_theMiddleRow() {
        // X: 0, 1, 8   O: 3, 4, 5
        val game = playAll(0, 3, 1, 4, 8, 5)

        assertEquals(Outcome.Won(Player.O, listOf(3, 4, 5)), game.outcome)
    }

    @Test
    fun winOnTheNinthMove_isAWinNotADraw() {
        // X | O | X
        // X | O | O
        // X | X | O    X's ninth move (6) fills the board and completes the column 0, 3, 6.
        val game = playAll(0, 1, 2, 4, 3, 5, 7, 8, 6)

        assertEquals(Outcome.Won(Player.X, listOf(0, 3, 6)), game.outcome)
    }

    // Draw: SPEC must have 4, acceptance 4

    @Test
    fun fullBoardWithNoLine_isADraw() {
        // X | O | X
        // X | O | O
        // O | X | X
        val game = playAll(0, 1, 2, 4, 3, 5, 7, 6, 8)

        assertEquals(Outcome.Draw, game.outcome)
    }

    // No moves after the end: SPEC must have 5, acceptance 3

    @Test
    fun afterAWin_noMoreMoves() {
        val won = playAll(0, 3, 1, 4, 2) // X takes the top row

        assertSame(won, won.play(5))
    }

    // Board string for saving across rotation: SPEC must have 6, acceptance 6

    @Test
    fun boardString_ofANewGame_isNineDashes() {
        assertEquals("---------", Game().toBoardString())
    }

    @Test
    fun boardString_writesXOAndDashRowByRow() {
        assertEquals("XO------X", playAll(0, 1, 8).toBoardString())
    }

    @Test
    fun boardString_roundTrip_givesTheSameGame() {
        val games = listOf(
            Game(),
            playAll(4),
            playAll(0, 1, 2),
            playAll(0, 3, 1, 4, 2),               // X won
            playAll(0, 1, 2, 4, 3, 5, 7, 6, 8),   // draw
        )
        for (game in games) {
            assertEquals(game, gameFromBoardString(game.toBoardString()))
        }
    }

    @Test
    fun badBoardString_givesNull() {
        val bad = listOf(
            "",            // empty
            "XO-",         // too short
            "----------",  // too long
            "x--------",   // lower case
            "XO-----a-",   // not X, O or -
            "O--------",   // O cannot play first
            "XX-------",   // X cannot play twice in a row
        )
        for (text in bad) {
            assertNull("\"$text\"", gameFromBoardString(text))
        }
    }
}
