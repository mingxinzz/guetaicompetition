package com.example.miaicb

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.example.miaicb.model.ChatItem
import com.example.miaicb.model.Message
import com.example.miaicb.utils.ImageUtils
import com.example.miaicb.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun DetailedDrawerExample(
//    navController : NavController
//) {
//    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
//    val scope = rememberCoroutineScope()
//    // 控制弹窗显示的状态
//    var showMap by remember { mutableStateOf(false) }
//    var hasMessages by remember { mutableStateOf(false) }
//
//    ModalNavigationDrawer(
//        drawerContent = {
//            ModalDrawerSheet(
//                drawerContainerColor = Color.White, // 设置抽屉背景为白色
//            ) {
//                // 抽屉内容
//                DrawerContent(navController)
//            }
//        },
//        drawerState = drawerState
//    ) {
//        Scaffold(
//            topBar = {
//                CenterAlignedTopAppBar(
//                    colors = TopAppBarDefaults.topAppBarColors(
//                        containerColor = Color.White // 设置 TopAppBar 背景为白色
//                    ),
//                    title = {
//                        Text(
//                            text = "新对话",
//                            fontSize = 20.sp,
//                            fontWeight = FontWeight.Bold,
//                        )
//                            },
//                    navigationIcon = {
//                        IconButton(onClick = {
//                            scope.launch {
//                                if (drawerState.isClosed) {
//                                    drawerState.open()
//                                } else {
//                                    drawerState.close()
//                                }
//                            }
//                        }) {
//                            Icon(Icons.Default.Menu, contentDescription = "Menu")
//                        }
//                    },
//                    actions = {
//                        IconButton(onClick = {
//                            // 处理消息图标点击事件
//
//                        }) {
//                            Icon(
//                                painter = painterResource(id = R.drawable.addchat),
//                                contentDescription = "Message",
//                                modifier = Modifier.size(32.dp),
//                                tint = Color.Black
//                            )
//                        }
//                    },
//                )
//            },
//            bottomBar = {
//                BottomAppBar(
//                    containerColor = Color.White,
//                    contentColor = Color.White,
//                ) {
//                    //底部导航栏
//                    BottomBar()
//                }
//            },
//            floatingActionButton = {
//
//            },
//            containerColor = Color.White,
//        ) { innerPadding ->
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(innerPadding),
//                contentAlignment = Alignment.Center
//            ) {
//                if (!hasMessages) { // 当没有消息时显示
//                    Column(
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.Center
//                    ) {
//                        Image(
//                            painter = painterResource(id = R.drawable.logo),
//                            contentDescription = "Logo",
//                            modifier = Modifier.size(64.dp)
//                        )
//                        Text(
//                            text = "嗨！我是桂电迎新小助手",
//                            fontWeight = FontWeight.Bold,
//                            fontSize = 22.sp)
//                        Spacer(modifier = Modifier.size(8.dp))
//                        Text(
//                            text = "我可以帮助你探索校园的各个地方,并且带领你",
//                            fontSize = 16.sp,
//                            color = Color.Gray
//                        )
//                        Text(
//                            text = "了解桂电校园的独特文化~~",
//                            fontSize = 16.sp,
//                            color = Color.Gray
//                            )
//                    }
//                }
//            }
//        }
//    }
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedDrawerExample(
    navController: NavController,
    chatItems: List<ChatItem>,
    viewModel: ChatViewModel,
    currentChatId: String,
    onChatItemClick: (String) -> Unit,
    onAddNewChat: () -> Unit,
    onSendMessage: (String) -> Unit,
    currentMessages: List<Message>,
    isLoading: Boolean
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showMap by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }

    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                val base64 = ImageUtils.uriToBase64(context, uri)
                base64?.let { viewModel.uploadImage(it) }
            }
        }
    )


    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.White) {
                DrawerContent(
                    navController = navController,
                    chatItems = chatItems,
                    currentChatId = currentChatId,
                    onChatItemClick = { id ->
                        onChatItemClick(id)
                        scope.launch { drawerState.close() }
                    },
                    onAddNewChat = onAddNewChat
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                    title = {
                        Text(
                            text = chatItems.find { it.id == currentChatId }?.title ?: "新对话",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            viewModel.loadChatList()
                            scope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "菜单")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            viewModel.startNewChat()
                            messageText = ""
                        }) {
                            Icon(
                                painter = painterResource(id = R.drawable.addchat),
                                contentDescription = "新建对话",
                                modifier = Modifier.size(32.dp),
                                tint = Color.Black
                            )
                        }
                    }
                )
            },

            bottomBar = {
                BottomAppBar(containerColor = Color.White) {
                    ChatInputBar(
                        messageText = messageText,
                        onMessageTextChange = { messageText = it },
                        onSend = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(messageText)
                                messageText = ""
                            }
                        },
                        onUploadClick = {
                            imagePickerLauncher.launch("image/*")
                        },
                    )
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    containerColor = Color.White,
                    onClick = { showMap = true }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.mapicon),
                        contentDescription = "地图",
                        modifier = Modifier.size(32.dp),
                        tint = Color.Blue
                    )
                }
            },
            containerColor = Color.White
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    ChatMessages(
                        messages = currentMessages,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp)
                    )
                }

                if (showMap) {
                    AlertDialog(
                        onDismissRequest = { showMap = false },
                        modifier = Modifier.fillMaxSize(),
                        properties = DialogProperties(usePlatformDefaultWidth = false)
                    ) {
                        MapView(onClose = { showMap = false })
                    }
                }
            }
        }
    }
}

