package com.aichat.app.data.api

data class ImageGenerationResponse(
    val data: List<ImageData>
)

data class ImageData(
    val url: String,
    val b64_json: String? = null
)
