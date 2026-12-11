package com.example

import com.auth0.jwt.interfaces.Payload
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*

fun Application.configureSecurity() {
    val jwtService = JwtService()

    install(Authentication) {
        jwt("auth-jwt") {
            realm = "Messenger"

            verifier(jwtService.getVerifier())

            validate { credential ->
                val userId = credential.payload
                    .getClaim("userId")
                    .asLong()

                if (userId != null && userId > 0) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }
    }
}