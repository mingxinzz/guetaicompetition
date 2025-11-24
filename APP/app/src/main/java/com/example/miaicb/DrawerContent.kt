package com.example.miaicb

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.miaicb.model.ChatItem

// 修改后的 DrawerContent.kt
@Composable
fun DrawerContent(
    navController: NavController,
    chatItems: List<ChatItem>,
    currentChatId: String,
    onChatItemClick: (String) -> Unit,
    onAddNewChat: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.padding(16.dp).clickable { navController.navigate("schoolDetail") },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "桂林电子科技大学简介",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "校园介绍")
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "对话列表",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.weight(1f))
//                IconButton(onClick = onAddNewChat) {
//                    Icon(Icons.Default.Add, contentDescription = "新建对话")
//                }
            }

            HorizontalDivider()

            chatItems.forEach { chat ->
                val selected = chat.id == currentChatId
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = chat.title,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color(0xFF1565C0) else Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = selected,
                    onClick = { onChatItemClick(chat.id) },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedContainerColor = Color.Transparent,
                        selectedContainerColor = Color(0xFFE3F2FD),
                        unselectedTextColor = Color.White,
                        selectedTextColor = Color(0xFF1565C0)
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(Color.White)
                .clickable { navController.navigate("userinfo") }
        ) {
            HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))
            Row(
                modifier = Modifier.padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(52.dp)
                        .height(52.dp)
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.image13),
                        contentDescription = "用户头像",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "2200310312")
                }
            }
        }
    }
}