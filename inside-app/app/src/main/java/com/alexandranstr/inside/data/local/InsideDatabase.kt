package com.alexandranstr.inside.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ProductEntity::class, UserProfileEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class InsideDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun profileDao(): UserProfileDao
}
