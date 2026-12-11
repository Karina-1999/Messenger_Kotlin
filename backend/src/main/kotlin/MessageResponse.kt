package com.example

import kotlinx.serialization.Serializable

@Serializable
data class MessageResponse(
    val id: Long,
    val senderId: Long,
    val text: String,
    val displayName: String,
    val createdAt: String
)

fun toMessageResponse(message: Message): MessageResponse {
    return MessageResponse(
        id = message.id,
        senderId = message.senderId,
        text = message.text,
        displayName = message.displayName,
        createdAt = message.createdAt.toString()
    )
}