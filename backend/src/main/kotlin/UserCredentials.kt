package com.example

data class UserCredentials (
    val id: Long,
    val passwordHash: String,
    )
fun getUserCredentialsByEmail(email: String): UserCredentials?{
    return connectToDatabase().use { connection ->
        val sql = """
            SELECT users.id, users.password_hash
            FROM users
            WHERE users.email = ?;
        """.trimIndent()

        connection.prepareStatement(sql).use{ statement ->
            statement.setString(1, email)

            statement.executeQuery().use{ resultSet ->
                if (resultSet.next()) {
                    UserCredentials(
                        id = resultSet.getLong("id"),
                        passwordHash = resultSet.getString("password_hash"))
                }
                else{
                    null
                }
            }
        }
    }
}