package com.alexandranstr.inside.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.alexandranstr.inside.models.TimeOfDay
import com.alexandranstr.inside.models.Verdict

@Entity(tableName = "products", indices = [Index("userId")])
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val name: String,
    val ingredients: List<String>,
    val timeOfDay: TimeOfDay,
    val verdict: Verdict,
    val analysisJson: String,
    val createdAt: Long,
    val openedAt: Long?,
    val paoMonths: Int?,
)
