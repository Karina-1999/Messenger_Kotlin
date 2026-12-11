package com.example.messenger.screens

import androidx.compose.material3.IconButton
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.messenger.data.remote.ChatDto
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton


import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun formatChatTime(dateTime: String?): String {
    if (dateTime.isNullOrBlank()) return ""

    return try {
        Instant.parse(dateTime)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e: Exception) {
        ""
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    email: String = "",
    navController: NavController,
    chats: List<ChatDto>,
    isLoading: Boolean,
    onCreateChat: (String) -> Unit
){
    var searchQuery by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(false) }
    val searchHistory = remember { mutableStateListOf<String>() }
    var showCreateChatDialog by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }

    val filteredChats = remember(chats, searchQuery) {
        val query = searchQuery.trim()

        if (query.isBlank()) {
            chats
        } else {
            chats.filter { chat ->
                chat.title.contains(query, ignoreCase = true) ||
                        chat.lastMessage.contains(query, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .background(color = Color(0xFFE3DFCE))
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 35.dp, start = 20.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Сообщения",
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4C050C),
                modifier = Modifier
                    .weight(1f),
                textAlign = TextAlign.Start
            )
            IconButton(onClick = {
                showCreateChatDialog = true
            }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Создать",
                    tint = Color(0xFF4C050C)
                )
            }
        }
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onSearch = { query ->
                        isActive = false

                        if (query.isNotBlank() && !searchHistory.contains(query)) {
                            searchHistory.add(0, query)
                        }
                    },
                    expanded = isActive,
                    onExpandedChange = { isActive = it },
                    placeholder = {
                        Text("Поиск по чатам и сообщениям")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Поиск"
                        )
                    },
                    trailingIcon = {
                        if (isActive) {
                            IconButton(onClick = {
                                if (searchQuery.isNotEmpty()) {
                                    searchQuery = ""
                                } else {
                                    isActive = false
                                }
                            })
                            {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Очистить"
                                )
                            }
                        }
                    }
                )
            },
            expanded = isActive,
            windowInsets = WindowInsets(top = 0.dp),
            onExpandedChange = { isActive = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            colors = SearchBarDefaults.colors(
                containerColor = Color(0xFFEAE4D5)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                searchHistory.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                searchQuery = item
                                isActive = false
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Text(text = item)
                    }
                }
            }
        }
        if (showCreateChatDialog) {
            AlertDialog(
                onDismissRequest = {
                    showCreateChatDialog = false
                    username = ""
                },
                title = {
                    Text("Новый чат")
                },
                text = {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF4C050C),
                            unfocusedTextColor = Color(0xFF4C050C),
                            focusedLabelColor = Color(0xFF4C050C),
                            unfocusedLabelColor = Color(0xFF4C050C),
                            cursorColor = Color(0xFF4C050C),
                            focusedBorderColor = Color(0xFF4C050C),
                            unfocusedBorderColor = Color(0xFF4C050C)
                        ),
                        label = {
                            Text("Имя пользователя")
                        },
                        placeholder = {
                            Text("Введите username")
                        },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onCreateChat(username.trim())
                            showCreateChatDialog = false
                            username = ""
                        },
                        enabled = username.isNotBlank()
                    ) {
                        Text("Создать")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showCreateChatDialog = false
                            username = ""
                        }
                    ) {
                        Text("Отмена")
                    }
                },
                containerColor = Color(0xFFE3DFCE),
                titleContentColor = Color(0xFF4C050C),
                textContentColor = Color(0xFF4C050C)
            )
        }


        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                isLoading -> {
                    item {
                        Text(
                            text = "Загружаем чаты...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            textAlign = TextAlign.Center,
                            color = Color(0xFF4C050C)
                        )
                    }
                }

                filteredChats.isEmpty() && searchQuery.isNotBlank() -> {
                    item {
                        Text(
                            text = "Ничего не найдено",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            textAlign = TextAlign.Center,
                            color = Color(0xFF4C050C)
                        )
                    }
                }

                filteredChats.isEmpty() -> {
                    item {
                        Text(
                            text = "У вас пока нет чатов",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            textAlign = TextAlign.Center,
                            color = Color(0xFF4C050C)
                        )
                    }
                }

                else -> {
                    items(filteredChats, key = { it.id }) { chat ->
                        ChatItem(
                            name = chat.title,
                            lastMessage = chat.lastMessage,
                            time = formatChatTime(chat.lastMessageAt),
                            onClick = {
                                navController.navigate(
                                    "chat/${chat.id}/${Uri.encode(chat.title)}"
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}