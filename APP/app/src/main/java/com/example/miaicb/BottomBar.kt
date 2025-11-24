package com.example.miaicb

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun BottomBar() {
//    var messageText by remember { mutableStateOf("") } // 输入框的文本状态
//    val keyboardController = LocalSoftwareKeyboardController.current
//    val focusManager = LocalFocusManager.current
//    Row(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(8.dp),
//        verticalAlignment = Alignment.CenterVertically
//    ) {
//        // 输入框
//        OutlinedTextField(
//            value = messageText,
//            onValueChange = { messageText = it }, // 更新输入框内容
//            modifier = Modifier
//                .weight(1f)
//                .padding(end = 8.dp),
//            placeholder = { Text("给迎新小助手发消息") },
//            singleLine = true, // 单行输入
//            shape = RoundedCornerShape(24.dp), // 圆角输入框
//            colors = TextFieldDefaults.outlinedTextFieldColors(
//                focusedBorderColor = Color.Gray,
//                unfocusedBorderColor = Color.LightGray
//            )
//        )
//
//        // 发送按钮
//        IconButton(
//            onClick = {
//
//                if (messageText.isNotBlank()) {
//                    messageText = "" // 清空输入框
//                    // 先移除焦点再隐藏键盘
//                    focusManager.clearFocus()
//                    keyboardController?.hide() // 收起键盘
//                }
//            },
//            modifier = Modifier
//                .size(48.dp)
//                .background(
//                    color = if (!messageText.isNotBlank()) Color(0xDF0088FF) else Color.Blue,
//                    shape = CircleShape
//                )
//        ) {
//            Icon(
//                imageVector = Icons.Outlined.Send,
//                contentDescription = "发送",
//                tint = Color.White
//            )
//        }
//    }
//
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInputBar(
    messageText: String,
    onMessageTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onUploadClick: () -> Unit  // 修改参数名，更通用
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = messageText,
            onValueChange = onMessageTextChange,
            leadingIcon = {
                IconButton(onClick = onUploadClick) {  // 使用传入的回调
                    Icon(painter = painterResource(id = R.drawable.upresore), contentDescription = "上传资源")
                }
            },
            trailingIcon = {
                IconButton(onClick = {

                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.micophone),
                        contentDescription = "语音输入",

                    )
                }
            },
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            placeholder = { Text("给迎新小助手发消息") },
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(24.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = Color.Gray,
                unfocusedBorderColor = Color.LightGray
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(
                onSend = {
                    onSend()
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
            )
        )

        IconButton(
            onClick = {
                onSend()
                focusManager.clearFocus()
                keyboardController?.hide()
            },
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = if (messageText.isNotBlank()) Color(0xFF0088FF)
                    else Color(0xFFCCCCCC),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Outlined.Send,
                contentDescription = "发送",
                tint = Color.White
            )
        }
    }
}