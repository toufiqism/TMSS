package com.banglatrac.tmss.core

import retrofit2.Response
import java.io.IOException
import java.net.UnknownHostException

/**
 * Not yet called anywhere: no real ApiService exists until the backend is available (see
 * FakeAuthRepository/FakeRequisitionRepository). Kept ready so wiring in Retrofit later only
 * means adding calls through this, not inventing the error-mapping convention at that point.
 */
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = call()
        val body = response.body()
        when {
            response.isSuccessful && body != null -> ApiResult.Success(body)
            response.code() == 401 -> ApiResult.Logout("Session expired", 401)
            response.code() == 503 -> ApiResult.Maintenance("Under maintenance", 503)
            else -> ApiResult.Error("HTTP ${response.code()}", response.code())
        }
    } catch (e: UnknownHostException) {
        ApiResult.Offline()
    } catch (e: IOException) {
        ApiResult.Error(e.message)
    } catch (e: Exception) {
        ApiResult.Error(e.message)
    }
}
