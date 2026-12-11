package com.example.messenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.messenger.screens.EmailScreen
import com.example.messenger.screens.HomeScreen
import com.example.messenger.screens.LoginScreen
import com.example.messenger.screens.PasswordScreen
import com.example.messenger.screens.WelcomeScreen
import com.example.messenger.ui.theme.MessengerTheme
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import kotlinx.coroutines.launch
import android.widget.Toast
import com.example.messenger.data.remote.AuthRepository
import com.example.messenger.data.remote.ChatRepository
import com.example.messenger.data.remote.TokenStorage
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.setValue
import com.example.messenger.screens.ChatScreen
import com.example.messenger.data.remote.MessageDto
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import android.util.Log
import com.example.messenger.data.remote.HttpClientProvider
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.net.Uri


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MessengerTheme {
                val navController = rememberNavController()
                val tokenStorage = remember {
                    TokenStorage(applicationContext)
                }
                val authRepository = remember {
                    AuthRepository(tokenStorage)
                }
                val chatRepository = remember {
                    ChatRepository(tokenStorage)
                }

                LaunchedEffect(Unit) {
                    try {
                        val response = HttpClientProvider.client.get(
                            "http://172.20.10.3:8080"
                        )

                        Log.d("NETWORK_TEST", "Ответ сервера: ${response.bodyAsText()}")
                    } catch (e: Exception) {
                        Log.e("NETWORK_TEST", "Ошибка подключения", e)
                    }
                }

                val coroutineScope = rememberCoroutineScope()
                NavHost(
                    navController = navController,
                    startDestination = "startup"
                ) {
                    composable("startup") {
                        LaunchedEffect(Unit) {
                            val token = tokenStorage.getToken()
                            val userId = tokenStorage.getUserId()

                            if (token != null &&
                                !tokenStorage.isTokenExpired() &&
                                userId != null
                            ) {
                                navController.navigate("home/auto") {
                                    popUpTo("startup") {
                                        inclusive = true
                                    }
                                }
                            } else {
                                tokenStorage.clearToken()

                                navController.navigate("main") {
                                    popUpTo("startup") {
                                        inclusive = true
                                    }
                                }
                            }
                        }
                    }
                    composable("main") {
                        WelcomeScreen(navController)
                    }
                    composable("email") {
                        EmailScreen(navController)
                    }
                    composable(
                        route = "password/{email}",
                        arguments = listOf(navArgument("email") { type = NavType.StringType })
                    ){ backStackEntry ->
                            val email = requireNotNull(backStackEntry.arguments?.getString("email"))


                        PasswordScreen(
                            navController = navController,
                            email = email,
                            onRegister = { userEmail, username, displayName, password, onResult ->

                                Log.d("REGISTER_DEBUG", "onRegister вызван")

                                coroutineScope.launch {
                                    try {
                                        Log.d("REGISTER_DEBUG", "Отправляем запрос регистрации")

                                        val result = authRepository.register(
                                            email = userEmail,
                                            username = username,
                                            displayName = displayName,
                                            password = password
                                        )

                                        Log.d(
                                            "REGISTER_DEBUG",
                                            "Результат регистрации: userId=${result.userId}, errorCode=${result.errorCode}"
                                        )

                                        if (result.errorCode != null) {
                                            onResult(result.errorCode)
                                            return@launch
                                        }

                                        Log.d("REGISTER_DEBUG", "Регистрация успешна, выполняем вход")

                                        authRepository.login(userEmail, password)

                                        onResult(null)

                                        navController.navigate(
                                            "home/${android.net.Uri.encode(userEmail)}"
                                        ) {
                                            popUpTo("main") {
                                                inclusive = true
                                            }
                                        }

                                    } catch (e: Exception) {
                                        Log.e("REGISTER_ERROR", "Ошибка регистрации или входа", e)
                                        onResult("UNKNOWN_ERROR")
                                    }
                                }
                            }
                        )

                    }

                    composable("login") {
                        LoginScreen(
                            navController = navController,
                            onLogin = { email, password ->
                                coroutineScope.launch {
                                    try {
                                        authRepository.login(email, password)

                                        navController.navigate(
                                            "home/${android.net.Uri.encode(email)}"
                                        ) {
                                            popUpTo("main") {
                                                inclusive = true
                                            }
                                        }

                                    } catch (e: Exception) {
                                        android.util.Log.e("LOGIN_ERROR", "Ошибка входа", e)

                                        Toast.makeText(
                                            applicationContext,
                                            "Ошибка: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        )
                    }

                    composable(route = "home/{email}",
                        arguments = listOf(navArgument("email"){type = NavType.StringType})
                    ) { backStackEntry ->
                        val email = requireNotNull(backStackEntry.arguments?.getString("email"))
                        val scope = rememberCoroutineScope()
                        var chats by remember {
                            mutableStateOf(emptyList<com.example.messenger.data.remote.ChatDto>())
                        }

                        var isLoading by remember {
                            mutableStateOf(true)
                        }

                        LaunchedEffect(email) {
                            try {
                                chats = chatRepository.getChats()
                            } catch (e: Exception) {
                                Log.e("CHATS_ERROR", "Ошибка загрузки чатов", e)

                                Toast.makeText(
                                    applicationContext,
                                    "Не удалось загрузить чаты: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isLoading = false
                            }
                        }

                        HomeScreen(
                            email = email,
                            navController = navController,
                            chats = chats,
                            isLoading = isLoading,
                            onCreateChat = { username ->
                                scope.launch {
                                    try {
                                        val chatId = chatRepository.createPrivateChat(username)

                                        navController.navigate(
                                            "chat/$chatId/${Uri.encode(username)}"
                                        )

                                        chats = chatRepository.getChats()

                                    } catch (e: Exception) {
                                        Log.e("CREATE_CHAT_ERROR", "Ошибка создания чата", e)

                                        Toast.makeText(
                                            applicationContext,
                                            "Не удалось создать чат: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = "chat/{chatId}/{chatName}",
                        arguments = listOf(
                            navArgument("chatId") {
                                type = NavType.LongType
                            },
                            navArgument("chatName") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        val chatId = requireNotNull(
                            backStackEntry.arguments?.getLong("chatId")
                        )

                        val chatName = requireNotNull(
                            backStackEntry.arguments?.getString("chatName")
                        )
                        val currentUserId = tokenStorage.getUserId()

                        var messages by remember(chatId) {
                            mutableStateOf(emptyList<MessageDto>())
                        }

                        var messageText by remember(chatId) {
                            mutableStateOf("")
                        }

                        LaunchedEffect(chatId) {
                            try {
                                messages = chatRepository.getMessages(chatId)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    applicationContext,
                                    "Не удалось загрузить сообщения: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }

                        ChatScreen(
                            name = chatName,
                            messages = messages,
                            currentUserId = currentUserId,
                            messageText = messageText,

                            onValueChange = { newText ->
                                messageText = newText
                            },

                            onSendClick = {
                                val textToSend = messageText.trim()

                                if (textToSend.isNotEmpty()) {
                                    coroutineScope.launch {
                                        try {
                                            chatRepository.sendMessage(
                                                chatId = chatId,
                                                text = textToSend
                                            )

                                            messageText = ""

                                            messages = chatRepository.getMessages(chatId)

                                        } catch (e: Exception) {
                                            Toast.makeText(
                                                applicationContext,
                                                "Не удалось отправить сообщение: ${e.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            },

                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }


                }
            }
        }
    }
}
