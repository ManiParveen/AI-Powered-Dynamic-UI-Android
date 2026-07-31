package com.example.dynamictravel.core.network

import androidx.annotation.Keep

@Keep
data class GeminiRequest(
    val contents: List<Content>,
    val systemInstruction: SystemInstruction? = null
)

@Keep
data class Content(
    val parts: List<Part>
)

@Keep
data class Part(
    val text: String
)

@Keep
data class SystemInstruction(
    val parts: List<Part>
)

@Keep
data class GeminiResponse(
    val candidates: List<Candidate>?
)

@Keep
data class Candidate(
    val content: GeminiContent?
)

@Keep
data class GeminiContent(
    val parts: List<GeminiPart>?
)

@Keep
data class GeminiPart(
    val text: String?
)