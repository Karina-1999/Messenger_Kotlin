package com.example

fun getPasswordHashByEmail(email: String): String?{
return connectToDatabase().use { connection ->
    val sql = """
        SELECT password_hash
        FROM users
        WHERE email = ?;
    """.trimIndent()

    connection.prepareStatement(sql).use {statement ->
        statement.setString(1, email)
        statement.executeQuery().use { resultSet ->
            if(resultSet.next()){
                resultSet.getString("password_hash")
            }
            else {
                null
            }
        }
    }
}
}

fun createUser(
    email: String,
    userName: String,
    displayName: String,
    passwordHash: String
): Long{
    return connectToDatabase().use { connection ->
        val sql = """
            INSERT into users (email, username, display_name, password_hash)
            VALUES (?,?,?,?)
            RETURNING id;
        """.trimIndent()
        connection.prepareStatement(sql).use { statement ->
            statement.setString(1, email)
            statement.setString(2, userName)
            statement.setString(3, displayName)
            statement.setString(4, passwordHash)

            statement.executeQuery().use {resultSet ->
                check(resultSet.next()){
                    "Не удалось получить ID созданного пользователя"
                }
                resultSet.getLong("id")
            }
        }
    }
}