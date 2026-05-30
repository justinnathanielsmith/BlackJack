package io.github.smithjustinn.domain.usecases.game

import co.touchlab.kermit.Logger
import dev.zacsweers.metro.Inject
import io.github.smithjustinn.domain.models.MemoryGameState
import io.github.smithjustinn.domain.repositories.GameStateRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Usecase to save the current game state.
 */
@Inject
open class SaveGameStateUseCase(
    private val gameStateRepository: GameStateRepository,
    private val logger: Logger,
) {
    open suspend operator fun invoke(
        state: MemoryGameState,
        elapsedTimeSeconds: Long,
    ): Result<Unit> =
        try {
            gameStateRepository.saveGameState(state, elapsedTimeSeconds)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e { "Failed to save game state via use case" }
            Result.failure(e)
        }
}
