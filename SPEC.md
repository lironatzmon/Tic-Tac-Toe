# Tic Tac Toe: spec

Assignment 1, Mobile Application Development (681180), Colman College. A pair: Liron and Rom.

## Goal

A Tic Tac Toe game for two players who share one Android phone.

## Users

Two people sitting together, passing the phone between turns.

## Must have

1. A 3 × 3 board. The first player is **X**, the second is **O**, and they take turns.
2. The screen always says whose turn it is.
3. Tapping an empty cell puts the current player's mark there. Tapping a taken cell does nothing.
4. Three in a row (a row, a column or a diagonal) wins. A full board with no winner is a draw.
5. When the game ends, the screen shows the result ("X wins", "O wins" or "Draw"), the board stops taking
   moves, and a **Play again** button starts a new game with X first.
6. Rotating the phone mid-game does not reset the board, the turn or the result.

## Look and feel

- Jetpack Compose and Material 3 only, no XML layouts. Light and dark mode.
- English and Hebrew. In Hebrew the app's own text is Hebrew and the layout runs right to left; the marks stay X and O.
- The board fits on the screen in portrait and in landscape, on a small phone and on a tablet.

## Acceptance

1. A new game shows an empty board and "X's turn".
2. X, O, X, …: the turn text changes after every move.
3. X takes the top row: "X wins", the winning line is highlighted, and the other cells cannot be tapped.
4. Nine moves and no line: "Draw".
5. Play again: an empty board and "X's turn".
6. Rotate after three moves: the same three marks and the same turn. The same after a finished game.
7. Hebrew, dark mode, font size 200% and landscape: every text can be read and nothing is cut off.

## Out of scope

A computer opponent, online play, scores over several games, sounds, settings, keeping a game after the app is closed.

## Done when

`./gradlew assembleDebug` and `./gradlew test` pass, every acceptance check passes on the emulator, and both of us
can explain every line without the agent.
