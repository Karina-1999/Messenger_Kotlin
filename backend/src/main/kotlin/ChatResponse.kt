package com.example

import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class ChatResponse(
    val id: Long,
    val title: String,
    val lastMessage: String,
    val lastMessageAt: String?
)

fun toChatResponse(chat: Chat): ChatResponse {
    return ChatResponse(
        id = chat.id,
        title = chat.title,
        lastMessage = chat.lastMessage,
        lastMessageAt = chat.lastMessageAt?.toString()
    )
}