package com.example

import kotlinx.serialization.Serializable

@Serializable
data class CreateChatRequest(
    val username: String
)