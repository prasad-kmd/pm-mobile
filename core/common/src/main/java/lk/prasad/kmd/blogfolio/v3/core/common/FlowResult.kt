package lk.prasad.kmd.blogfolio.v3.core.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Wraps a Flow emission in the Result sealed type.
 */
fun <T> Flow<T>.asResult(): Flow<Result<T>> =
    this.map<T, Result<T>> { Result.Success(it) }
        .catch { emit(Result.Error(it)) }
