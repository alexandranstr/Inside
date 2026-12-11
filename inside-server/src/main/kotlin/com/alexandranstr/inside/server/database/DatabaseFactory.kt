package com.alexandranstr.inside.server.database

import com.alexandranstr.inside.server.models.ConflictRule
import com.alexandranstr.inside.server.models.Ingredient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.slf4j.Logger

object DatabaseFactory {

    fun init(log: Logger) {
        Database.connect(
            url = requireEnv("DB_URL"),
            driver = "org.postgresql.Driver",
            user = requireEnv("DB_USER"),
            password = requireEnv("DB_PASSWORD"),
        )

        transaction {
            SchemaUtils.create(IngredientsTable, ConflictRulesTable)

            if (IngredientsTable.selectAll().empty()) {
                val ingredients = readResource<List<Ingredient>>("ingredients.json")
                IngredientsTable.batchInsert(ingredients) { writeIngredient(it) }
                log.info("Seeded ${ingredients.size} ingredients from ingredients.json")
            }
            if (ConflictRulesTable.selectAll().empty()) {
                val rules = readResource<List<ConflictRule>>("conflict_rules.json")
                ConflictRulesTable.batchInsert(rules) {
                    this[ConflictRulesTable.categoryA] = it.categoryA
                    this[ConflictRulesTable.categoryB] = it.categoryB
                    this[ConflictRulesTable.severity] = it.severity
                    this[ConflictRulesTable.message] = it.message
                }
                log.info("Seeded ${rules.size} conflict rules from conflict_rules.json")
            }

            log.info("Database has ${IngredientsTable.selectAll().count()} ingredients and ${ConflictRulesTable.selectAll().count()} conflict rules")
        }
    }

    suspend fun <T> dbQuery(block: suspend () -> T): T =
        withContext(Dispatchers.IO) {
            suspendTransaction { block() }
        }

    private fun requireEnv(name: String): String =
        System.getenv(name) ?: error("Environment variable $name is not set")

    private inline fun <reified T> readResource(name: String): T {
        val text = DatabaseFactory::class.java.classLoader.getResource(name)?.readText()
            ?: error("Resource $name not found")
        return Json.decodeFromString(text)
    }
}
