package com.alexandranstr.inside.server.service

import com.alexandranstr.inside.server.models.Ingredient
import com.alexandranstr.inside.server.repository.IngredientRepository

class IngredientService(private val repository: IngredientRepository) {

    suspend fun getAll(search: String?): List<Ingredient> = repository.getAll(search)

    suspend fun getById(id: Int): Ingredient = repository.getById(id)

    suspend fun add(ingredient: Ingredient): Ingredient {
        val clean = validate(ingredient)
        require(!repository.existsByName(clean.name)) { "Ingredient ${clean.name} already exists" }
        return repository.add(clean)
    }

    suspend fun update(id: Int, ingredient: Ingredient): Ingredient {
        val clean = validate(ingredient)
        repository.getById(id)
        require(!repository.existsByName(clean.name, exceptId = id)) { "Ingredient ${clean.name} already exists" }
        return repository.update(id, clean)
    }

    suspend fun delete(id: Int) = repository.delete(id)

    private fun validate(ingredient: Ingredient): Ingredient {
        val name = ingredient.name.trim()
        val description = ingredient.description.trim()
        val aliases = ingredient.aliases.map { it.trim() }.filter { it.isNotEmpty() }.distinct()

        require(name.isNotEmpty()) { "Ingredient name must not be blank" }
        require(name.length <= MAX_NAME_LENGTH) { "Ingredient name must have at most $MAX_NAME_LENGTH characters" }
        require(description.isNotEmpty()) { "Description must not be blank" }
        require(ingredient.comedogenic in 0..5) { "Comedogenic rating must be between 0 and 5" }
        require(aliases.none { "," in it }) { "Aliases must not contain commas" }

        return ingredient.copy(name = name, description = description, aliases = aliases)
    }

    private companion object {
        const val MAX_NAME_LENGTH = 100
    }
}
