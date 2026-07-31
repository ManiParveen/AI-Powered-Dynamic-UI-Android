package com.example.dynamictravel.feature.travel.action

data class AppFunctionAction(
    val actionName: String,
    val parameters: Map<String, String> = emptyMap()
)