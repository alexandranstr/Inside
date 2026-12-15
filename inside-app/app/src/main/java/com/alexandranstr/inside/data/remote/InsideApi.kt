package com.alexandranstr.inside.data.remote

import com.alexandranstr.inside.models.Analysis
import retrofit2.http.Body
import retrofit2.http.POST

interface InsideApi {

    @POST("analyze")
    suspend fun analyze(@Body request: AnalyzeRequest): Analysis

    @POST("routine/check")
    suspend fun checkRoutine(@Body request: RoutineCheckRequest): RoutineCheckResponse
}
