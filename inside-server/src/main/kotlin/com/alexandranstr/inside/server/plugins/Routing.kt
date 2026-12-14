package com.alexandranstr.inside.server.plugins

import com.alexandranstr.inside.server.routes.analysisRoutes
import com.alexandranstr.inside.server.routes.ingredientRoutes
import com.alexandranstr.inside.server.service.AnalysisService
import com.alexandranstr.inside.server.service.IngredientService
import io.ktor.server.application.Application
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.configureRouting(ingredientService: IngredientService, analysisService: AnalysisService) {
    routing {
        get("/health") { call.respondText("OK") }
        ingredientRoutes(ingredientService)
        analysisRoutes(analysisService)
    }
}
