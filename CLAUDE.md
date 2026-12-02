# Tic Tac Toe

Assignment 1 of Mobile Application Development (681180), Colman College. Two partners, **Liron** and **Rom**, each
with their own Claude Code on their own computer, on this one repo. `SPEC.md` says what the app does: read it before
you write code. This file says how we build it and who builds what.

## Stack

- Kotlin, Jetpack Compose, Material 3. One module: `app`. One Activity (`MainActivity`); the screen is a composable.
- Package `com.colman.tictactoe`. The project comes from Android Studio's **Empty Activity** template.
- Versions only in `gradle/libs.versions.toml`, never a hard-coded version in `build.gradle.kts`.
- No new libraries: the template's dependencies are enough.

## Commands

- `./gradlew assembleDebug`: must pass after every change.
- `./gradlew test`: the unit tests for the game rules.

## Layout

- `MainActivity.kt`: the only Activity. Sets the theme and shows `GameScreen`. Nothing else.
- `game/Game.kt`: the rules. Pure Kotlin: no Android and no Compose imports. Tested in `app/src/test/.../game/GameTest.kt`.
- `game/GameScreen.kt`: the screen. Owns the state and passes it down. `game/Board.kt`: the board and its cells.
- `ui/theme/`: the Material 3 theme (colours, type, shapes, spacing). `ui/preview/ThemePreviews.kt`: the preview matrix.

## Design of the game (`game/Game.kt`)

- `enum class Player { X, O }`.
- `sealed interface Outcome` with `data class Playing(val turn: Player)`, `data class Won(val winner: Player, val line: List<Int>)`
  and `data object Draw`.
- Cells are numbered 0 to 8, row by row. `WinningLines`: the 3 rows, 3 columns and 2 diagonals.
- `data class Game(val cells: List<Player?>)`: an immutable value. `val outcome` is computed from the cells in the
  class body (not stored separately). `fun play(index: Int): Game` returns a new Game, or the same Game unchanged
  if the game is over, the cell is taken or the index is off the board.
- The turn is computed: X when both players have the same number of marks, otherwise O.
- Saving: a Bundle cannot hold a Game, so `Game.toBoardString()` writes nine characters (`X`, `O`, `-`) and
  `gameFromBoardString(text): Game?` reads them back, or returns `null` for bad text.

## Kotlin rules

- No `!!`. Handle the null or change the type.
- Models are data classes with `val`s; closed sets are `enum` or `sealed`. A `when` over them has no `else`.
- No `GlobalScope`, `runBlocking` or threads. This app needs no coroutines.
- No mutable state in an `object`. Errors are values or specific exceptions, never swallowed.

## State rules

- The whole game is one `Game` value in `GameScreen`:
  `rememberSaveable(stateSaver = GameSaver) { mutableStateOf(Game()) }`, where `GameSaver` uses `toBoardString` /
  `gameFromBoardString`. It survives rotation and process death. A plain `remember` is a bug here.
- State is hoisted: `GameScreen` owns it. `GameContent`, `Board` and `Cell` take values and lambdas only.
- No ViewModel (that is lecture 7).

## UI rules

- Colours, type and shapes come from `MaterialTheme` only. No `Color(0x…)` and no `fontSize = …sp` outside `ui/theme/`.
  X uses `primary`, O uses `tertiary`; the winning cells use `primaryContainer` or `tertiaryContainer`.
- Spacing comes from `MaterialTheme.spacing` (`ui/theme/Spacing.kt`). A dp literal only for the size of a thing,
  and only in `ui/theme/`.
- The marks X and O are vector drawables (`res/drawable/ic_mark_x.xml`, `ic_mark_o.xml`) drawn with `Icon`, so they
  grow with the cell, not with the font size.
- The board is square and fits the space it gets: `aspectRatio(1f, matchHeightConstraintsFirst = true)`, at most
  480 dp wide. It must fit in landscape.
- Every user-facing string is in `res/values/strings.xml`, with its Hebrew in `res/values-he/strings.xml`.
  The marks X and O are not translated.
- `start` and `end`, never `left` and `right`.
- Modifier order: size, then `clickable`, then the inner `padding`. Every touch target is at least 48 dp.
- Every cell has a content description from a string resource ("Row 1, column 2, X").
- Every component has `@ThemePreviews` (light, dark, Hebrew, font 200%, small phone, landscape, tablet).
  Step 3 builds the components; step 4 adds `ThemePreviews.kt` and the previews for all of them.

