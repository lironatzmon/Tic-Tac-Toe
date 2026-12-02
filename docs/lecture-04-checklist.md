# Lecture 4 checklist for Tic Tac Toe

What lecture 4 (Compose UI basics) teaches, and what grading "code written the way it was taught in class"
(25 points) will look for. Each line names the slide it comes from and where it applies in this app.
If this file and the slides disagree, the slides win.

## The UI checklist (slide 33): every check must pass

| # | Check | In this app |
|---|-------|-------------|
| 1 | Colours only from `MaterialTheme` | `Color(0x…)` only in `ui/theme/Color.kt`. X `primary`, O `tertiary`, winners `primaryContainer` / `tertiaryContainer`. |
| 2 | Spacing and sizes from tokens; no fixed height on text | `MaterialTheme.spacing.*`; the only dp literals are in `ui/theme/` (`BoardMaxSize`). |
| 3 | Every string in resources, with its Hebrew | `values/strings.xml` and `values-he/strings.xml`, the same keys and placeholders. |
| 4 | Material 3 imports only | `androidx.compose.material3`, never `androidx.compose.material`. |
| 5 | Modifier order: size, clickable, then padding | `Cell`: `fillMaxSize`, `minimumInteractiveComponentSize`, `clip`, `background`, `clickable`, `padding`. |
| 6 | `start`/`end`, arrows that mirror | No `left`/`right`, no `absolutePadding`. The marks are symmetric, so they do not need `autoMirrored`. |
| 7 | Touch targets at least 48 dp | Cells use `minimumInteractiveComponentSize`; `Button` is 48 dp by default. |
| 8 | Every component has `@ThemePreviews` | `GameContent` (new, mid-game, X wins, draw), `Board`, `Cell`. |

## Thinking in Compose (slides 8-18)

- A composable describes the screen from state; nobody calls `setText` (slide 8).
- Four rules (slide 11): emits UI and returns `Unit`, named like a noun; may run many times, so keep it fast;
  no side effects in the body; data in as parameters, events out as lambdas, `modifier` is the first optional parameter.
- `Column`, `Row`, `Box`; hide something with an `if`, not visibility (slide 13).
- `Arrangement` along the main axis, `Alignment` across it, `weight(1f)` for the space that is left (slide 14).
- `dp` for space, `sp` for text, never a fixed height on text (slide 16).

## Look and feel (slides 20-28)

- Components ask for colour roles, not hex values. Light and dark schemes, every surface container role set,
  dynamic colour off (slides 20-21).
- Spacing is a `CompositionLocal`: `staticCompositionLocalOf`, provided in the theme, read as `MaterialTheme.spacing` (slide 22).
- Strings: placeholders (`%1$s`), never a sentence glued together in Kotlin; plurals for counts (slide 23).
  What the user typed is data, not a resource. Our marks X and O are `translatable="false"`.
- Hebrew: `values-he/strings.xml`, and per-app language with `generateLocaleConfig = true` and
  `res/resources.properties` (`unqualifiedResLocale=en-US`) (slide 24).
- Previews: one multipreview annotation `@ThemePreviews` (light, dark, Hebrew, font 200%, 320 dp phone, tablet;
  we add landscape). Each preview wraps the component in the app's theme and a `Surface` (slide 25).
- Icons are vector drawables in `res/drawable`. Next to text that says the same thing: `contentDescription = null`.
  On its own: a description from a string resource, never "icon" (slide 26).
- Tablet: the content has a max width and is centred; the screen decides it, not the component (slide 28).

## State (slides 48-56)

| Value | How long it must live | API |
|-------|----------------------|-----|
| The game (board, turn, result) | Across rotation and process death | `rememberSaveable(stateSaver = GameSaver)`: the Bundle holds a 9-character String, not the Game (slide 53, bug 4). |
| Turn and result | Computed from the board | `Game.outcome`, never stored separately. |

- Never a `mutableStateOf` without `remember` (bug 1). `remember` alone loses the game on rotation (bug 2).
- `rememberSaveable` holds only Bundle types: save a String or an id, never an object (bug 4).

## Verify (slides 60-62)

- Check every preview against `SPEC.md` acceptance 7.
- On the emulator: dark and font 200%: `adb shell cmd uimode night yes && adb shell settings put system font_scale 2.0`.
- Hebrew for this app only: `adb shell cmd locale set-app-locales com.colman.tictactoe --locales he`.
- Layout Inspector: every cell is one clickable node of at least 48 dp.
- Explain without the agent: read `Cell`'s modifier chain aloud from the outside in, and say why the game is saved
  as a String.

## REVIEW_LOG.md (slide 37)

Five fields per entry: **Generated**, **Why wrong**, **Found by**, **Fix**, **Rule**. The rule goes into `CLAUDE.md`.
