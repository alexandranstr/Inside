package com.alexandranstr.inside.repository

import com.alexandranstr.inside.data.local.ProductDao
import com.alexandranstr.inside.data.local.ProductEntity
import com.alexandranstr.inside.models.IngredientResult
import com.alexandranstr.inside.models.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

class ProductRepository(
    private val dao: ProductDao,
    private val authRepository: AuthRepository,
) {

    fun observeProducts(): Flow<List<Product>> {
        val uid = authRepository.currentUserId ?: return flowOf(emptyList())
        return dao.observeAll(uid).map { products -> products.map { it.toProduct() } }
    }

    fun observeProduct(id: Long): Flow<Product?> =
        dao.observeById(id).map { it?.toProduct() }

    suspend fun add(product: Product): Long =
        dao.insert(product.toEntity(requireUserId()))

    suspend fun update(product: Product) {
        dao.update(product.toEntity(requireUserId()))
    }

    suspend fun delete(product: Product) {
        dao.delete(product.toEntity(requireUserId()))
    }

    private fun requireUserId(): String =
        checkNotNull(authRepository.currentUserId) { "No user is logged in" }

    private fun ProductEntity.toProduct() = Product(
        id = id,
        name = name,
        ingredients = ingredients,
        timeOfDay = timeOfDay,
        verdict = verdict,
        results = Json.decodeFromString<List<IngredientResult>>(analysisJson),
        createdAt = createdAt,
        openedAt = openedAt,
        paoMonths = paoMonths,
    )

    private fun Product.toEntity(userId: String) = ProductEntity(
        id = id,
        userId = userId,
        name = name,
        ingredients = ingredients,
        timeOfDay = timeOfDay,
        verdict = verdict,
        analysisJson = Json.encodeToString(results),
        createdAt = createdAt,
        openedAt = openedAt,
        paoMonths = paoMonths,
    )
}
