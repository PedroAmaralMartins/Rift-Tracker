package com.rifttracker.loltracker.core.network

import kotlinx.coroutines.CancellationException
import okio.IOException
import retrofit2.HttpException

@Suppress("TooGenericExceptionCaught")
suspend fun <T> safeApiCall(apiCall: suspend () -> T): NetworkResult<T> {
    return try {
        NetworkResult.Success(data = apiCall())
    } catch (e: HttpException) {
        NetworkResult.Error(
            message = e.message() ?: "Erro HTTP desconhecido",
            code = e.code()
        )
    } catch (e: IOException) {
        NetworkResult.Error(message = e.message ?: "Falha de conexão. Verifique a internet.")
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        NetworkResult.Error(message = "Erro Inesperado: ${e.localizedMessage}")
    }
}
