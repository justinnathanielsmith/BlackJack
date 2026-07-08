# Audit Report

## Static Analysis Report
* **LongMethod in `GameEventHandling.kt`:** The `handleGameEvent` function exceeded the maximum allowed length (30 lines), violating the Detekt `LongMethod` rule. Long methods are harder to read, maintain, and test, often violating the Single Responsibility Principle.
* **UnnecessaryParentheses in `PlayingCard.kt`:** Redundant parentheses were found around conditions, which adds visual noise and violates standard Kotlin idioms.
* **UnusedPrivateProperty in `PlayingCard.kt`:** Private properties `FLIP_DURATION_MS` and `FLIP_POP_SCALE` were unused, cluttering the code and wasting memory/namespace.
* **MaxLineLength in `CardFountainOverlay.kt` & `FakeLeaderboardRepositoryTest.kt`:** Lines exceeded the maximum allowed line length. Overly long lines require horizontal scrolling and reduce code readability.
* **Unnecessary safe call in `ScoreKeeperTest.kt`:** The safe call operator (`?.`) was used on a non-null receiver type `ScoreBreakdown`, indicating potentially misunderstood nullability contracts and adding unnecessary branching overhead.

## The "Spotless" Fix
The codebase has been refactored and formatted to address these issues. Changes include:
* Extracted helper functions (`playMatch`, `playMismatch`, `playTheNuts`, `playWin`, `playLose`) from `handleGameEvent` in `GameEventHandling.kt` to reduce its length and complexity.
* Removed unused properties `FLIP_DURATION_MS` and `FLIP_POP_SCALE` in `PlayingCard.kt`.
* Removed unnecessary parentheses in `PlayingCard.kt`.
* Wrapped long comments in `CardFountainOverlay.kt` and `FakeLeaderboardRepositoryTest.kt` to respect maximum line length limits.
* Replaced unnecessary safe calls (`?.`) with standard calls (`.`) in `ScoreKeeperTest.kt`.
* Ran `./gradlew spotlessApply` to enforce consistent formatting across the codebase.

## Recommended Detekt Rule
To prevent long methods like `handleGameEvent` from creeping back into the codebase, consider adding or fine-tuning the `LongMethod` rule in your `detekt-config.yml`. Additionally, since long `when` statements in Compose are common triggers for this, you could configure Detekt to ignore long methods when they are primarily composed of single `when` expressions, or lower the threshold to enforce extraction earlier:

```yaml
complexity:
  LongMethod:
    active: true
    threshold: 25 # Lower from default to encourage smaller, more composable functions
    ignoreAnnotated: ['Composable'] # If you want to allow complex UI builders
```

## Composition Optimization
* Ensure that high-frequency animations (like `withFrameNanos`) do not perform unnecessary allocations. Utilizing index-based loops over iterators prevents `Iterator` allocations inside hot execution paths.
* Compose state reads should be deferred when possible to avoid unnecessary recomposition passes. By wrapping animation states into stable derived states, you reduce the surface area of recomposition down to the layout or draw phases.
