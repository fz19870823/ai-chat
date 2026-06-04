package com.aichat.app.data.datastore

data class ApiConfig(
    val chatBaseUrl: String = "",
    val chatApiKey: String = "",
    val chatModelName: String = "gpt-3.5-turbo",
    val useSharedApi: Boolean = false,
    val imageBaseUrl: String = "",
    val imageApiKey: String = "",
    val imageModelName: String = "dall-e-3"
)
