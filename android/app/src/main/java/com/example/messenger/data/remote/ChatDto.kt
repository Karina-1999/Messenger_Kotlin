package com.example.messenger.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class ChatDto(
    val id: Long,
    val title: String,
    val lastMessage: String,
    val lastMessageAt: String?
)