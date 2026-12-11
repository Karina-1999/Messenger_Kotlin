package com.example

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PasswordHasherTest {

    @Test
    fun `generate password hash`() {
        val hash = hashPassword("test123456789")

        println("Generated hash: $hash")

        assertEquals(60, hash.length)
        assertTrue(hash.startsWith("$2"))
    }
}