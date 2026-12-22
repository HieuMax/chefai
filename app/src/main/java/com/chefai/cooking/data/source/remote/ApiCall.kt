package com.chefai.cooking.data.source.remote

import com.chefai.cooking.data.source.remote.backend.ErrorResponseDto
import com.chefai.cooking.domain.model.common.AppErrorKind
import com.chefai.cooking.domain.model.common.AppException
import com.google.firebase.FirebaseNetworkException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

private val errorJson = Json { ignoreUnknownKeys = true }

/** Runs a network operation and maps every failure to an [AppException]; cancellation passes through. */
suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: AppException) {
        Result.failure(e)
    } catch (e: HttpException) {
        Result.failure(AppException(e.toErrorKind(), e))
    } catch (e: IOException) {
        Result.failure(AppException(AppErrorKind.OFFLINE, e))
    } catch (e: FirebaseNetworkException) {
        Result.failure(AppException(AppErrorKind.OFFLINE, e))
    } catch (e: Exception) {
        // Malformed responses, or an identity provider that is not set up.
        Result.failure(AppException(AppErrorKind.SERVICE_UNAVAILABLE, e))
    }

private fun HttpException.toErrorKind(): AppErrorKind {
    val code = runCatching {
        errorJson.decodeFromString<ErrorResponseDto>(response()?.errorBody()?.string().orEmpty()).error.code
    }.getOrNull()
    // Backend codes that need their own message share their name with the enum.
    return AppErrorKind.entries.firstOrNull { it.name == code } ?: AppErrorKind.SERVICE_UNAVAILABLE
}
