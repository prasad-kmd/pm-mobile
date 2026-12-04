package lk.prasad.kmd.blogfolio.v3.core.common

/**
 * A generic wrapper for data layer results.
 * Replaces direct exception throwing with a sealed type.
 */
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Throwable, val message: String? = exception.localizedMessage) : Result<Nothing>
    data object Loading : Result<Nothing>
}

/**
 * Map a [Result] to another type, preserving error/loading states.
 */
inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Error -> this
    is Result.Loading -> this
}

/**
 * Get the data or null if not success.
 */
fun <T> Result<T>.getOrNull(): T? = when (this) {
    is Result.Success -> data
    else -> null
}

/**
 * Get the data or a default value.
 */
fun <T> Result<T>.getOrElse(default: T): T = when (this) {
    is Result.Success -> data
    else -> default
}
