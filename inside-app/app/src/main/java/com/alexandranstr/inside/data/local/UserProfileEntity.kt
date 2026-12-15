package com.alexandranstr.inside.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.alexandranstr.inside.models.SkinType

@Entity(tableName = "profiles")
data class UserProfileEntity(
    @PrimaryKey val uid: String,
    val skinType: SkinType,
)
