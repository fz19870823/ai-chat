package com.aichat.app.data.api

import com.google.gson.annotations.SerializedName

data class ModelListResponse(
    val data: List<ModelInfo>? = null,
    // 备选格式：某些 API 用 models 字段
    val models: List<ModelInfo>? = null
) {
    fun getModelList(): List<ModelInfo> = data ?: models ?: emptyList()
}

data class ModelInfo(
    val id: String = "",
    // 备选字段名
    val name: String = "",
    // Grok API 等返回的友好名称
    @SerializedName("display_name")
    val displayName: String = ""
) {
    fun effectiveId(): String = id.ifEmpty { name }
    fun displayLabel(): String = displayName.ifEmpty { effectiveId() }
}
