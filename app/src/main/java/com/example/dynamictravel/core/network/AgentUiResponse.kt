package com.example.dynamictravel.core.network

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class AgentUiResponse(
    @SerializedName("a2uiVersion") val a2uiVersion: String = "0.9",
    @SerializedName("threadId", alternate = ["uiThreadId"]) val uiThreadId: String?,
    @SerializedName("messageType") val messageType: String = "surfaceUpdate",
    @SerializedName("meta", alternate = ["metaData"]) val metaData: MetaData?,
    @SerializedName("content") val content: AgentUiContent?
) {
    val componentType: String get() = content?.componentType.orEmpty()
    val payload: JsonElement get() = content?.payload ?: com.google.gson.JsonObject()
}

data class AgentUiContent(
    @SerializedName("componentType") val componentType: String?,
    @SerializedName("payload") val payload: JsonElement?
)

data class MetaData(
    @SerializedName("title") val title: String?
)
