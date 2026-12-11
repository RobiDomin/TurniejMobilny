package com.example.turniejmobilny.data.local

import androidx.room.TypeConverter
import com.example.turniejmobilny.domain.model.MatchStatus

class Converters {
    @TypeConverter
    fun fromMatchStatus(status: MatchStatus): String = status.name

    @TypeConverter
    fun toMatchStatus(value: String): MatchStatus =
        MatchStatus.entries.firstOrNull { it.name == value } ?: MatchStatus.SCHEDULED
}
