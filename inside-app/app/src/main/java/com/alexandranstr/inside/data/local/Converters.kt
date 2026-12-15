package com.alexandranstr.inside.data.local

import androidx.room.TypeConverter
import com.alexandranstr.inside.models.SkinType
import com.alexandranstr.inside.models.TimeOfDay
import com.alexandranstr.inside.models.Verdict
import kotlinx.serialization.json.Json

class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = Json.decodeFromString(value)

    @TypeConverter
    fun fromTimeOfDay(value: TimeOfDay): String = value.name

    @TypeConverter
    fun toTimeOfDay(value: String): TimeOfDay = TimeOfDay.valueOf(value)

    @TypeConverter
    fun fromVerdict(value: Verdict): String = value.name

    @TypeConverter
    fun toVerdict(value: String): Verdict = Verdict.valueOf(value)

    @TypeConverter
    fun fromSkinType(value: SkinType): String = value.name

    @TypeConverter
    fun toSkinType(value: String): SkinType = SkinType.valueOf(value)
}
