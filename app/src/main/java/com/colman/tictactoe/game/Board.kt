package com.colman.tictactoe.game

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.colman.tictactoe.R
import com.colman.tictactoe.ui.preview.ThemePreviews
import com.colman.tictactoe.ui.theme.BoardMaxSize
import com.colman.tictactoe.ui.theme.TicTacToeTheme
import com.colman.tictactoe.ui.theme.spacing

private const val SIZE = 3

/**
 * The 3 × 3 board. Square, as big as the space it gets, and never wider than [BoardMaxSize].
 * [winningLine] is empty unless someone has won. When [enabled] is false no cell can be tapped.
 */
@Composable
fun Board(
    cells: List<Player?>,
    winningLine: List<Int>,
    enabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = BoardMaxSize)
            .aspectRatio(1f, matchHeightConstraintsFirst = true),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        for (row in 0 until SIZE) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            ) {
                for (column in 0 until SIZE) {
                    val index = row * SIZE + column
                    val mark = cells[index]
                    val markText = mark?.let { markName(it) } ?: stringResource(R.string.cell_empty)
                    Cell(
                        mark = mark,
                        isWinning = index in winningLine,
                        enabled = enabled && mark == null,
                        contentDescription = stringResource(R.string.cell_description, row + 1, column + 1, markText),
                        onClick = { onCellClick(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** One cell: empty, or an X or O icon that grows with the cell. A winning cell gets its player's container colour. */
@Composable
fun Cell(
    mark: Player?,
    isWinning: Boolean,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val background = when (mark) {
        Player.X -> if (isWinning) colors.primaryContainer else colors.surfaceContainerHigh
        Player.O -> if (isWinning) colors.tertiaryContainer else colors.surfaceContainerHigh
        null -> colors.surfaceContainerHigh
    }

    Box(
        modifier = modifier
            // Size first: fill the cell's share of the board, and never less than the 48 dp touch target.
            .fillMaxSize()
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.medium)
            .background(background)
            .semantics { this.contentDescription = contentDescription }
            // Then the click.
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            // Then the inner padding.
            .padding(MaterialTheme.spacing.medium),
    ) {
        when (mark) {
            Player.X -> MarkIcon(R.drawable.ic_mark_x, colors.primary)
            Player.O -> MarkIcon(R.drawable.ic_mark_o, colors.tertiary)
            null -> Unit
        }
    }
}

@Composable
private fun MarkIcon(@DrawableRes drawable: Int, tint: Color) {
    Icon(
        painter = painterResource(drawable),
        contentDescription = null, // The cell already says "Row 1, column 2, X".
        tint = tint,
        modifier = Modifier.fillMaxSize(),
    )
}

@ThemePreviews
@Composable
private fun BoardPreview() {
    // X wins on the diagonal 0, 4, 8; O has two marks.
    val game = listOf(0, 1, 4, 2, 8).fold(Game()) { played, index -> played.play(index) }
    val winningLine = when (val outcome = game.outcome) {
        is Outcome.Won -> outcome.line
        is Outcome.Playing, Outcome.Draw -> emptyList()
    }
    TicTacToeTheme {
        Surface {
            Board(
                cells = game.cells,
                winningLine = winningLine,
                enabled = false,
                onCellClick = {},
                modifier = Modifier.padding(MaterialTheme.spacing.large),
            )
        }
    }
}

/** The four looks of a cell side by side: empty, X, O, and an O on the winning line. */
@ThemePreviews
@Composable
private fun CellPreview() {
    val looks = listOf<Pair<Player?, Boolean>>(null to false, Player.X to false, Player.O to false, Player.O to true)
    TicTacToeTheme {
        Surface {
            Row(
                modifier = Modifier
                    .padding(MaterialTheme.spacing.large)
                    .widthIn(max = BoardMaxSize)
                    .aspectRatio(looks.size.toFloat()),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            ) {
                looks.forEachIndexed { column, (mark, isWinning) ->
                    val markText = mark?.let { markName(it) } ?: stringResource(R.string.cell_empty)
                    Cell(
                        mark = mark,
                        isWinning = isWinning,
                        enabled = mark == null,
                        contentDescription = stringResource(R.string.cell_description, 1, column + 1, markText),
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
