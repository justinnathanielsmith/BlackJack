# Static Analysis and Formatting Report

## Static Analysis Report (Detekt Smells)
- **LongMethod (`handleGameEvent` in `GameEventHandling.kt`)**: The function had grown beyond the 30-line threshold. Long methods are harder to read, test, and maintain. Breaking this down into smaller, focused methods (`handlePlayEvent`, `handleVibrateEvent`) improves readability and adheres to the Single Responsibility Principle.
- **UnnecessaryParentheses (in `PlayingCard.kt`)**: Extraneous parentheses around boolean conditions add noise to the code. Removing them makes the logical expression cleaner and aligns with Kotlin idioms.
- **UnusedPrivateProperty (`FLIP_DURATION_MS` and `FLIP_POP_SCALE` in `PlayingCard.kt`)**: Dead code increases confusion for future maintainers. Removing these variables reduces cognitive load and cleans up the file.
- **MaxLineLength (in `CardFountainOverlay.kt` and `FakeLeaderboardRepositoryTest.kt`)**: Lines exceeding 120 characters are difficult to read on smaller screens or in side-by-side diffs. Breaking them into multiple lines improves code readability.

## The "Spotless" Fix
- Refactored `handleGameEvent` to delegate to `handlePlayEvent` and `handleVibrateEvent`.
- Removed unnecessary parentheses in boolean logic.
- Removed unused private properties.
- Wrapped long comments to fit within the 120-character limit.
- Used `./gradlew spotlessApply` to automatically format all files.

## Recommended Detekt Rule
To prevent long UI event handler functions from accumulating over time, I recommend enforcing a strict limit on cyclomatic complexity specifically for event handlers, or adding a custom rule to ensure `when` blocks don't become catch-alls for too many branches. However, for a simple `detekt-config.yml` tweak, ensure `LongMethod` continues to enforce limits even on UI routing code (as it did here).

```yaml
complexity:
  LongMethod:
    active: true
    threshold: 30
    # Continue excluding pure UI components if needed, but ensure logic/event handlers are checked
```