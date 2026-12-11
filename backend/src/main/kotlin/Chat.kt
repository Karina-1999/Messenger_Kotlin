package com.example

import java.time.Instant

data class Chat(
    val id: Long,
    val title: String,
    val lastMessage: String,
    val lastMessageAt: Instant?
)