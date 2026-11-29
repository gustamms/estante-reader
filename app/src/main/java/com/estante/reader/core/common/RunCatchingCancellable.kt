package com.estante.reader.core.common

import kotlinx.coroutines.CancellationException

/**
 * [runCatching] that rethrows coroutine cancellation. A cancelled job must not be
 * reported as a failure, or cleanup written for errors runs for a newer request.
 */
inline fun <T> runCatchingCancellable(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        Result.failure(error)
    }
