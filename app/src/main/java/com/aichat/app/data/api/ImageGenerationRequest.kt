package com.aichat.app.data.api

data class ImageGenerationRequest(
    val model: String = "dall-e-3",
    val prompt: String,
    val size: String = "1024x1024",
    val n: Int = 1
)
