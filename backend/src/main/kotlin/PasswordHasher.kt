package com.example

import org.mindrot.jbcrypt.BCrypt

fun hashPassword(password: String): String {
    return BCrypt.hashpw(password, BCrypt.gensalt(12))
}

fun verifyPassword(password: String, passwordHash: String): Boolean {
    return BCrypt.checkpw(password, passwordHash)
}
