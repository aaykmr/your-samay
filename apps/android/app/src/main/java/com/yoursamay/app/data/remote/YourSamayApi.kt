package com.yoursamay.app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface YourSamayApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("sync/limits")
    suspend fun syncLimits(
        @Header("Authorization") token: String,
        @Body body: SyncLimitsRequest
    ): SyncLimitsResponse

    @POST("sync/usage")
    suspend fun syncUsage(
        @Header("Authorization") token: String,
        @Body body: SyncUsageRequest
    ): SyncUsageResponse

    @GET("health")
    suspend fun health(): Map<String, String>
}
