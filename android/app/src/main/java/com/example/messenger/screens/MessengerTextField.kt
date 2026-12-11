package com.example.messenger.screens

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun messengerTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color(0xFF4C050C),
    unfocusedTextColor = Color(0xFF4C050C),

    focusedContainerColor = Color(0xFFF7F3E8),
    unfocusedContainerColor = Color(0xFFF7F3E8),

    focusedBorderColor = Color(0xFF4C050C),
    unfocusedBorderColor = Color(0xFF9B9180),

    focusedLabelColor = Color(0xFF4C050C),
    unfocusedLabelColor = Color(0xFF625B52),

    cursorColor = Color(0xFF4C050C),

    errorTextColor = Color(0xFFB3261E),
    errorBorderColor = Color(0xFFB3261E),
    errorLabelColor = Color(0xFFB3261E)
)