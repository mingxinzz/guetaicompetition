package com.example.miaicb.request



// request/RetrofitClient.kt

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "http://192.168.31.10:8080/"
    private const val TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE3NTA0NjM5ODQsInVzZXJJZCI6NX0.wBIYO7VoqTvPqdgo143JFu0YigFClFdt38niI8sNsq8"

    val apiService: ApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(120, TimeUnit.SECONDS)  // 2 minutes
            .readTimeout(120, TimeUnit.SECONDS)     // 2 minutes
            .writeTimeout(120, TimeUnit.SECONDS)    // 2 minutes
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("token", "$TOKEN")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // 添加百度API服务
    private const val BAIDU_BASE_URL = "https://aip.baidubce.com/"
    val baiduApiService: ApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(120, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        Retrofit.Builder()
            .baseUrl(BAIDU_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}