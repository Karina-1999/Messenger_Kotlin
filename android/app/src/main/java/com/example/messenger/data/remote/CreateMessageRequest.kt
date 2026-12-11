package com.example.messenger.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CreateMessageRequest(
    val text: String
)