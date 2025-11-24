package com.example.miaicb.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miaicb.R
import com.example.miaicb.model.ChatItem
import com.example.miaicb.model.ChatRecord
import com.example.miaicb.model.ChatRequest
import com.example.miaicb.model.Message
import com.example.miaicb.request.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val apiService = RetrofitClient.apiService
    private val TAG = "ChatViewModel"

    private val _chatList = MutableStateFlow<List<ChatRecord>>(emptyList())
    val chatList = _chatList.asStateFlow()

    private val _currentChat = MutableStateFlow<ChatItem?>(null)
    val currentChat = _currentChat.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun loadChatList() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d(TAG, "Loading chat list...")
                val response = apiService.getChatList()
                if (response.code == 1) {
                    Log.d(TAG, "Successfully loaded chat list with ${response.data.records.size} records")
                    _chatList.value = response.data.records
                } else {
                    Log.e(TAG, "Failed to load chat list: API returned code ${response.code}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception while loading chat list: ${e.message}", e)
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadChatHistory(topicId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d(TAG, "Loading chat history for topic $topicId")
                val response = apiService.getChatHistory(topicId)
                if (response.code == 1) {
                    Log.d(TAG, "Successfully loaded chat history with ${response.data.size} messages")
                    val messages = response.data.map {
                        Message(
                            text = it.word,
                            isFromUser = it.category == "1"
                        )
                    }
                    _currentChat.value = ChatItem(
                        id = topicId.toString(),
                        title = messages.firstOrNull()?.text ?: "新对话",
                        messages = messages
                    )
                } else {
                    Log.e(TAG, "Failed to load chat history: API returned code ${response.code}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception while loading chat history: ${e.message}", e)
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun startNewChat() {
        Log.d(TAG, "Starting new chat")
        _currentChat.value = ChatItem(
            id = System.currentTimeMillis().toString(),
            title = "新对话",
            messages = emptyList()
        )
    }

    fun sendMessage(message: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d(TAG, "Sending message: $message")
                // Add user message immediately
                val current = _currentChat.value ?: run {
                    val newChat = ChatItem(
                        id = System.currentTimeMillis().toString(),
                        title = message.take(20),
                        messages = mutableListOf()
                    )
                    _currentChat.value = newChat
                    newChat
                }

                val newMessages = current.messages.toMutableList()
                newMessages.add(Message(message, true))
                _currentChat.value = current.copy(messages = newMessages)

                // Send to server
                val response = apiService.sendMessage(ChatRequest("1", message))
                if (response.code == 1) {
                    Log.d(TAG, "Message sent successfully, response: ${response.data}")

                    _currentChat.value = current.copy(
                        title = newMessages.firstOrNull()?.text ?: "新对话",
                        messages = newMessages
                    )

                    when (message) {
                        "相思湖在哪？" -> {
                            newMessages.add(
                                Message(
                                    text = response.data,
                                    isFromUser = false
                                )
                            )
                            newMessages.add(
                                Message(
                                    text = "这是相思湖的位置",
                                    isFromUser = false,
                                    imageResId = R.drawable.xiangsi
                                )
                            )
                        }
                        "图书馆在哪里？" -> {
                            newMessages.add(
                                Message(
                                    text = response.data,
                                    isFromUser = false
                                )
                            )
                            newMessages.add(
                                Message(
                                    text = "这是图书馆的位置",
                                    isFromUser = false,
                                    imageResId = R.drawable.library
                                )
                            )
                        }
                        else -> {
                            newMessages.add(
                                Message(
                                    text = response.data,
                                    isFromUser = false
                                )
                            )
                        }
                    }
                } else {
                    Log.e(TAG, "Failed to send message: API returned code ${response.code}")
                    // Add error message to chat
                    newMessages.add(
                        Message(
                            text = "发送消息失败，请重试",
                            isFromUser = false
                        )
                    )
                    _currentChat.value = current.copy(messages = newMessages)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception while sending message: ${e.message}", e)
                e.printStackTrace()
                // Add error message to chat
                val current = _currentChat.value ?: return@launch
                val newMessages = current.messages.toMutableList()
                newMessages.add(
                    Message(
                        text = "发送消息时出错: ${e.message}",
                        isFromUser = false
                    )
                )
                _currentChat.value = current.copy(messages = newMessages)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private val _selectedImage = MutableStateFlow<Bitmap?>(null)

    fun uploadImage(base64Image: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d(TAG, "Uploading image for plant recognition")
                // 1. 先显示图片
                val bytes = android.util.Base64.decode(base64Image, android.util.Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                _selectedImage.value = bitmap

                val current = _currentChat.value ?: run {
                    val newChat = ChatItem(
                        id = System.currentTimeMillis().toString(),
                        title = "植物识别",
                        messages = mutableListOf()
                    )
                    _currentChat.value = newChat
                    newChat
                }

                val newMessages = current.messages.toMutableList()
                newMessages.add(
                    Message(
                        text = "上传的植物图片",
                        isFromUser = true,
                        imageBitmap = bitmap
                    )
                )
                _currentChat.value = current.copy(messages = newMessages)

                // 2. 发送识别请求
                val response = RetrofitClient.baiduApiService.recognizePlant(
                    image = base64Image
                )

                if (response.result.isNotEmpty()) {
                    Log.d(TAG, "Plant recognition successful with ${response.result.size} results")
                    val topResult = response.result.maxByOrNull { it.score }
                    topResult?.let { result ->
                        newMessages.add(
                            Message(
                                text = "识别结果: ${result.name} (置信度: ${"%.2f".format(result.score * 100)}%)",
                                isFromUser = false
                            )
                        )
                        _currentChat.value = current.copy(
                            title = "植物识别: ${result.name}",
                            messages = newMessages
                        )
                    }
                } else {
                    Log.e(TAG, "Plant recognition returned empty results")
                    newMessages.add(
                        Message(
                            text = "未能识别到植物，请尝试更清晰的图片",
                            isFromUser = false
                        )
                    )
                    _currentChat.value = current.copy(messages = newMessages)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Exception during plant recognition: ${e.message}", e)
                e.printStackTrace()
                // 显示错误消息
                val current = _currentChat.value ?: return@launch
                val newMessages = current.messages.toMutableList()
                newMessages.add(
                    Message(
                        text = "植物识别失败: 这是啥~~",
                        isFromUser = false
                    )
                )
                _currentChat.value = current.copy(messages = newMessages)
            } finally {
                _isLoading.value = false
            }
        }
    }
}