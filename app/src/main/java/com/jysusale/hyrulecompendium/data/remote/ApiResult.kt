package com.jysusale.hyrulecompendium.data.remote

import com.google.gson.JsonParseException
import com.jysusale.hyrulecompendium.data.remote.model.ApiEnvelope
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class HttpError(val statusCode: Int) : ApiResult<Nothing>
    data object NetworkError : ApiResult<Nothing>
    data object InvalidResponse : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(
    request: suspend () -> ApiEnvelope<T>
): ApiResult<T> {
    return try {
        val data = request().data ?: return ApiResult.InvalidResponse
        ApiResult.Success(data)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (httpException: HttpException) {
        ApiResult.HttpError(httpException.code())
    } catch (_: IOException) {
        ApiResult.NetworkError
    } catch (_: JsonParseException) {
        ApiResult.InvalidResponse
    }
}
