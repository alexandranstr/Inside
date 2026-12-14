package com.alexandranstr.inside.server.routes

import com.alexandranstr.inside.server.models.AnalyzeRequest
import com.alexandranstr.inside.server.models.RoutineCheckRequest
import com.alexandranstr.inside.server.service.AnalysisService
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post

private const val MAX_INGREDIENTS = 200
private const val MAX_PRODUCTS = 50

fun Route.analysisRoutes(service: AnalysisService) {
    post("/analyze") {
        val request = call.receive<AnalyzeRequest>()
        val ingredients = cleanIngredients(request.ingredients)
        require(ingredients.isNotEmpty()) { "Ingredient list must not be empty" }
        call.respond(service.analyze(request.copy(ingredients = ingredients)))
    }
    post("/routine/check") {
        val request = call.receive<RoutineCheckRequest>()
        require(request.products.size <= MAX_PRODUCTS) { "A routine can have at most $MAX_PRODUCTS products" }
        val products = request.products.map { product ->
            require(product.name.isNotBlank()) { "Product name must not be blank" }
            product.copy(name = product.name.trim(), ingredients = cleanIngredients(product.ingredients))
        }
        call.respond(service.checkRoutine(request.copy(products = products)))
    }
}

private fun cleanIngredients(ingredients: List<String>): List<String> {
    require(ingredients.size <= MAX_INGREDIENTS) { "A product can have at most $MAX_INGREDIENTS ingredients" }
    return ingredients.map { it.trim() }.filter { it.isNotEmpty() }
}
