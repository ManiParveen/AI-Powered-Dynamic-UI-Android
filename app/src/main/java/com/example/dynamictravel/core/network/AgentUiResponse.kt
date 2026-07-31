package com.example.dynamictravel.core.network

import com.google.gson.JsonElement

data class AgentUiResponse(
    val uiThreadId: String,
    val componentType: String,
    val metaData: ComponentMetaData,
    val payload: JsonElement
)

data class ComponentMetaData(
    val title: String
)