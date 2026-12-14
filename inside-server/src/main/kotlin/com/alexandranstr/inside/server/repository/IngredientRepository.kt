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
        val id = IngredientsTable.insertAndGetId { it.writeIngredient(ingredient) }
        ingredient.copy(id = id.value)
    }

    suspend fun update(id: Int, ingredient: Ingredient): Ingredient = dbQuery {
        val updated = IngredientsTable.update({ IngredientsTable.id eq id }) { it.writeIngredient(ingredient) }
        if (updated == 0) throw NoSuchElementException("Ingredient $id not found")
        ingredient.copy(id = id)
    }

    suspend fun delete(id: Int) = dbQuery {
        val deleted = IngredientsTable.deleteWhere { IngredientsTable.id eq id }
        if (deleted == 0) throw NoSuchElementException("Ingredient $id not found")
    }

    suspend fun findByName(text: String): Ingredient? = findByNames(listOf(text)).single()

    suspend fun findByNames(texts: List<String>): List<Ingredient?> {
        val byName = mutableMapOf<String, Ingredient>()
        getAll().forEach { ingredient ->
            ingredient.allNames().forEach { byName.putIfAbsent(normalize(it), ingredient) }
        }
        return texts.map { byName[normalize(it)] }
    }

    suspend fun existsByName(name: String, exceptId: Int? = null): Boolean = dbQuery {
        val condition = if (exceptId == null) {
            IngredientsTable.name eq name
        } else {
            (IngredientsTable.name eq name) and (IngredientsTable.id neq exceptId)
        }
        !IngredientsTable.selectAll().where(condition).empty()
    }

    private fun Ingredient.allNames(): List<String> = listOf(name) + aliases

    companion object {
        fun normalize(text: String): String =
            text.lowercase().filterNot { it.isWhitespace() }.trimEnd('.')
    }
}
