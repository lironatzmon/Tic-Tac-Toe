package com.colman.tictactoe.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.colman.tictactoe.R
import com.colman.tictactoe.ui.preview.ThemePreviews
import com.colman.tictactoe.ui.theme.BoardMaxSize
import com.colman.tictactoe.ui.theme.TicTacToeTheme
import com.colman.tictactoe.ui.theme.spacing

/**
 * Saves a Game in a Bundle as its nine-character board string. If the string cannot be read back,
 * restore gives null and rememberSaveable starts a new Game instead.
 */
val GameSaver: Saver<Game, String> = Saver(
    save = { game -> game.toBoardString() },
    restore = { text -> gameFromBoardString(text) },
)

/** The game screen. It owns the only state, one Game, which survives rotation and process death. */
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var game by rememberSaveable(stateSaver = GameSaver) { mutableStateOf(Game()) }

    GameContent(
        game = game,
        onCellClick = { index -> game = game.play(index) },
        onPlayAgain = { game = Game() },
        modifier = modifier,
    )
}

/** The status line, the board and, once the game is over, the Play again button. Stateless. */
@Composable
fun GameContent(
    game: Game,
    onCellClick: (Int) -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outcome = game.outcome
    val isOver = when (outcome) {
        is Outcome.Playing -> false
        is Outcome.Won, Outcome.Draw -> true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = statusText(outcome),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )

        Board(
            cells = game.cells,
            winningLine = when (outcome) {
                is Outcome.Won -> outcome.line
                is Outcome.Playing, Outcome.Draw -> emptyList()
            },
            enabled = !isOver,
            onCellClick = onCellClick,
            // Takes the height left after the text and the button, so the board fits in landscape too.
            // The screen, not the Board, caps its width, so it stays a sensible size on a tablet.
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = BoardMaxSize),
        )

        if (isOver) {
            Button(onClick = onPlayAgain) {
                Text(text = stringResource(R.string.play_again))
            }
        }
    }
}

/** "X's turn", "O wins" or "Draw". */
@Composable
private fun statusText(outcome: Outcome): String = when (outcome) {
    is Outcome.Playing -> stringResource(R.string.status_turn, markName(outcome.turn))
    is Outcome.Won -> stringResource(R.string.status_wins, markName(outcome.winner))
    Outcome.Draw -> stringResource(R.string.status_draw)
}

/** The mark as text: X or O. Not translated. */
@Composable
internal fun markName(player: Player): String = when (player) {
    Player.X -> stringResource(R.string.mark_x)
    Player.O -> stringResource(R.string.mark_o)
}

/** Plays [moves] in order from a new game, X first. Only for the previews. */
private fun gameAfter(vararg moves: Int): Game = moves.fold(Game()) { game, index -> game.play(index) }

@Composable
private fun GameContentPreview(game: Game) {
    TicTacToeTheme {
        Surface {
            GameContent(game = game, onCellClick = {}, onPlayAgain = {})
        }
    }
}

@ThemePreviews
@Composable
private fun GameContentNewGamePreview() = GameContentPreview(Game())

@ThemePreviews
@Composable
private fun GameContentMidGamePreview() = GameContentPreview(gameAfter(0, 4, 8))

@ThemePreviews
@Composable
private fun GameContentXWinsPreview() = GameContentPreview(gameAfter(0, 3, 1, 4, 2))

@ThemePreviews
@Composable
private fun GameContentDrawPreview() = GameContentPreview(gameAfter(0, 1, 2, 4, 3, 5, 7, 6, 8))
