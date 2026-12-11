package com.example

import java.time.Instant

data class Message(
    val id: Long,
    val senderId: Long,
    val text: String,
    val displayName: String,
    val createdAt: Instant
)

fun saveMessage(chatId: Long, senderId: Long, text: String): Long {
    return connectToDatabase().use {connection ->
        val sql = """
            INSERT INTO messages (chat_id, sender_id, text)
            VALUES(?,?,?)
            RETURNING id;
        """.trimIndent()

        connection.prepareStatement(sql).use { statement ->
            statement.setLong(1, chatId)
            statement.setLong(2, senderId)
            statement.setString(3, text)

            statement.executeQuery().use { resultSet ->
                check(resultSet.next()){
                    "Нет id"
                }
                resultSet.getLong("id")
            }
        }
    }

}

data class MessageSearchResult(
    val messageId: Long,
    val chatId: Long,
    val chatTitle: String,
    val senderId: Long,
    val text: String,
    val displayName: String,
    val createdAt: Instant
)

fun searchMessagesForUser(
    userId: Long,
    query: String
): List<MessageSearchResult> {

    return connectToDatabase().use { connection ->

        val sql = """
            SELECT
                m.id AS message_id,
                m.chat_id,
                COALESCE(
                    NULLIF(c.title, ''),
                    NULLIF(other_members.member_names, ''),
                    'Без названия'
                ) AS chat_title,
                m.sender_id,
                m.text,
                COALESCE(NULLIF(sender.display_name, ''), sender.username) AS display_name,
                m.created_at

            FROM messages m

            JOIN chats c ON c.id = m.chat_id

            JOIN chat_members current_member
                ON current_member.chat_id = c.id
                AND current_member.user_id = ?
                AND current_member.left_at IS NULL

            JOIN users sender ON sender.id = m.sender_id

            LEFT JOIN LATERAL (
                SELECT STRING_AGG(
                    COALESCE(NULLIF(u.display_name, ''), u.username),
                    ', '
                ) AS member_names
                FROM chat_members cm
                JOIN users u ON u.id = cm.user_id
                WHERE cm.chat_id = c.id
                    AND cm.user_id <> ?
                    AND cm.left_at IS NULL
            ) other_members ON TRUE

            WHERE m.text ILIKE ?

            ORDER BY m.created_at DESC, m.id DESC
            LIMIT 50;
        """.trimIndent()

        connection.prepareStatement(sql).use { statement ->

            statement.setLong(1, userId)
            statement.setLong(2, userId)
            statement.setString(3, "%$query%")

            statement.executeQuery().use { resultSet ->

                val results = mutableListOf<MessageSearchResult>()

                while (resultSet.next()) {
                    results.add(
                        MessageSearchResult(
                            messageId = resultSet.getLong("message_id"),
                            chatId = resultSet.getLong("chat_id"),
                            chatTitle = resultSet.getString("chat_title"),
                            senderId = resultSet.getLong("sender_id"),
                            text = resultSet.getString("text"),
                            displayName = resultSet.getString("display_name"),
                            createdAt = resultSet.getTimestamp("created_at").toInstant()
                        )
                    )
                }

                results
            }
        }
    }
}

fun getMessagesByChatId(chatId: Long): List<Message> {
    return connectToDatabase().use { connection ->
        val sql = """
            SELECT 
                messages.id,
                messages.sender_id,
                messages.text,
                users.display_name,
                messages.created_at
            FROM messages
            JOIN users ON messages.sender_id = users.id
            WHERE messages.chat_id = ?
            ORDER BY messages.created_at ASC, messages.id ASC;
        """.trimIndent()

        connection.prepareStatement(sql).use { statement ->
            statement.setLong(1, chatId)

            statement.executeQuery().use { resultSet ->
                val messages = mutableListOf<Message>()

                while (resultSet.next()) {
                    val message = Message(
                        id = resultSet.getLong("id"),
                        senderId = resultSet.getLong("sender_id"),
                        text = resultSet.getString("text"),
                        displayName = resultSet.getString("display_name"),
                        createdAt = resultSet.getTimestamp("created_at").toInstant()
                    )

                    messages.add(message)
                }

                messages
            }
        }
    }
}