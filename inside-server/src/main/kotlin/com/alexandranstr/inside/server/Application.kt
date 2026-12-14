package com.alexandranstr.inside.server

import com.alexandranstr.inside.server.database.DatabaseFactory
import com.alexandranstr.inside.server.plugins.configureRouting
import com.alexandranstr.inside.server.plugins.configureSerialization
import com.alexandranstr.inside.server.plugins.configureStatusPages
import com.alexandranstr.inside.server.repository.ConflictRuleRepository
import com.alexandranstr.inside.server.repository.IngredientRepository
import com.alexandranstr.inside.server.service.AnalysisService
import com.alexandranstr.inside.server.service.IngredientService
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.calllogging.CallLogging

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    DatabaseFactory.init(log)
    val ingredientRepository = IngredientRepository()
    val conflictRuleRepository = ConflictRuleRepository()
    val ingredientService = IngredientService(ingredientRepository)
    val analysisService = AnalysisService(ingredientRepository, conflictRuleRepository)

    install(CallLogging)
    configureSerialization()
    configureStatusPages()
    configureRouting(ingredientService, analysisService)
}
