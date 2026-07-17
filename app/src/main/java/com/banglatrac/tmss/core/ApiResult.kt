package com.banglatrac.tmss.core

sealed class ApiResult<out T> {
    data class Success<out T>(val response: T) : ApiResult<T>()
    data class Error<out T>(val message: String?, val errorCode: Int? = -10000) : ApiResult<T>()
    data class Logout(val message: String, val code: Int) : ApiResult<Nothing>()
    data class Maintenance(val message: String, val code: Int) : ApiResult<Nothing>()
    data class Offline(val message: String = "No internet connection available") : ApiResult<Nothing>()
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(response))
    is ApiResult.Error -> ApiResult.Error(message, errorCode)
    is ApiResult.Logout -> this
    is ApiResult.Maintenance -> this
    is ApiResult.Offline -> this
}
