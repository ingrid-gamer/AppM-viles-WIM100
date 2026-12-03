package com.example.appsemestral.data.remote

sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(val message: String, val cause: Throwable? = null) : NetworkResult<Nothing>
}

internal fun Throwable.toNetworkMessage(): String = when (this) {
    is java.net.UnknownHostException -> "No hay conexión con el servidor. Se conservaron los datos locales."
    is java.net.SocketTimeoutException -> "El servidor tardó demasiado en responder. Se conservaron los datos locales."
    else -> message?.takeIf { it.isNotBlank() } ?: "No se pudo completar la operación remota."
}
