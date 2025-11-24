package com.example.miaicb.request


import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

import com.example.miaicb.model.*
import retrofit2.http.*
// request/ApiService.kt
interface ApiService {
    @GET("ai/page")
    suspend fun getChatList(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): ChatListResponse

    @GET("ai/{topicId}")
    suspend fun getChatHistory(
        @Path("topicId") topicId: Long
    ): ChatHistoryResponse

    @POST("ai/chat")
    suspend fun sendMessage(
        @Body request: ChatRequest
    ): ChatResponse

    @FormUrlEncoded
    @POST("rest/2.0/image-classify/v1/plant")
    suspend fun recognizePlant(
        @Field("image") image: String,
        @Query("access_token") accessToken: String = "24.9c16ec8b76e73732478089838dfd7627.2592000.1745156918.282335-118144160"
    ): ImageRecognitionResponse

}
