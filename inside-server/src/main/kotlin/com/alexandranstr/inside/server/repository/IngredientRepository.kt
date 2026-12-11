package com.alexandranstr.inside.server.repository

import com.alexandranstr.inside.server.database.DatabaseFactory.dbQuery
import com.alexandranstr.inside.server.database.IngredientsTable
import com.alexandranstr.inside.server.database.toIngredient
import com.alexandranstr.inside.server.database.writeIngredient
import com.alexandranstr.inside.server.models.Ingredient
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

class IngredientRepository {

    suspend fun getAll(search: String? = null): List<Ingredient> = dbQuery {
        val all = IngredientsTable.selectAll().orderBy(IngredientsTable.id).map { it.toIngredient() }
        if (search.isNullOrBlank()) {
            all
        } else {
            val query = normalize(search)
            all.filter { ingredient -> ingredient.allNames().any { normalize(it).contains(query) } }
        }
    }

    suspend fun getById(id: Int): Ingredient = dbQuery {
        IngredientsTable.selectAll().where { IngredientsTable.id eq id }.singleOrNull()?.toIngredient()
            ?: throw NoSuchElementException("Ingredient $id not found")
    }

    suspend fun add(ingredient: Ingredient): Ingredient = dbQuery {
        validate(ingredient)
        requireUniqueName(ingredient.name, exceptId = null)
        val id = IngredientsTable.insertAndGetId { it.writeIngredient(ingredient) }
        ingredient.copy(id = id.value)
    }

    suspend fun update(id: Int, ingredient: Ingredient): Ingredient = dbQuery {
        validate(ingredient)
        requireUniqueName(ingredient.name, exceptId = id)
        val updated = IngredientsTable.update({ IngredientsTable.id eq id }) { it.writeIngredient(ingredient) }
        if (updated == 0) throw NoSuchElementException("Ingredient $id not found")
        ingredient.copy(id = id)
    }

    suspend fun delete(id: Int) = dbQuery {
        val deleted = IngredientsTable.deleteWhere { IngredientsTable.id eq id }
        if (deleted == 0) throw NoSuchElementException("Ingredient $id not found")
    }

    suspend fun findByName(text: String): Ingredient? {
        val key = normalize(text)
        if (key.isEmpty()) return null
        return getAll().find { ingredient -> ingredient.allNames().any { normalize(it) == key } }
    }

    private fun requireUniqueName(name: String, exceptId: Int?) {
        val condition = if (exceptId == null) {
            IngredientsTable.name eq name.trim()
        } else {
            (IngredientsTable.name eq name.trim()) and (IngredientsTable.id neq exceptId)
        }
        require(IngredientsTable.selectAll().where(condition).empty()) { "Ingredient ${name.trim()} already exists" }
    }

    private fun validate(ingredient: Ingredient) {
        require(ingredient.name.isNotBlank()) { "Ingredient name must not be blank" }
        require(ingredient.comedogenic in 0..5) { "Comedogenic rating must be between 0 and 5" }
        require(ingredient.aliases.none { "," in it }) { "Aliases must not contain commas" }
    }

    private fun Ingredient.allNames(): List<String> = listOf(name) + aliases

    companion object {
        fun normalize(text: String): String =
            text.lowercase().filterNot { it.isWhitespace() }.trimEnd('.')
    }
}
