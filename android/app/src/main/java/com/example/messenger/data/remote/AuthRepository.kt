
package com.example.messenger.data.remote

import android.content.Context
import android.util.Log
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

private const val BASE_URL = "http://172.20.10.3:8080"

@Serializable
data class RegisterRequestDto(
    val email: String,
    val username: String,
    val displayName: String,
    val password: String
)

@Serializable
data class RegisterErrorResponseDto(
    val code: String,
    val message: String
)

@Serializable
data class RegisterResponseDto(
    val id: Long
)

data class RegisterResult(
    val userId: Long? = null,
    val errorCode: String? = null
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class LoginResponseDto(
    val accessToken: String
)

class TokenStorage(context: Context) {
    private val preferences = context.getSharedPreferences(
        "messenger_auth",
        Context.MODE_PRIVATE
    )

    fun saveToken(token: String) {
        preferences.edit().putString("access_token", token).apply()
    }

    fun getToken(): String? {
        return preferences.getString("access_token", null)
    }

    fun getUserId(): Long? {
        val token = getToken() ?: return null

        return try {
            val payload = token.split(".").getOrNull(1) ?: return null

            val decodedBytes = android.util.Base64.decode(
                payload,
                android.util.Base64.URL_SAFE or
                        android.util.Base64.NO_PADDING or
                        android.util.Base64.NO_WRAP
            )

            val json = org.json.JSONObject(
                String(decodedBytes, Charsets.UTF_8)
            )

            json.optLong("userId").takeIf { it > 0 }
        } catch (e: Exception) {
            null
        }
    }

    fun clearToken() {
        preferences.edit().remove("access_token").apply()
    }

    fun isTokenExpired(): Boolean {
        val token = getToken() ?: return true

        return try {
            val payload = token.split(".")[1]

            val decodedBytes = android.util.Base64.decode(
                payload,
                android.util.Base64.URL_SAFE or
                        android.util.Base64.NO_PADDING or
                        android.util.Base64.NO_WRAP
            )

            val json = org.json.JSONObject(
                String(decodedBytes, Charsets.UTF_8)
            )

            val expiration = json.getLong("exp")

            expiration <= System.currentTimeMillis() / 1000
        } catch (e: Exception) {
            true
        }
    }

}

class AuthRepository(
    private val tokenStorage: TokenStorage
) {
    private val client = HttpClientProvider.client

    suspend fun register(
        email: String,
        username: String,
        displayName: String,
        password: String
    ): RegisterResult {
        Log.d("REGISTER_DEBUG", "Отправляем POST /auth/register")
        val response = client.post("$BASE_URL/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(
                RegisterRequestDto(
                    email = email,
                    username = username,
                    displayName = displayName,
                    password = password
                )
            )
        }

        val responseText = response.bodyAsText()

        println("=== REGISTER RESPONSE ===")
        println("STATUS: ${response.status}")
        println("BODY: $responseText")

        return if (response.status.isSuccess()) {
            val result = kotlinx.serialization.json.Json
                .decodeFromString<RegisterResponseDto>(responseText)

            RegisterResult(userId = result.id)
        } else {
            val error = try {
                kotlinx.serialization.json.Json
                    .decodeFromString<RegisterErrorResponseDto>(responseText)
            } catch (e: Exception) {
                null
            }

            RegisterResult(
                errorCode = error?.code ?: "UNKNOWN_ERROR"
            )
        }
    }

    suspend fun login(email: String, password: String): String {
        val response = client.post("$BASE_URL/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(email, password))
        }

        val token = response.body<LoginResponseDto>().accessToken
        tokenStorage.saveToken(token)

        return token
    }
}
