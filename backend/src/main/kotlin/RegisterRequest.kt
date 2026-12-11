package com.example

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String,
    val username: String
)
@Serializable
data class RegisterErrorResponse(
    val code: String,
    val message: String
)