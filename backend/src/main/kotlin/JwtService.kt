package com.example

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.Date
import java.time.Instant
import com.auth0.jwt.interfaces.DecodedJWT
import com.auth0.jwt.interfaces.JWTVerifier

class JwtService {
    private val secret = System.getenv("JWT_SECRET") ?: error("Переменная 'JWT_SECRET' не найдена")
    private val issuer = System.getenv("JWT_ISSUER") ?: error("Переменная 'JWT_ISSUER' не найдена")
    private val audience = System.getenv("JWT_AUDIENCE") ?: error("Переменная 'JWT_AUDIENCE' не найдена")
    private val algorithm = Algorithm.HMAC256(secret)
    private val verifier: JWTVerifier = JWT.require(algorithm)
    .withIssuer(issuer)
    .withAudience(audience)
    .build()

    fun generateAccessToken(userId: Long): String {
        val now = Instant.now()
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId)
            .withIssuedAt(Date.from(now))
            .withExpiresAt(Date.from(now.plusSeconds(604800)))
            .sign(algorithm)
    }

    fun getUserId(decodedJWT: DecodedJWT): Long{
        return decodedJWT.getClaim("userId").asLong()?:error("userId не найден")
    }

    fun verifyAccessToken(token: String):DecodedJWT{
        return verifier.verify(token)
    }
    fun getVerifier(): JWTVerifier {
        return verifier
    }
}