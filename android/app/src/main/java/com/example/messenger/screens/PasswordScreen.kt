
package com.example.messenger.screens

import android.R.attr.onClick
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation.Companion.keyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction

@Composable
fun PasswordScreen(
    navController: NavController,
    email: String,
    onRegister: (
        String,
        String,
        String,
        String,
        (String?) -> Unit
    ) -> Unit
){
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var password2 by remember { mutableStateOf("") }

    var usernameError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var passwordVisible2 by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    val usernameFocus = remember { FocusRequester() }
    val displayNameFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val password2Focus = remember { FocusRequester() }

    Column(
        modifier = Modifier
            .background(Color(0xFFE3DFCE))
            .padding(vertical = 24.dp, horizontal = 24.dp)
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopStart
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад"
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Создание аккаунта",
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4C050C)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Заполните данные для регистрации",
                color = Color(0xFF625B52),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it
                    usernameError = null
                    formError = null
                },
                label = { Text("Имя пользователя") },
                placeholder = { Text("Например, karina_dev") },
                shape = CircleShape,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
                    .focusRequester(usernameFocus),
                isError = usernameError != null,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { displayNameFocus.requestFocus() }
                ),
                colors = messengerTextFieldColors(),
                supportingText = {
                    if (usernameError != null) {
                        Text(
                            text = usernameError!!,
                            color = Color(0xFFB3261E)
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = displayName,
                onValueChange = {
                    displayName = it
                    formError = null
                },
                label = { Text("Отображаемое имя") },
                placeholder = { Text("Как вас будут видеть другие") },
                shape = CircleShape,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocus.requestFocus() }
                ),
                colors = messengerTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
                    .focusRequester(displayNameFocus)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    formError = null
                },
                label = { Text("Введите пароль") },
                shape = CircleShape,
                singleLine = true,
                colors = messengerTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
                    .focusRequester(passwordFocus),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardActions = KeyboardActions(
                    onNext = { password2Focus.requestFocus() }
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                trailingIcon = {
                    val image = if (passwordVisible) {
                        Icons.Filled.Visibility
                    } else {
                        Icons.Filled.VisibilityOff
                    }

                    IconButton(onClick = {
                        passwordVisible = !passwordVisible
                    }) {
                        Icon(imageVector = image, contentDescription = null)
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password2,
                onValueChange = {
                    password2 = it
                    formError = null
                },
                label = { Text("Повторите пароль") },
                singleLine = true,
                shape = CircleShape,
                colors = messengerTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
                    .focusRequester(password2Focus),
                visualTransformation = if (passwordVisible2) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()}),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                trailingIcon = {
                    val image = if (passwordVisible2) {
                        Icons.Filled.Visibility
                    } else {
                        Icons.Filled.VisibilityOff
                    }

                    IconButton(onClick = {
                        passwordVisible2 = !passwordVisible2
                    }) {
                        Icon(imageVector = image, contentDescription = null)
                    }
                }
            )

            if (formError != null) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = formError!!,
                    color = Color(0xFFB3261E),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val cleanUsername = username.trim()
                    val cleanDisplayName = displayName.trim()

                    when {
                        cleanUsername.isBlank() -> {
                            usernameError = "Введите имя пользователя"
                        }

                        cleanDisplayName.isBlank() -> {
                            formError = "Введите отображаемое имя"
                        }

                        password.length < 8 -> {
                            formError = "Пароль должен содержать минимум 8 символов"
                        }

                        password != password2 -> {
                            formError = "Пароли не совпадают"
                        }

                        else -> {
                            usernameError = null
                            formError = null
                            isLoading = true

                            onRegister(
                                email,
                                cleanUsername,
                                cleanDisplayName,
                                password
                            ) { errorCode ->

                                isLoading = false

                                when (errorCode) {
                                    "USERNAME_TAKEN" -> {
                                        usernameError = "Это имя пользователя уже занято"
                                    }

                                    "EMAIL_TAKEN" -> {
                                        formError = "Этот email уже зарегистрирован"
                                    }

                                    null -> {
                                        // Регистрация прошла успешно.
                                        // Переход на следующий экран выполнит MainActivity.
                                    }

                                    else -> {
                                        formError = "Не удалось создать аккаунт. Попробуйте ещё раз."
                                    }
                                }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4C050C),
                    contentColor = Color(0xFFE3DFCE)
                )
            ) {
                Text(
                    text = if (isLoading) "Создаём аккаунт..." else "Создать аккаунт",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
