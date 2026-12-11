package com.example

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException

import kotlin.test.Test
import kotlin.test.BeforeTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

import java.time.Instant
import java.util.Date

class JwtServiceTest {

    private lateinit var jwtService: JwtService

    @BeforeTest
    fun setup() {
        jwtService = JwtService()
    }

    @Test
    fun `generate access token`() {
        val token = jwtService.generateAccessToken(15)

        assertTrue(token.isNotBlank())
    }

    @Test
    fun `verify valid access token`() {
        val token = jwtService.generateAccessToken(15)
        val decodedJWT = jwtService.verifyAccessToken(token)

        assertEquals(15L, decodedJWT.getClaim("userId").asLong())
    }

    @Test
    fun `get user id from token`() {
        val token = jwtService.generateAccessToken(25)
        val decodedJWT = jwtService.verifyAccessToken(token)

        val result = jwtService.getUserId(decodedJWT)

        assertEquals(25L, result)
    }

    @Test
    fun `reject modified token`() {
        val token = jwtService.generateAccessToken(15)

        val parts = token.split(".")
        val signature = parts[2]

        val modifiedSignature =
            (if (signature[0] == 'a') 'b' else 'a') +
                    signature.drop(1)

        val modifiedToken =
            "${parts[0]}.${parts[1]}.$modifiedSignature"

        assertFailsWith<JWTVerificationException> {
            jwtService.verifyAccessToken(modifiedToken)
        }
    }

    @Test
    fun `reject token with invalid signature`() {
        val issuer = System.getenv("JWT_ISSUER")!!
        val audience = System.getenv("JWT_AUDIENCE")!!

        val token = JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", 15L)
            .withExpiresAt(Date.from(Instant.now().plusSeconds(300)))
            .sign(
                Algorithm.HMAC256(
                    "another-test-secret-that-is-long-enough-for-hs256"
                )
            )

        assertFailsWith<JWTVerificationException> {
            jwtService.verifyAccessToken(token)
        }
    }

    @Test
    fun `reject expired token`() {
        val secret = System.getenv("JWT_SECRET")!!
        val issuer = System.getenv("JWT_ISSUER")!!
        val audience = System.getenv("JWT_AUDIENCE")!!

        val now = Instant.now()

        val token = JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", 15L)
            .withIssuedAt(Date.from(now.minusSeconds(120)))
            .withExpiresAt(Date.from(now.minusSeconds(60)))
            .sign(Algorithm.HMAC256(secret))

        assertFailsWith<JWTVerificationException> {
            jwtService.verifyAccessToken(token)
        }
    }
}