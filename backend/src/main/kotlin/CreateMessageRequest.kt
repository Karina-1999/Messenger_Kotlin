package com.example

import kotlinx.serialization.Serializable

@Serializable
data class CreateMessageRequest(
    val text: String
)