## Never

- XML layouts, Fragments, AppCompat, View Binding, a second Activity.
- `androidx.compose.material` (Material 2).
- Libraries, permissions or features that are not in `SPEC.md`: no AI opponent, no scores, no Firebase.
- Hard-coded strings, colours or versions.
- Committing `local.properties`, `.idea/`, keystores, `google-services.json` or keys.
- Writing the whole app in one session. Each partner builds only their own step (REVIEW_LOG 1).
- Editing a step that belongs to the other partner, unless the prompt asks for it.

## Done means

- `./gradlew assembleDebug` and `./gradlew test` pass, and the app was run on the emulator.
- A green build is not a running app: after any change to the manifest or the Gradle files, launch the app before
  you commit (step 2: the manifest had no Activity, REVIEW_LOG 6).
- Never commit files you have not read. A new project or template is committed only after `./gradlew assembleDebug`
  passes on it (step 2: the template had half-written build files, REVIEW_LOG 5).
- You listed every file you changed and flagged anything that is not in `SPEC.md`.

## When unsure

Ask. Do not guess. Before advice about the computer (emulator, SDK, Gradle errors), ask for the facts first:
the chip, the OS, the exact error (REVIEW_LOG 3).

---

## Team plan: who does what

Each partner works from their **own computer, with their own git identity**. Never commit for the other partner.
Before the first commit on a computer, check that `git config user.email` is the partner's GitHub email; if it is
empty, ask, never commit with a default (REVIEW_LOG 4).
Before a plan is used, check its balance: each partner has two code steps of similar size and an equal share of
the review log and the submission (REVIEW_LOG 2).
Before you start a step: `git pull`. When it is done: commit it and push. One step at a time, in order,
so there are no conflicts. Commit messages start with the step: `Step 2: game rules and tests`.

Claude: before you start, ask which partner you are working with, and work only on that partner's open step.
At the end of every step, help that partner write their `REVIEW_LOG.md` entries (step 5) from what went wrong.

| Step | Owner | What | Done when |
|------|-------|------|-----------|
| 1 | Liron | `SPEC.md` and `CLAUDE.md`, committed before any code. | Pushed. Rom is a collaborator on the repo. |
| 2 | Rom | The project and the rules: Android Studio template, `game/Game.kt`, `GameTest.kt`, the theme files. | `./gradlew test` green; Rom can explain `play` and the outcome. |
| 3 | Liron | The screen: `game/GameScreen.kt`, `game/Board.kt`, the X and O drawables, English strings, `MainActivity`. | Acceptance 1 to 6 pass on the emulator. |
| 4 | Rom | Hebrew and the preview matrix: `values-he/strings.xml`, `ThemePreviews.kt`, previews on every component, and fixing what they show. | Acceptance 7 passes in the previews and on the emulator. |
| 5 | Both | `REVIEW_LOG.md`: each partner at least 2 real mistakes of the agent, from their own steps (4 or more in total). | Every entry has the five fields, and its rule is in this file. |
| 6 | Both | Rom: `README.md` and `AI_DECLARATION.md`. Liron: the screen recording, its link in the README, the lecturer invited, the tag `a1`. | `git tag a1` is pushed on the submitted commit. |

### Step 2 · Rom

1. `git clone` the repo. Android Studio › New Project › **Empty Activity**. Name `Tic Tac Toe`, package
   `com.colman.tictactoe`, save location: the cloned folder. Run it once: "Hello Android!".
   Commit: `Step 2: Empty Activity template`.
2. Plan mode (Shift+Tab): *"Read SPEC.md and CLAUDE.md. Plan step 2: game/Game.kt and GameTest.kt as in 'Design of
   the game'. Do not write code yet."* Read the plan, push back on anything that breaks a rule.
3. *"Write the tests in GameTest first and show them to me: new game, turns, taken cell, off the board, every
   winning line, a draw, no moves after the end, the board string round trip. Then implement Game.kt and run
   ./gradlew test."* Check every assert against `SPEC.md` before the code is written.
4. *"Add the theme in ui/theme/: Color.kt (light and dark schemes, every surface container role set), Theme.kt
   (TicTacToeTheme, no dynamic colour), Spacing.kt (4 8 12 16 24 32 and BoardMaxSize = 480.dp), Shape.kt."*
