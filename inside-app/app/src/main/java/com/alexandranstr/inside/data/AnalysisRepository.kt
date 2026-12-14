package com.alexandranstr.inside.data

import com.alexandranstr.inside.data.remote.AnalyzeRequestDto
import com.alexandranstr.inside.data.remote.ErrorResponseDto
import com.alexandranstr.inside.data.remote.InsideApi
import com.alexandranstr.inside.data.remote.RoutineCheckRequestDto
import com.alexandranstr.inside.data.remote.RoutineProductDto
import com.alexandranstr.inside.model.Analysis
import com.alexandranstr.inside.model.Conflict
import com.alexandranstr.inside.model.IngredientResult
import com.alexandranstr.inside.model.Product
import com.alexandranstr.inside.model.SkinType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.UnknownHostException

class AnalysisRepository(private val api: InsideApi) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun analyze(ingredients: List<String>, skinType: SkinType): Result<Analysis> = apiCall {
        val response = api.analyze(AnalyzeRequestDto(ingredients, skinType))
        Analysis(
            results = response.results.map { result ->
                IngredientResult(
                    input = result.input,
                    matchedName = result.matched?.name,
                    description = result.matched?.description,
                    verdict = result.verdict,
                    reason = result.reason,
                )
            },
            overall = response.overall,
        )
    }

    suspend fun checkRoutine(products: List<Product>): Result<List<Conflict>> = apiCall {
        val request = RoutineCheckRequestDto(
            products.map { RoutineProductDto(it.name, it.ingredients, it.timeOfDay) },
        )
        api.checkRoutine(request).conflicts.map {
            Conflict(it.productA, it.productB, it.timeOfDay, it.severity, it.message)
        }
    }

    private suspend fun <T> apiCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnknownHostException) {
            Result.failure(Exception("No internet connection", e))
        } catch (e: IOException) {
            Result.failure(Exception("Could not reach the server", e))
        } catch (e: HttpException) {
            Result.failure(Exception(e.serverMessage() ?: "Server error (${e.code()})", e))
        } catch (e: SerializationException) {
            Result.failure(Exception("Unexpected response from the server", e))
        } catch (e: Exception) {
            Result.failure(Exception("Something went wrong", e))
        }

    private fun HttpException.serverMessage(): String? =
        runCatching {
            response()?.errorBody()?.string()?.let { json.decodeFromString<ErrorResponseDto>(it).message }
        }.getOrNull()
}
