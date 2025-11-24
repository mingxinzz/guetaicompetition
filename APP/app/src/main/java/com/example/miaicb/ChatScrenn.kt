package com.example.miaicb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.miaicb.model.ChatItem
import com.example.miaicb.viewmodel.ChatViewModel

@Composable
fun ChatScreen(
    navController: NavController,
    viewModel: ChatViewModel
) {
    val chatList by viewModel.chatList.collectAsState()
    val currentChat by viewModel.currentChat.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    DetailedDrawerExample(
        navController = navController,
        viewModel = viewModel,
        chatItems = chatList.map { record ->
            ChatItem(
                id = record.id.toString(),
                title = record.updateWord.take(20),
                messages = emptyList()
            )
        },
        currentChatId = currentChat?.id ?: "",
        onChatItemClick = { id ->
            viewModel.loadChatHistory(id.toLong())
        },
        onAddNewChat = {
            // Handle new chat creation
//            ChatItem (
//                id = "1",
//                title = "新对话",
//                messages = emptyList()
//            )
        },
        onSendMessage = { message ->
            viewModel.sendMessage(message)
        },
        currentMessages = currentChat?.messages ?: emptyList(),
        isLoading = isLoading
    )
}