5. Commit: `Step 2: game rules, tests and theme`. Push.

### Step 3 · Liron

1. Plan mode: *"Read SPEC.md and CLAUDE.md. Plan step 3: GameScreen (state with rememberSaveable and GameSaver),
   GameContent, Board and Cell, the two mark drawables and the English strings. Do not write code yet."*
2. *"Implement the plan. MainActivity shows GameScreen inside TicTacToeTheme and a Scaffold. Run ./gradlew assembleDebug."*
3. Run it: acceptance 1 to 6, including rotation mid-game and after a win. Commit: `Step 3: game screen`. Push.

### Step 4 · Rom

Read `docs/lecture-04-checklist.md` first: it is what lecture 4 grades.

1. *"Add ui/preview/ThemePreviews.kt (light, dark, Hebrew, font 200%, 320 dp phone, landscape, tablet) and put
   @ThemePreviews on GameContent (new game, mid-game, X wins, draw), Board and Cell. Every preview wraps the
   component in TicTacToeTheme { Surface { … } } and is private."*
2. *"Add res/values-he/strings.xml with the Hebrew for every string in values/strings.xml, with the same
   placeholders. Do not translate mark_x and mark_o. List any string where you were unsure of the wording."*
3. *"Turn on per-app language: androidResources { generateLocaleConfig = true } in app/build.gradle.kts, and
   app/src/main/res/resources.properties with unqualifiedResLocale=en-US."*
4. *"Remove what the template left and we do not use: res/values/colors.xml (purple colours), the commented-out
   styles and the fontSize overrides in ui/theme/Type.kt (use Material's default Typography()). Then
   ./gradlew assembleDebug and test."* (`.idea/` is already out of git.)
5. Open every preview. Fix what is cut off, unreadable or not mirrored. Run on the emulator in Hebrew
   (`adb shell cmd locale set-app-locales com.colman.tictactoe --locales he`), dark mode and font 200%
   (`adb shell cmd uimode night yes && adb shell settings put system font_scale 2.0`) and landscape.
   Undo: `--locales en-US`, `night no`, `font_scale 1.0`.
6. Commit: `Step 4: Hebrew, previews and cleanup`. Push.

### Step 5 · Both

**Status:** Liron's entries are done (1 to 4 in `REVIEW_LOG.md`). **Rom: add yours, at least 2, numbered from 5.**
Claude, when you work with Rom: read `REVIEW_LOG.md` first, then help Rom write her own entries from real mistakes
in her steps (2 and 4). Do not invent any. Candidates that really happened in step 2:

- The template commit left the build files half-written: `settings.gradle.kts` had no `include(":app")`, the root
  `plugins` block was empty, `app/build.gradle.kts` had no Compose plugin or dependencies, `gradlew` was not
  executable (fixed in commit `839dca6`).
- `AndroidManifest.xml` had a self-closing `<application />` with no `MainActivity`: the build passed but the app
  could not launch. Liron found it on the emulator; Rom fixed it in commit `66d8658`. Its rule is already in
  Done means ("a green build is not a running app").

Ask Rom which of these she saw happen and how she noticed, and add anything that goes wrong in step 4. Rom writes
or approves every entry; each one gets its rule in this file.

Every mistake you caught in your own steps (a wrong API, a hard-coded string, state lost on rotation, a test that
tests nothing…) gets an entry in `REVIEW_LOG.md`, written by you:

```
## 1 · <short title>
- **Generated:** what the agent wrote, and where.
- **Why wrong:** which rule or SPEC line it breaks.
- **Found by:** how you noticed (review, preview, rotation, a test).
- **Fix:** what you changed.
- **Rule:** the line you added to CLAUDE.md so it does not happen again.
```

### Step 6 · Both

- Rom: `README.md` (what it is, how to run it, how to run the tests, the video link) and `AI_DECLARATION.md`.
- Liron: a 1 to 3 minute screen recording (a turn, a win, a draw, Play again, rotation, Hebrew), uploaded as an
  unlisted link (not the file in git). The lecturer invited to the private repo.
- Both: fill in the course AI declaration form, and practise explaining every file to each other without the agent.
- Last: `./gradlew assembleDebug` on a clean clone, then `git tag a1 && git push origin a1`.
