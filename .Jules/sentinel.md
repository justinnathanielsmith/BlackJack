# Sentinel's Journal 🛡️

## 2024-05-22: Input Validation Vulnerability in GameArgs

**Type:** Validation
**Severity:** MEDIUM
**Component:** `sharedUI` / `RootComponent`

**Finding:**
Input validation was missing for `GameArgs.pairCount`.
Specifically, Deep Links could inject arbitrary integer values (negative, zero, or excessively large) into the game state via `RootComponent.handleDeepLink`.
While `MemoryGameLogic` might crash or handle empty lists for negative values, passing unchecked inputs to domain objects violates the "Secure by Design" principle.

**Remediation:**
1.  Enforce strict invariants in `GameArgs` using `init { require(...) }`.
2.  Sanitize inputs at the boundary (`handleDeepLink`) using `coerceIn`.

## 2024-05-22: Input Validation Fix in PlayerEconomyRepository

**Type:** Validation
**Severity:** MEDIUM
**Component:** `shared/data` / `PlayerEconomyRepositoryImpl`

**Finding:**
`addCurrency` and `deductCurrency` methods did not validate that the `amount` was non-negative.
This could allow potential exploits where negative amounts were used to manipulate the balance unexpectedly (e.g., deducting a negative amount to increase balance).

**Remediation:**
1.  Added `require(amount >= 0)` checks in both methods.
2.  Added unit tests to verify exceptions are thrown for negative inputs.

## 2024-05-22: Input Validation Fix in ScoringConfig

**Type:** Validation
**Severity:** MEDIUM
**Component:** `shared/core` / `ScoringConfig`

**Finding:**
`ScoringConfig` lacked validation for several parameters (e.g., `potMismatchPenalty`, `timePenaltyPerSecond`, `comboBonusPoints`).
Invalid values (negative bonuses, penalties > 100%) could lead to logic corruption or arithmetic overflows in `MemoryGameLogic` and `ScoringCalculator`.

**Remediation:**
1.  Added strict `require` checks in the `init` block for `potMismatchPenalty` (0.0..1.0) and non-negative values for other fields.
2.  Added unit tests in `ScoringConfigTest` to verify the validation logic.

## 2024-05-22: Input Validation Fix in SavedGame and GameStateMachine

**Type:** Validation
**Severity:** MEDIUM
**Component:** `shared/core` / `SavedGame`, `GameStateMachine`

**Finding:**
`SavedGame` allowed negative `elapsedTimeSeconds`, and `GameStateMachine` allowed negative `initialTimeSeconds`.
This could lead to invalid game states (e.g., starting with negative time in Time Attack mode) if a save file was corrupted or tampered with.

**Remediation:**
1.  Added `require(elapsedTimeSeconds >= 0)` in `SavedGame` init block.
2.  Added `require(initialTimeSeconds >= 0)` in `GameStateMachine` init block.
    3.  Added reproduction test `SecurityReproductionTest` to verify the fix (and then removed it).

## 2026-02-08 - [Seed Injection in Daily Challenge]
**Vulnerability:** Seed and Pair Count Injection via Deep Links
**Learning:** `DAILY_CHALLENGE` mode was intended to be deterministic across all players (same board for everyone), but the implementation allowed overriding the `seed` and `pairCount` through `GameArgs`. This meant a user could force a specific board layout (e.g., an extremely easy one or one already solved) using a Deep Link while still being in `DAILY_CHALLENGE` mode, potentially cheating on leaderboards.
**Prevention:** Enforce domain-specific invariants at the game initialization boundary. For special modes like `DAILY_CHALLENGE`, explicitly ignore or validate external parameters that must be derived from the system's source of truth (like the date-based seed).


## 2024-05-22: Parameter Tampering in BuyItemUseCase

**Type:** Business Logic / Parameter Tampering
**Severity:** MEDIUM
**Component:** `shared/core` / `BuyItemUseCase`

