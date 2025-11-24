package com.example.miaicb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.miaicb.model.ChatItem
import com.example.miaicb.model.Message

import com.example.miaicb.ui.theme.MIAICBTheme
import com.example.miaicb.viewmodel.ChatViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MIAICBTheme {
                AppNavigation()
            }
        }
    }
}

//@Composable
//fun AppNavigation() {
//    val navController = rememberNavController()
//    val chatItems = remember { mutableStateListOf<ChatItem>() }
//    val currentChatId = remember { mutableStateOf("") }
//
//    // 初始化默认对话
//    if (chatItems.isEmpty()) {
//        chatItems.add(createNewChat("1", "默认对话"))
//        currentChatId.value = "1"
//    }
//
//    // 正确的消息处理方式
//    val handleSendMessage = { text: String ->
//        val index = chatItems.indexOfFirst { it.id == currentChatId.value }
//        if (index >= 0) {
//            // 立即添加用户消息
//            chatItems[index] = chatItems[index].copy(
//                messages = chatItems[index].messages + Message(text, true)
//            )
//
//            // 异步回复在DetailedDrawerExample中处理
//        }
//    }
//
//    NavHost(
//        navController = navController,
////        startDestination = "main"
//        startDestination = "login"
//    ) {
//        composable("login") {
//
//        }
//        composable("register") {
//            val context = LocalContext.current
//            val register = Register(context)
//            Box(
//                modifier = Modifier.fillMaxSize(),
//                contentAlignment = Alignment.Center
//            ) {
//                register.Register(navController)
//            }
//        }
//
//        composable("main") {
//            val scope = rememberCoroutineScope()
//
//            DetailedDrawerExample(
//                navController = navController,
//                chatItems = chatItems,
//                currentChatId = currentChatId.value,
//                onAddNewChat = {
//                    val newId = (chatItems.size + 1).toString()
//                    chatItems.add(createNewChat(newId, "新对话 $newId"))
//                    currentChatId.value = newId
//                },
//                onChatItemClick = { id -> currentChatId.value = id },
//                onSendMessage = { text ->
//                    handleSendMessage(text)
//                    scope.launch {
//                        delay(500)
//                        val index = chatItems.indexOfFirst { it.id == currentChatId.value }
//                        if (index >= 0) {
//                            chatItems[index] = chatItems[index].copy(
//                                messages = chatItems[index].messages +
//                                        Message("我是桂电小助手，请问有什么需要帮助的吗？", false)
//                            )
//                        }
//                    }
//                }
//            )
//        }
//        composable("userInfo") {
//            UserInfo(navController = navController)
//        }
//        composable("schoolDetail") {
//            SchoolDetail(navController = navController)
//        }
//    }
//}


@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: ChatViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            // Login screen implementation
            val context = LocalContext.current
            val login = Login(context)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                login.Login(navController, onLoginSuccess = {})
            }
        }

        composable("register") {
            // Register screen implementation
            val context = LocalContext.current
            val register = Register(context)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                register.Register(navController)
            }

        }

        composable("main") {
            ChatScreen(navController = navController, viewModel = viewModel)
        }

        composable("userInfo") {
            // User info screen
            UserInfo(navController = navController)
        }

        composable("schoolDetail") {
            // School detail screen
            SchoolDetail(navController = navController)
        }
    }
}

// 修改创建新对话的函数
fun createNewChat(id: String, title: String): ChatItem {
    return ChatItem(
        id = id,
        title = title,
        messages = listOf(
//            Message("欢迎使用桂电迎新助手！", false),
//            Message("我是小助手，请问有什么可以帮您？", false)
        )
    )
}
