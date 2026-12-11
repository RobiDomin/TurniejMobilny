package com.example.turniejmobilny.domain.model

data class Tournament(
    val id: Long = 0L,
    val name: String,
    val discipline: String,
    val dateIso: String,
    val matchDurationMinutes: Int = DEFAULT_MATCH_DURATION_MINUTES
) {
    companion object {
        const val DEFAULT_MATCH_DURATION_MINUTES = 60
    }
}
