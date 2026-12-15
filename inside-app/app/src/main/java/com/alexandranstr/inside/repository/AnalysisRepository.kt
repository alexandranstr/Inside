package com.alexandranstr.inside.repository

import com.alexandranstr.inside.data.remote.AnalyzeRequest
import com.alexandranstr.inside.data.remote.InsideApi
import com.alexandranstr.inside.data.remote.RoutineCheckRequest
import com.alexandranstr.inside.data.remote.RoutineProduct
import com.alexandranstr.inside.models.Analysis
import com.alexandranstr.inside.models.Conflict
import com.alexandranstr.inside.models.Product
import com.alexandranstr.inside.models.SkinType
import java.io.IOException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException

class AnalysisRepository(private val api: InsideApi) {

    suspend fun analyze(ingredients: List<String>, skinType: SkinType): Result<Analysis> = apiCall {
        api.analyze(AnalyzeRequest(ingredients, skinType))
    }

    suspend fun checkRoutine(products: List<Product>): Result<List<Conflict>> = apiCall {
        val request = RoutineCheckRequest(
            products.map { RoutineProduct(it.name, it.ingredients, it.timeOfDay) },
        )
        api.checkRoutine(request).conflicts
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
            response()?.errorBody()?.string()?.let { Json.parseToJsonElement(it).jsonObject["message"]?.jsonPrimitive?.content }
        }.getOrNull()
}