**Finding:**
`BuyItemUseCase` accepted `cost` as a parameter from the UI layer (`DefaultShopComponent`).
This allowed a potential attacker (or a bug in the UI) to purchase items for free or reduced cost by manipulating the `ShopItem` object passed to the use case.

**Remediation:**
1.  Refactored `BuyItemUseCase` to accept only `itemId`.
2.  Injected `ShopItemRepository` into `BuyItemUseCase` to fetch the authoritative price.
3.  Updated `DefaultShopComponent` to pass only `itemId`.

## 2026-02-09 - [Leaderboard Validation Vulnerability]
**Vulnerability:** Input Validation
**Severity:** MEDIUM
**Component:** `shared/core` / `LeaderboardEntry`

**Finding:**
`LeaderboardEntry` lacked input validation, allowing the creation of entries with negative scores, times, moves, or invalid pair counts.
This could lead to a corrupted leaderboard and potential logic errors in the UI or stats calculations.

**Remediation:**
1.  Added `init` block to `LeaderboardEntry` with strict `require` checks.
2.  Validated `pairCount > 0`, `score >= 0`, `timeSeconds >= 0`, and `moves >= 0`.
3.  Verified with unit tests in `LeaderboardEntryTest.kt`.

## 2026-02-09 - [Unauthorized Cosmetic Equipment]
**Vulnerability:** IDOR / Logic Bypass
**Severity:** MEDIUM
**Component:** `shared/core` / `SetActiveCosmeticUseCase`

**Finding:**
`SetActiveCosmeticUseCase` allowed equipping any cosmetic item (theme, skin, music, powerup) without checking if the user actually owned/unlocked it.
This would allow an attacker (or a bug) to bypass the economy system.

**Remediation:**
1.  Updated `SetActiveCosmeticUseCase` to enforce ownership check using `playerEconomyRepository.isItemUnlocked(itemId)`.
2.  Explicitly allowed default items (e.g., `CardBackTheme.GEOMETRIC`) to be equipped even if not in the unlocked list.
3.  Added `SetActiveCosmeticUseCaseSecurityTest` to verify the fix and prevent regression.

## 2026-02-12 - [Denial of Service via Unbounded Pair Count]
**Vulnerability:** Input Validation / DoS
**Severity:** HIGH
**Component:** `shared/core` / `StartNewGameUseCase`

**Finding:**
`StartNewGameUseCase` did not validate `pairCount` when initializing a standard game.
A malicious actor (e.g., via deep link) could request an excessively large `pairCount`, potentially causing a Denial of Service (DoS) due to memory exhaustion or creating an unwinnable game state (since max unique pairs is 26).

**Remediation:**
1.  Enforced strict range check `require(pairCount in 1..26)` in `StartNewGameUseCase`.
2.  Defined `MAX_PAIR_COUNT = 26` constant based on available card assets.
3.  Verified with unit tests in `GameUseCasesTest`.

## 2026-02-13 - [Daily Challenge Result Validation]
**Vulnerability:** Input Validation
**Severity:** MEDIUM
**Component:** `shared/data` / `DailyChallengeRepositoryImpl`

**Finding:**
`DailyChallengeRepositoryImpl.saveChallengeResult` lacked input validation, allowing the storage of negative scores, time, or moves, or non-positive dates.
While higher-level logic might enforce these constraints, direct calls to the repository (e.g., from future features or compromised components) could corrupt the daily challenge history.

**Remediation:**
1.  Added strict `require` checks in `saveChallengeResult`: `score >= 0`, `timeSeconds >= 0`, `moves >= 0`, `date > 0`.
2.  Verified with reproduction test `DailyChallengeRepositorySecurityTest.kt`.

## 2026-02-15 - [Seed Injection via Deep Link in Daily Challenge]
**Type:** Validation
**Severity:** MEDIUM
**Component:** `sharedUI` / `GameArgs`, `DeepLinkUtils`

