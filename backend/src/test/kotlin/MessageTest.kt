package com.example

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class MessageTest {
    @Test
    fun `get messages from existing chat`(){
        val messages = getMessagesByChatId(1)

        assertTrue(messages.isNotEmpty())
    }

    @Test
    fun `get messages from chat without messages`(){
        val messages = getMessagesByChatId(999)

        assertTrue(messages.isEmpty())
    }

    @Test
    fun `get messages text`(){
        val messages = getMessagesByChatId(1)
        assertTrue(messages.isNotEmpty())
        val text = messages[0].text
        assertEquals("Всем привет! Это моё первое сообщение \uD83C\uDF89", text)
    }

    @Test
    fun `get messages sender`(){
        val messages = getMessagesByChatId(1)
        assertTrue(messages.isNotEmpty())
        val user = messages[0].displayName
        assertEquals("Тестовый пользователь", user)
    }

    @Test
    fun `save message to chat`(){
        val newId = saveMessage(
            chatId = 1,
            senderId = 1,
            text = "Тест сохранения сообщения"
        )
        assertTrue(newId > 0 )

        val messages = getMessagesByChatId(1)

        assertTrue(
        messages.any{ message ->
            message.id == newId && message.text == "Тест сохранения сообщения"
        }
        )
    }

    @Test
    fun `check chat membership`() {
        assertTrue(isUserMemberOfChat(1, 1))
        assertTrue(isUserMemberOfChat(1, 2))
        assertFalse(isUserMemberOfChat(1, 999))
        assertFalse(isUserMemberOfChat(999, 1))
    }
}