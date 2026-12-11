package com.example.turniejmobilny.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val discipline: String,
    val dateIso: String,
    val matchDurationMinutes: Int
)