**Finding:**
It was possible to inject a specific seed into the `DAILY_CHALLENGE` mode using a deep link (e.g. `memorymatch://game?mode=DAILY_CHALLENGE&seed=12345`). This bypasses the intended deterministic nature of the daily challenge, potentially allowing users to practice or share specific "easy" seeds and compromise leaderboards.

**Remediation:**
1. Added validation in `GameArgs` to throw an exception if a non-null seed is provided when the mode is `GameMode.DAILY_CHALLENGE`.
2. Modified `DeepLinkUtils.parseDeepLink` to set the parsed seed to `null` if the mode is `GameMode.DAILY_CHALLENGE`.
3. Verified via tests in `GameArgsTest` and `DeepLinkUtilsTest`.

## 2026-02-14 - [Score Manipulation via Negative Time]
**Vulnerability:** Input Validation / Score Manipulation
**Severity:** MEDIUM
**Component:** `shared/core` / `ScoringCalculator`

**Finding:**
`ScoringCalculator.applyFinalBonuses` allowed negative `elapsedTimeSeconds`, and `calculateMatchUpdate` allowed negative `matchesFound`.
A malicious actor or a bug in the time tracking logic could inject negative values, causing the scoring formula (e.g., `pairCount * bonus - time * penalty`) to add points instead of subtracting them, leading to artificially inflated scores.

**Remediation:**
1.  Added strict `require(elapsedTimeSeconds >= 0)` in `applyFinalBonuses`.
2.  Added strict `require(matchesFound >= 0)` in `calculateMatchUpdate`.
3.  Verified with reproduction test `ScoringCalculatorReproductionTest.kt`.

## 2026-02-16 - [Missing Validation in Score Breakdown]
**Vulnerability:** Input Validation
**Severity:** MEDIUM
**Component:** `shared/core` / `ScoreBreakdown`

**Finding:**
`ScoreBreakdown` lacked input validation for many of its properties (`basePoints`, `comboBonus`, `doubleDownBonus`, `timeBonus`, `moveBonus`, `dailyChallengeBonus`), allowing the creation of a breakdown with negative values. While `totalScore` and `earnedCurrency` were validated, negative intermediate bonus points could lead to invalid states, corrupt stats, and potential logic bypasses during score serialization or display logic.

**Remediation:**
1.  Added strict `require` checks in `ScoreBreakdown` init block for all sub-scores (`>= 0`).
2.  Verified with unit tests in `ScoreBreakdownTest.kt`.

## 2024-05-23 - [GameArgs Negative Seed Vulnerability]

**Type:** Validation
**Severity:** MEDIUM
**Component:** `sharedUI` / `GameArgs`

**Finding:**
Deep links allowing custom seeds must strictly validate that the seed is non-negative. Permitting arbitrary negative seeds via deep link allows bypassing randomness logic, leading to unfair high scores or predictable leaderboards.

**Remediation:**
1. A `require(seed >= 0)` constraint was added to `GameArgs`.

## 2024-05-30 - [Data Leakage and Swallowing CancellationException in UseCases]

**Learning:** When handling exceptions within Kotlin Coroutines (e.g., in UseCases), using `runCatching` on blocks that execute suspend functions is dangerous because it catches and swallows `kotlin.coroutines.cancellation.CancellationException`, which breaks structured concurrency. Additionally, passing exception objects directly to Kermit loggers (e.g., `logger.e(e) { "Message" }`) can inadvertently leak sensitive data (PII or secrets) into production logs if the exception contains such information in its message or stack trace.

**Component:** `shared/core` / UseCases (`SaveGameStateUseCase`, `ClearSavedGameUseCase`, `SaveGameResultUseCase`)

**Action:**
1. Replaced `runCatching` blocks with standard `try-catch` blocks.
2. Explicitly caught and re-threw `CancellationException`.
3. Handled other exceptions securely by logging the error message using only the lambda block without capturing the exception object (e.g., `logger.e { "Message" }`).
