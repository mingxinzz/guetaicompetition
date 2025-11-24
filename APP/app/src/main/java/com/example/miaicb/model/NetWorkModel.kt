package com.example.miaicb.model

import android.graphics.Bitmap

//NetWorkModel.kt
data class ChatListResponse(
    val code: Int,
    val data: ChatListData
)

data class ChatListData(
    val total: Int,
    val records: List<ChatRecord>
)

data class ChatRecord(
    val id: Long,
    val userId: Long,
    val updateWord: String,
    val updateTime: String
)

data class ChatHistoryResponse(
    val code: Int,
    val data: List<ChatHistory>
)

data class ChatHistory(
    val id: Long,
    val topicId: Long,
    val word: String,
    val category: String,
    val createTime: String
)

data class ChatRequest(
    val category: String,
    val word: String
)

data class ChatResponse(
    val code: Int,
    val data: String
)

data class ChatItem(
    val id: String,
    val title: String,
    val messages: List<Message>
)

data class Message(
    val text: String,
    val isFromUser: Boolean,
    val imageResId: Int? = null, // Add this field for image resources
    val imageBitmap: Bitmap? = null // 新增字段用于存储上传的图片
)