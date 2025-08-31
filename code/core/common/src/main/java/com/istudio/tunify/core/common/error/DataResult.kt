package com.istudio.tunify.core.common.error

sealed class DataResult<out T> {
    data class Success<T>(val data: T) : DataResult<T>()
    data class Error(val error: AppError) : DataResult<Nothing>()
}

inline fun <T> DataResult<T>.getOrNull(): T? = (this as? DataResult.Success)?.data
inline fun <T> DataResult<T>.onSuccess(block: (T) -> Unit): DataResult<T> = apply { if (this is DataResult.Success) block(data) }
inline fun <T> DataResult<T>.onError(block: (AppError) -> Unit): DataResult<T> = apply { if (this is DataResult.Error) block(error) }