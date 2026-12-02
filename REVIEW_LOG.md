# Review log

Things the agent got wrong, how we noticed, and how we fixed them. Each entry ends with the rule we added to
`CLAUDE.md` so it does not happen again.

## 1 · The agent started building the whole app alone (Liron, step 1)

- **Generated:** in the first session (step 1), after `SPEC.md` was written, the agent went on by itself: the Gradle
  setup, the theme, `Game.kt` and its tests, all from one computer and one git identity, before we had decided how
  to split the work between the two of us.
- **Why wrong:** A1 is a pair assignment. Both partners have to build part of the app, commit it from their own
  account and be able to explain every line. Code that one agent wrote in one go is code neither of us owns.
- **Found by:** Liron, reading what the agent was doing, before anything was pushed. She stopped it: "start over,
  this is a mess".
- **Fix:** Liron had the agent throw the work away (nothing had reached GitHub) and start again from an empty repo,
  with a team plan in `CLAUDE.md`: six steps, an owner for each, and the prompts for every step, so Rom's Claude
  reads her part by itself. Every partner commits and pushes from their own computer and account.
- **Rule:** `CLAUDE.md`, Never: writing the whole app in one session; each partner builds only their own step.
  Team plan: the agent asks which partner it works with and works only on that partner's open step.

## 2 · The work plan was not split equally (Liron, step 1)

- **Generated:** the agent's first team plan gave Liron steps 1, 3 and half of 5 and 6, and Rom steps 2, 4 and the
  other halves. Step 3, the whole game screen with the theme, was by far the biggest code step, and it was Liron's.
- **Why wrong:** the assignment is graded for the pair, and both partners must be able to explain the code they
  wrote. An uneven plan means one partner writes most of the app and owns most of it.
- **Found by:** Liron asked the agent directly: "did you split it equally?". The agent checked its own table and
  admitted it had not.
- **Fix:** the plan was rebalanced before any code: the theme moved from step 3 to Rom's step 2, so each partner has
  two code steps of similar size (Rom: rules and theme, then Hebrew and previews; Liron: spec and rules file, then
  the screen) and an equal share of steps 5 and 6.
- **Rule:** `CLAUDE.md`, Team plan: before a plan is used, check its balance: each partner has two code steps of
  similar size and an equal share of the review log and the submission.

## 3 · Emulator advice from a guess about the computer (Liron, setup)

- **Generated:** when Liron's emulator (`Medium Phone API 37`, `x86_64`) seemed not to start, the agent wrote that
  `x86_64` was "probably the problem" on a Mac, and told her to create a new emulator with an `arm64-v8a` image.
  It assumed an Apple-chip Mac without knowing which Mac she had.
- **Why wrong:** Liron's MacBook Pro 2019 has an Intel Core i7. On Intel, `x86_64` is the right image and an
  `arm64` image would not run at all. And the emulator was not broken: it was in its first, slow boot.
- **Found by:** Liron checked  › About This Mac (Processor: Intel Core i7) and sent a screenshot of the emulator on
  the Google boot screen.
- **Fix:** kept the `x86_64` emulator and waited for the first boot to finish. It reached the home screen, and the
  rotate button worked.
- **Rule:** `CLAUDE.md`, When unsure: before advice about the computer (emulator, SDK, Gradle errors), ask for the
  facts first (chip, OS, the exact error); do not guess.

## 4 · A commit under the wrong git identity (Liron, before step 3)

- **Generated:** commit `784f7b1` ("Step 2: note for Rom, MainActivity missing from the manifest"). The agent
  committed without checking `git config` first. Git had no name or email set on Liron's Mac, so the commit went out
  as `Liron Atzmon <liron@Lirons-MacBook-Pro.local>`, an address GitHub does not link to her account.
- **Why wrong:** `CLAUDE.md`, Team plan: each partner works from their own computer, with their own git identity.
  A commit GitHub cannot link to Liron does not show as her work in the repo.
- **Found by:** review. At the start of step 3 Liron told the agent to commit in her name; it checked `git log` and
  saw the `@Lirons-MacBook-Pro.local` address on its own earlier commit.
- **Fix:** `user.name` set to "Liron Atzmon" and `user.email` to her GitHub email, first for this repo, then with
  `--global`. The step 3 commit `6112f64` and every later one are linked to her account. `784f7b1` was already
  pushed, so it stays as it is.
- **Rule:** `CLAUDE.md`, Team plan: before the first commit on a computer, check that `git config user.email` is the
  partner's GitHub email; if it is empty, ask, never commit with a default.
