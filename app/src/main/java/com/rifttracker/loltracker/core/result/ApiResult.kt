package com.rifttracker.loltracker.core.result

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    object NotFound : ApiResult<Nothing>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.NotFound -> ApiResult.NotFound
    is ApiResult.Error -> this
}

suspend inline fun <T, R> ApiResult<T>.flatMapSuspend(
    transform: suspend (T) -> ApiResult<R>
): ApiResult<R> = when (this) {
    is ApiResult.Success -> transform(data)
    is ApiResult.NotFound -> ApiResult.NotFound
    is ApiResult.Error -> this
}
