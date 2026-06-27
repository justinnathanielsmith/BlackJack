1. **Fix Logger Vulnerabilities.**
   - Change `logger.e(e) { ... }` (and similar like `logger.w(e)`, `logger.d(e)`) to `logger.e { ... }` in all files to stop leaking sensitive data such as exception objects into Kermit logs.
   - I will use `sed -i` to update the following specific files:
     - `sharedUI/src/androidMain/kotlin/io/github/smithjustinn/services/AndroidAudioServiceImpl.kt`
     - `sharedUI/src/iosMain/kotlin/io/github/smithjustinn/services/IosAudioServiceImpl.kt`
     - `sharedUI/src/jvmMain/kotlin/io/github/smithjustinn/services/JvmAudioServiceImpl.kt`
     - `sharedUI/src/commonMain/kotlin/io/github/smithjustinn/ui/game/DefaultGameComponent.kt`
     - `sharedUI/src/commonMain/kotlin/io/github/smithjustinn/ui/stats/DefaultStatsComponent.kt`
     - `sharedUI/src/commonMain/kotlin/io/github/smithjustinn/ui/root/RootComponent.kt`
     - `sharedUI/src/commonMain/kotlin/io/github/smithjustinn/ui/start/DefaultStartComponent.kt`
     - `shared/core/src/commonMain/kotlin/io/github/smithjustinn/domain/usecases/game/GetSavedGameUseCase.kt`
     - `shared/core/src/commonMain/kotlin/io/github/smithjustinn/domain/usecases/game/SaveGameStateUseCase.kt`
     - `shared/core/src/commonMain/kotlin/io/github/smithjustinn/domain/usecases/game/ClearSavedGameUseCase.kt`
     - `shared/core/src/commonMain/kotlin/io/github/smithjustinn/domain/usecases/stats/SaveGameResultUseCase.kt`
     - `shared/data/src/commonMain/kotlin/io/github/smithjustinn/data/repositories/GameStateRepositoryImpl.kt`
     - `shared/data/src/commonMain/kotlin/io/github/smithjustinn/data/repositories/LeaderboardRepositoryImpl.kt`
     - `shared/data/src/commonMain/kotlin/io/github/smithjustinn/data/repositories/GameStatsRepositoryImpl.kt`
     - `.agent/rules/core-logging.md`

2. **Verify changes using testing script.**
   - Run `./run_tests.sh` to ensure all tests pass and changes didn't introduce regressions.

3. **Complete pre-commit steps to ensure proper testing, verification, review, and reflection are done.**
   - Call `pre_commit_instructions` and follow its steps.

4. **Submit PR.**
   - Use the submit tool with branch name `sentinel/fix-data-leakage` and title `🛡️ Sentinel: [HIGH] Fix Data Leakage`.
