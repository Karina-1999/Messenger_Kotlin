
package com.example.messenger.data.remote

import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

private const val CHAT_BASE_URL = "http://172.20.10.3:8080"

@Serializable
data class MessageCreatedResponse(
    val id: Long
)

@Serializable
data class CreatePrivateChatRequest(
    val username: String
)

@Serializable
data class CreatePrivateChatResponse(
    val chatId: Long
)

class ChatRepository(
    private val tokenStorage: TokenStorage
) {
    private val client = HttpClientProvider.client

    private fun authorizationHeader(): String {
        val token = tokenStorage.getToken()
            ?: throw IllegalStateException("Пользователь не авторизован")

        return "Bearer $token"
    }

    suspend fun getChats(): List<ChatDto> {
        return client.get("$CHAT_BASE_URL/chats") {
            header(HttpHeaders.Authorization, authorizationHeader())
        }.body()
    }

    suspend fun createPrivateChat(username: String): Long {
        val response = client.post("$CHAT_BASE_URL/chats") {
            header(HttpHeaders.Authorization, authorizationHeader())
            contentType(ContentType.Application.Json)
            setBody(CreatePrivateChatRequest(username))
        }

        return response.body<CreatePrivateChatResponse>().chatId
    }

    suspend fun getMessages(chatId: Long): List<MessageDto> {
        return client.get("$CHAT_BASE_URL/chats/$chatId/messages") {
            header(HttpHeaders.Authorization, authorizationHeader())
        }.body()
    }

    suspend fun sendMessage(
        chatId: Long,
        text: String
    ): Long {
        val response = client.post("$CHAT_BASE_URL/chats/$chatId/messages") {
            header(HttpHeaders.Authorization, authorizationHeader())
            contentType(ContentType.Application.Json)
            setBody(CreateMessageRequest(text))
        }

        return response.body<MessageCreatedResponse>().id
    }

}
