package com.personal.peritafield.core.common

import kotlin.coroutines.cancellation.CancellationException

/**
 * Como runCatching, pero deja pasar la cancelación de corrutinas.
 * Si no, cancelar una captura o una grabación se confundiría con un error.
 */
inline fun <T> runCatchingCancellable(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(e)
    }
