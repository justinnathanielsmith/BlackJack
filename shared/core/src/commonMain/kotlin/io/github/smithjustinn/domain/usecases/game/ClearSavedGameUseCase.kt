package io.github.smithjustinn.domain.usecases.game

import co.touchlab.kermit.Logger
import dev.zacsweers.metro.Inject
import io.github.smithjustinn.domain.repositories.GameStateRepository
import kotlin.coroutines.cancellation.CancellationException

/**
 * Usecase to clear the saved game state.
 */
@Inject
open class ClearSavedGameUseCase(
    private val gameStateRepository: GameStateRepository,
    private val logger: Logger,
) {
    open suspend operator fun invoke(): Result<Unit> =
        try {
            gameStateRepository.clearSavedGameState()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.e { "Failed to clear saved game state via use case" }
            Result.failure(e)
        }
}
