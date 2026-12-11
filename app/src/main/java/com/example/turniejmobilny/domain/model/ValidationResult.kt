package com.example.turniejmobilny.domain.model

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()

    val isValid: Boolean
        get() = this is Valid

    fun errorOrNull(): String? = (this as? Invalid)?.message
}
