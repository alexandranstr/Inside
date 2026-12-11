package com.alexandranstr.inside.server.database

import com.alexandranstr.inside.server.models.Category
import com.alexandranstr.inside.server.models.Ingredient
import com.alexandranstr.inside.server.models.Severity
import com.alexandranstr.inside.server.models.SkinType
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder

object IngredientsTable : IntIdTable("ingredients") {
    val name = varchar("name", 100).uniqueIndex()
    val aliases = text("aliases")
    val category = enumerationByName<Category>("category", 30)
    val comedogenic = integer("comedogenic")
    val irritant = bool("irritant")
    val avoidFor = text("avoid_for")
    val eveningOnly = bool("evening_only")
    val description = text("description")
}

object ConflictRulesTable : IntIdTable("conflict_rules") {
    val categoryA = enumerationByName<Category>("category_a", 30)
    val categoryB = enumerationByName<Category>("category_b", 30)
    val severity = enumerationByName<Severity>("severity", 10)
    val message = text("message")
}

private const val SEPARATOR = ","

fun UpdateBuilder<*>.writeIngredient(ingredient: Ingredient) {
    this[IngredientsTable.name] = ingredient.name.trim()
    this[IngredientsTable.aliases] = ingredient.aliases.joinToString(SEPARATOR) { it.trim() }
    this[IngredientsTable.category] = ingredient.category
    this[IngredientsTable.comedogenic] = ingredient.comedogenic
    this[IngredientsTable.irritant] = ingredient.irritant
    this[IngredientsTable.avoidFor] = ingredient.avoidFor.joinToString(SEPARATOR) { it.name }
    this[IngredientsTable.eveningOnly] = ingredient.eveningOnly
    this[IngredientsTable.description] = ingredient.description
}

fun ResultRow.toIngredient() = Ingredient(
    id = this[IngredientsTable.id].value,
    name = this[IngredientsTable.name],
    aliases = this[IngredientsTable.aliases].splitList(),
    category = this[IngredientsTable.category],
    comedogenic = this[IngredientsTable.comedogenic],
    irritant = this[IngredientsTable.irritant],
    avoidFor = this[IngredientsTable.avoidFor].splitList().map { SkinType.valueOf(it) },
    eveningOnly = this[IngredientsTable.eveningOnly],
    description = this[IngredientsTable.description],
)

private fun String.splitList(): List<String> =
    split(SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }
