package com.alexandranstr.inside.server.service

import com.alexandranstr.inside.server.models.AnalyzeRequest
import com.alexandranstr.inside.server.models.AnalyzeResponse
import com.alexandranstr.inside.server.models.Conflict
import com.alexandranstr.inside.server.models.Ingredient
import com.alexandranstr.inside.server.models.IngredientResult
import com.alexandranstr.inside.server.models.RoutineCheckRequest
import com.alexandranstr.inside.server.models.RoutineCheckResponse
import com.alexandranstr.inside.server.models.RoutineProduct
import com.alexandranstr.inside.server.models.Severity
import com.alexandranstr.inside.server.models.SkinType
import com.alexandranstr.inside.server.models.TimeOfDay
import com.alexandranstr.inside.server.models.Verdict
import com.alexandranstr.inside.server.repository.ConflictRuleRepository
import com.alexandranstr.inside.server.repository.IngredientRepository

class AnalysisService(
    private val ingredientRepository: IngredientRepository,
    private val conflictRuleRepository: ConflictRuleRepository,
) {

    suspend fun analyze(request: AnalyzeRequest): AnalyzeResponse {
        val matches = ingredientRepository.findByNames(request.ingredients)
        val results = request.ingredients.zip(matches) { input, ingredient ->
            evaluate(input, ingredient, request.skinType)
        }
        return AnalyzeResponse(results = results, overall = overallVerdict(results))
    }

    suspend fun checkRoutine(request: RoutineCheckRequest): RoutineCheckResponse {
        val rules = conflictRuleRepository.getAll()
        val products = request.products.map { product ->
            product to ingredientRepository.findByNames(product.ingredients).filterNotNull()
        }

        val conflicts = mutableListOf<Conflict>()

        for (timeOfDay in TimeOfDay.entries) {
            val sameTime = products.filter { (product, _) -> product.timeOfDay == timeOfDay }
            for (i in sameTime.indices) {
                for (j in i + 1 until sameTime.size) {
                    val (productA, ingredientsA) = sameTime[i]
                    val (productB, ingredientsB) = sameTime[j]
                    val categoriesA = ingredientsA.map { it.category }.toSet()
                    val categoriesB = ingredientsB.map { it.category }.toSet()
                    rules
                        .filter { rule ->
                            (rule.categoryA in categoriesA && rule.categoryB in categoriesB) ||
                                (rule.categoryB in categoriesA && rule.categoryA in categoriesB)
                        }
                        .forEach { rule ->
                            conflicts += Conflict(productA.name, productB.name, timeOfDay, rule.severity, rule.message)
                        }
                }
            }
        }

        products
            .filter { (product, _) -> product.timeOfDay == TimeOfDay.MORNING }
            .forEach { (product, ingredients) ->
                ingredients.filter { it.eveningOnly }.forEach { ingredient ->
                    conflicts += eveningOnlyWarning(product, ingredient)
                }
            }

        return RoutineCheckResponse(conflicts.sortedBy { it.severity.ordinal })
    }

    private fun evaluate(input: String, ingredient: Ingredient?, skinType: SkinType): IngredientResult {
        val skin = skinType.label()
        val (verdict, reason) = when {
            ingredient == null ->
                Verdict.UNKNOWN to "Not found in the ingredient database"
            skinType in ingredient.avoidFor ->
                Verdict.AVOID to "Not recommended for $skin skin"
            ingredient.irritant && skinType == SkinType.SENSITIVE ->
                Verdict.CAUTION to "Can irritate sensitive skin"
            ingredient.comedogenic >= COMEDOGENIC_LIMIT && skinType == SkinType.OILY ->
                Verdict.CAUTION to "Can clog pores on oily skin (comedogenic ${ingredient.comedogenic}/5)"
            else ->
                Verdict.GOOD to "Suitable for $skin skin"
        }
        return IngredientResult(input = input, matched = ingredient, verdict = verdict, reason = reason)
    }

    private fun overallVerdict(results: List<IngredientResult>): Verdict {
        val known = results.map { it.verdict }.filter { it != Verdict.UNKNOWN }
        return when {
            known.isEmpty() -> Verdict.UNKNOWN
            Verdict.AVOID in known -> Verdict.AVOID
            Verdict.CAUTION in known -> Verdict.CAUTION
            else -> Verdict.GOOD
        }
    }

    private fun eveningOnlyWarning(product: RoutineProduct, ingredient: Ingredient) = Conflict(
        productA = product.name,
        productB = null,
        timeOfDay = TimeOfDay.MORNING,
        severity = Severity.CAUTION,
        message = "${ingredient.name} is best used in the evening. Move ${product.name} to the evening or use SPF.",
    )

    private fun SkinType.label(): String = name.lowercase()

    private companion object {
        const val COMEDOGENIC_LIMIT = 3
    }
}
