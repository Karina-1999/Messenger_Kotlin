package com.example.messenger.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class MessageDto(
    val id: Long,
    val senderId: Long,
    val text: String,
    val displayName: String,
    val createdAt: String
)