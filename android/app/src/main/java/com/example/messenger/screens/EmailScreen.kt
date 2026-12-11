package com.example.messenger.screens


import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController


@Composable
fun EmailScreen(navController: NavController) {
    var text by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }

    val emailRegex = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    Column(
    modifier = Modifier
        .fillMaxSize()
        .background(color = Color(0xFFE3DFCE))
        .padding(horizontal = 24.dp, vertical = 40.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.TopStart
        ) {
            IconButton(onClick = {
                navController.popBackStack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад"
                )
            }

        }

        Column(
            modifier = Modifier
                .weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Регистрация",
                fontSize = 28.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4C050C)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Введите почту для создания аккаунта",
                color = Color(0xFF625B52),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(15.dp))

            OutlinedTextField(
                value = text,
                onValueChange = { newValue ->
                    text = newValue
                    emailError = null
                },
                label = { Text("Введите email") },
                shape = CircleShape,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        val email = text.trim()

                        when {
                            email.isBlank() -> {
                                emailError = "Введите адрес электронной почты"
                            }

                            !emailRegex.matches(email) -> {
                                emailError = "Проверьте правильность email"
                            }

                            else -> {
                                emailError = null
                                val encodedEmail = Uri.encode(email)
                                navController.navigate("password/$encodedEmail")
                            }
                        }
                    }
                ),
                isError = emailError != null,
                colors = messengerTextFieldColors(),
                supportingText = {
                    emailError?.let { error ->
                        Text(text = error)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(5.dp))

            TextButton(onClick = {
                navController.navigate("login")
            }) {
                Text(text = "Есть аккаунт",
                    color = Color(0xFF4C050C))
            }
            Spacer(modifier = Modifier.height(60.dp))

            Button(
                onClick = {
                    val email = text.trim()

                    when {
                        email.isBlank() -> {
                            emailError = "Введите адрес электронной почты"
                        }

                        !emailRegex.matches(email) -> {
                            emailError = "Проверьте правильность email"
                        }

                        else -> {
                            emailError = null
                            val encodedEmail = Uri.encode(email)
                            navController.navigate("password/$encodedEmail")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .semantics { contentDescription = "Начать" },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4C050C),
                    contentColor = Color(0xFFE3DFCE)
                ),
            ) {
                Text(
                    text = "Продолжить",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

