package com.alexandranstr.inside.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface InsideApi {

    @POST("analyze")
    suspend fun analyze(@Body request: AnalyzeRequestDto): AnalyzeResponseDto

    @POST("routine/check")
    suspend fun checkRoutine(@Body request: RoutineCheckRequestDto): RoutineCheckResponseDto

    @GET("ingredients/{id}")
    suspend fun getIngredient(@Path("id") id: Int): IngredientDto
}
