package com.example

import java.sql.Connection
import java.sql.DriverManager

fun connectToDatabase(): Connection {
    return DriverManager.getConnection("jdbc:postgresql://localhost:5432/messenger", "karina", "")
 }

fun isUserMemberOfChat(chatId: Long, userId: Long): Boolean{
    return connectToDatabase().use { connection ->
        val sql = """
            SELECT EXISTS(
                SELECT 1
                FROM chat_members 
                Where chat_id = ?
                    AND user_id = ?
                    AND left_at IS NULL
            );
        """.trimIndent()

        connection.prepareStatement(sql).use{ statement ->
            statement.setLong(1, chatId)
            statement.setLong(2, userId)
            statement.executeQuery().use{ resultSet ->
                check(resultSet.next())
                resultSet.getBoolean(1)
            }
        }
    }
}


fun getChatsByUserId(userId: Long): List<Chat> {
    return connectToDatabase().use { connection ->

        val sql = """
            SELECT
                c.id,
                COALESCE(
                    NULLIF(c.title, ''),
                    NULLIF(other_members.member_names, ''),
                    'Без названия'
                ) AS title,
                COALESCE(m.text, '') AS last_message,
                m.created_at AS last_message_at
            FROM chats c
            JOIN chat_members cm ON c.id = cm.chat_id

            LEFT JOIN LATERAL (
                SELECT STRING_AGG(
                    COALESCE(
                        NULLIF(u.display_name, ''),
                        u.username
                    ),
                    ', '
                ) AS member_names
                FROM chat_members other_cm
                JOIN users u ON u.id = other_cm.user_id
                WHERE other_cm.chat_id = c.id
                    AND other_cm.user_id <> ?
                    AND other_cm.left_at IS NULL
            ) other_members ON TRUE

            LEFT JOIN LATERAL (
                SELECT text, created_at
                FROM messages
                WHERE chat_id = c.id
                ORDER BY created_at DESC, id DESC
                LIMIT 1
            ) m ON TRUE

            WHERE cm.user_id = ?
                AND cm.left_at IS NULL

            ORDER BY COALESCE(m.created_at, c.created_at) DESC
        """.trimIndent()

        connection.prepareStatement(sql).use { statement ->
            statement.setLong(1, userId)
            statement.setLong(2, userId)

            statement.executeQuery().use { resultSet ->
                val chats = mutableListOf<Chat>()

                while (resultSet.next()) {
                    chats.add(
                        Chat(
                            id = resultSet.getLong("id"),
                            title = resultSet.getString("title")
                                ?: "Без названия",
                            lastMessage = resultSet.getString("last_message"),
                            lastMessageAt = resultSet
                                .getTimestamp("last_message_at")
                                ?.toInstant()
                        )
                    )
                }

                chats
            }
        }
    }
}


    data class CreatePrivateChatResult(
        val chatId: Long?,
        val errorCode: String?
    )

    fun createPrivateChat(
        currentUserId: Long,
        username: String
    ): CreatePrivateChatResult {

        connectToDatabase().use { connection ->
            connection.autoCommit = false

            try {
                // 1. Ищем пользователя по username
                val findUserSql = """
                SELECT id
                FROM users
                WHERE username = ?
            """.trimIndent()

                val targetUserId = connection.prepareStatement(findUserSql).use { statement ->
                    statement.setString(1, username)

                    statement.executeQuery().use { resultSet ->
                        if (resultSet.next()) resultSet.getLong("id") else null
                    }
                }

                if (targetUserId == null) {
                    connection.rollback()
                    return CreatePrivateChatResult(null, "USER_NOT_FOUND")
                }
                val actualTargetUserId = targetUserId!!

                // 2. Проверяем, что пользователь не создаёт чат с собой
                if (actualTargetUserId == currentUserId){
                    connection.rollback()
                    return CreatePrivateChatResult(null, "SELF_CHAT")
                }

                // 3. Проверяем, существует ли уже личный чат
                val existingChatSql = """
                SELECT cm1.chat_id
                FROM chat_members cm1
                JOIN chat_members cm2
                    ON cm1.chat_id = cm2.chat_id
                WHERE cm1.user_id = ?
                    AND cm2.user_id = ?
                    AND cm1.left_at IS NULL
                    AND cm2.left_at IS NULL
                    AND (
                        SELECT COUNT(*)
                        FROM chat_members cm3
                        WHERE cm3.chat_id = cm1.chat_id
                            AND cm3.left_at IS NULL
                    ) = 2
                LIMIT 1
            """.trimIndent()

                val existingChatId = connection.prepareStatement(existingChatSql).use { statement ->
                    statement.setLong(1, currentUserId)
                    statement.setLong(2, actualTargetUserId)

                    statement.executeQuery().use { resultSet ->
                        if (resultSet.next()) resultSet.getLong("chat_id") else null
                    }
                }

                if (existingChatId != null) {
                    connection.commit()
                    return CreatePrivateChatResult(existingChatId, null)
                }

                // 4. Создаём чат
                val createChatSql = """
                INSERT INTO chats (title, created_by)
                VALUES (NULL, ?)
                RETURNING id
            """.trimIndent()

                val chatId = connection.prepareStatement(createChatSql).use { statement ->
                    statement.setLong(1, currentUserId)

                    statement.executeQuery().use { resultSet ->
                        resultSet.next()
                        resultSet.getLong("id")
                    }
                }

                // 5. Добавляем создателя и собеседника
                val addMemberSql = """
                INSERT INTO chat_members (user_id, chat_id)
                VALUES (?, ?)
            """.trimIndent()

                connection.prepareStatement(addMemberSql).use { statement ->
                    statement.setLong(1, currentUserId)
                    statement.setLong(2, chatId)
                    statement.executeUpdate()

                    statement.setLong(1, actualTargetUserId)
                    statement.setLong(2, chatId)
                    statement.executeUpdate()
                }

                connection.commit()

                return CreatePrivateChatResult(chatId, null)

            } catch (e: Exception) {
                connection.rollback()
                throw e
            }
        }
    }