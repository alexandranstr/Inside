package com.alexandranstr.inside.repository

import com.alexandranstr.inside.data.local.UserProfileDao
import com.alexandranstr.inside.data.local.UserProfileEntity
import com.alexandranstr.inside.models.SkinType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ProfileRepository(
    private val dao: UserProfileDao,
    private val authRepository: AuthRepository,
) {

    fun observeSkinType(): Flow<SkinType?> {
        val uid = authRepository.currentUserId ?: return flowOf(null)
        return dao.observe(uid).map { it?.skinType }
    }

    suspend fun setSkinType(type: SkinType) {
        dao.upsert(UserProfileEntity(uid = requireUserId(), skinType = type))
    }

    private fun requireUserId(): String =
        checkNotNull(authRepository.currentUserId) { "No user is logged in" }
}
