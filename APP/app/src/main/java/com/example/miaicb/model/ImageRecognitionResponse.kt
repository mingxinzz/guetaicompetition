package com.example.miaicb.model

// ImageRecognitionResponse.kt

data class ImageRecognitionResponse(
    val result: List<RecognitionResult>,
    val log_id: Long
)

data class RecognitionResult(
    val score: Double,
    val name: String
)