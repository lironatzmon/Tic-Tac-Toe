package com.colman.tictactoe.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The spacing scale. Use it as MaterialTheme.spacing.medium, never a dp literal outside ui/theme/. */
@Immutable
data class Spacing(
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val extraLarge: Dp = 24.dp,
    val extraExtraLarge: Dp = 32.dp,
)

/** The board is never wider than this, so it stays a sensible size on a tablet. */
val BoardMaxSize: Dp = 480.dp

/** Provided by TicTacToeTheme. */
val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** Lets every composable read the spacing the same way it reads colours: MaterialTheme.spacing. */
val MaterialTheme.spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current
