package com.example

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.receive
import kotlinx.serialization.Serializable
import java.sql.SQLException
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.http.*

@Serializable
data class MessageCreatedResponse(val id: Long)

@Serializable
data class MessageSearchResponse(
    val messageId: Long,
    val chatId: Long,
    val chatTitle: String,
    val senderId: Long,
    val text: String,
    val displayName: String,
    val createdAt: String
)
fun Application.configureRouting() {
    routing {
        authenticate("auth-jwt") {


            get("/chats/{chatId}/messages") {
                val chatId = call.parameters["chatId"]?.toLongOrNull()

                if (chatId == null || chatId < 1) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@get
                }

                val userId = call.principal<JWTPrincipal>()
                    ?.payload
                    ?.getClaim("userId")
                    ?.asLong()

                if (userId == null || userId < 1) {
                    call.respond(HttpStatusCode.Unauthorized)
                    return@get
                }

                if (!isUserMemberOfChat(chatId, userId)) {
                    call.respond(HttpStatusCode.Forbidden)
                    return@get
                }

                val messages = getMessagesByChatId(chatId)
                val response = messages.map { message ->
                    toMessageResponse(message)
                }

                call.respond(response)
            }

            get("/chats") {

                val principal = call.principal<JWTPrincipal>()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized)

                val userId = principal.payload
                    .getClaim("userId")
                    .asLong()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized)

                val chats = getChatsByUserId(userId)

                call.respond(chats.map { toChatResponse(it) })
            }

            get("/messages/search") {

                val principal = call.principal<JWTPrincipal>()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized)

                val userId = principal.payload
                    .getClaim("userId")
                    .asLong()
                    ?: return@get call.respond(HttpStatusCode.Unauthorized)

                val query = call.request.queryParameters["query"]?.trim()

                if (query.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@get
                }

                val results = searchMessagesForUser(userId, query)

                call.respond(
                    results.map { result ->
                        MessageSearchResponse(
                            messageId = result.messageId,
                            chatId = result.chatId,
                            chatTitle = result.chatTitle,
                            senderId = result.senderId,
                            text = result.text,
                            displayName = result.displayName,
                            createdAt = result.createdAt.toString()
                        )
                    }
                )
            }


            post("/chats") {
                val principal = call.principal<JWTPrincipal>()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized)

                val currentUserId = principal.payload
                    .getClaim("userId")
                    .asLong()
                    ?: return@post call.respond(HttpStatusCode.Unauthorized)

                val request = call.receive<CreateChatRequest>()

                val result = createPrivateChat(
                    currentUserId = currentUserId,
                    username = request.username.trim()
                )

                when (result.errorCode) {
                    "USER_NOT_FOUND" -> {
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("message" to "Пользователь не найден")
                        )
                    }

                    "SELF_CHAT" -> {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            mapOf("message" to "Нельзя создать чат с самим собой")
                        )
                    }

                    else -> {
                        call.respond(
                            HttpStatusCode.OK,
                            mapOf("chatId" to result.chatId)
                        )
                    }
                }
            }

            post("/chats/{chatId}/messages") {
                val chatId = call.parameters["chatId"]?.toLongOrNull()

                if (chatId == null || chatId < 1) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@post
                }

                val userId = call.principal<JWTPrincipal>()
                    ?.payload
                    ?.getClaim("userId")
                    ?.asLong()

                if (userId == null || userId < 1) {
                    call.respond(HttpStatusCode.Unauthorized)
                    return@post
                }

                val request = call.receive<CreateMessageRequest>()

                if (request.text.isBlank()) {
                    call.respond(HttpStatusCode.BadRequest)
                    return@post
                }

                if (!isUserMemberOfChat(chatId, userId)) {
                    call.respond(HttpStatusCode.Forbidden)
                    return@post
                }

                val messageId = saveMessage(chatId, userId, request.text)

                call.respond(
                    HttpStatusCode.Created,
                    MessageCreatedResponse(id = messageId)
                )
            }
        }

        get("/health"){
            call.respond(HealthResponse(status = "ok"))
        }
        post("/echo"){
            val answer = call.receive<EchoRequest>()
            if(answer.message.isBlank()){
                call.respond(HttpStatusCode.BadRequest)
            }
            else{
                call.respond(answer)
            }
        }
        post("/auth/register") {

            println("=== REGISTER REQUEST ===")

            val request = call.receive<RegisterRequest>()

            println("Email: ${request.email}")
            println("Username: ${request.username}")
            println("Display name: ${request.displayName}")
            println("Password length: ${request.password.length}")

            if (request.username.isBlank() || request.password.isBlank() || request.displayName.isBlank() || request.email.isBlank() || request.password.length < 8 ){
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }
            val passwordHash = hashPassword(request.password)
            val userId = try {
                createUser(
                    email = request.email,
                    userName = request.username,
                    displayName = request.displayName,
                    passwordHash = passwordHash
                )
            } catch (e: SQLException) {
                if (e.sqlState == "23505") {
                    val constraintName =
                        (e as? org.postgresql.util.PSQLException)
                            ?.serverErrorMessage
                            ?.constraint

                    when (constraintName) {
                        "users_username_key" -> {
                            call.respond(
                                HttpStatusCode.Conflict,
                                RegisterErrorResponse(
                                    code = "USERNAME_TAKEN",
                                    message = "Это имя пользователя уже занято"
                                )
                            )
                        }

                        "users_email_key" -> {
                            call.respond(
                                HttpStatusCode.Conflict,
                                RegisterErrorResponse(
                                    code = "EMAIL_TAKEN",
                                    message = "Аккаунт с такой почтой уже существует"
                                )
                            )
                        }

                        else -> {
                            call.respond(
                                HttpStatusCode.Conflict,
                                RegisterErrorResponse(
                                    code = "ALREADY_EXISTS",
                                    message = "Пользователь с такими данными уже существует"
                                )
                            )
                        }
                    }

                    return@post
                } else {
                    throw e
                }
            }
            call.respond(HttpStatusCode.Created, RegisterResponse(id = userId))
        }
        post("/auth/login") {
            val request = call.receive<LoginRequest>()

            if (request.email.isBlank() || request.password.isBlank()) {
                call.respond(HttpStatusCode.BadRequest)
                return@post
            }

            val credentials = getUserCredentialsByEmail(request.email.trim())

            if (credentials == null) {
                call.respond(HttpStatusCode.Unauthorized)
                return@post
            }

            val passwordIsValid = verifyPassword(
                request.password,
                credentials.passwordHash
            )

            if (!passwordIsValid) {
                call.respond(HttpStatusCode.Unauthorized)
                return@post
            }

            val token = JwtService().generateAccessToken(credentials.id)

            call.respond(
                HttpStatusCode.OK,
                LoginResponse(accessToken = token)
            )
        }
    }

}