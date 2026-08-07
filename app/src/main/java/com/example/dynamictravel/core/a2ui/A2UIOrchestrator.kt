package com.example.dynamictravel.core.a2ui

import android.util.Log
import com.example.dynamictravel.core.network.AgentUiResponse
import com.example.dynamictravel.core.util.JsonParser
import com.google.adk.kt.agents.Instruction
import com.google.adk.kt.agents.LlmAgent
import com.google.adk.kt.runners.InMemoryRunner
import com.google.adk.kt.models.Model
import com.google.adk.kt.types.Content
import com.google.adk.kt.types.Role
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class A2UIOrchestrator @Inject constructor(
    private val model: Model,
    private val jsonParser: JsonParser
) {

    private val baseSystemInstruction = """
        You are an AI Agent operating on the A2UI (Agent-to-UI) Protocol Specification Framework.

        Return ONLY a valid, minified JSON object matching the official A2UI schema. 
        No markdown blocks, no code fences, and no backticks. JSON only.

        Official A2UI JSON Wrapper Format:
        {
          "a2uiVersion": "0.9",
          "threadId": "CRITICAL: Set this to the Exact System Thread ID value provided in the session context prompt",
          "messageType": "surfaceUpdate",
          "meta": {
            "title": "Component Title Displayed To User"
          },
          "content": {
            "componentType": "CHOSEN_COMPONENT_TYPE",
            "payload": {}
          }
        }
    """.trimIndent()

    suspend fun processRequest(
        userInput: String,
        additionalInstructions: String = "",
        activeThreadId: String
    ): AgentUiResponse {
        val fullInstruction = "$baseSystemInstruction\n\n$additionalInstructions"
        
        val agent = LlmAgent(
            name = "A2UI-Agent",
            model = model,
            instruction = Instruction(fullInstruction)
        )

        val runner = InMemoryRunner(agent)
        
        val promptText = """
            System Context: ThreadId is $activeThreadId
            
            User Input: $userInput
        """.trimIndent()

        val newMessage = Content.fromText(Role.USER, promptText)
        
        val responseBuilder = StringBuilder()
        
        runner.runAsync(
            userId = "default-user",
            sessionId = activeThreadId,
            newMessage = newMessage
        ).collect { event ->
            val content = event.content
            if (content != null) {
                val text = content.parts.joinToString("") { it.text ?: "" }
                responseBuilder.append(text)
            }
        }

        val finalRawText = responseBuilder.toString().trim()
        if (finalRawText.isBlank()) {
            error("Empty AI response from ADK Agent")
        }
        
        Log.d("A2UIOrchestrator", "RAW ADK RESPONSE: $finalRawText")

        val cleanJson = finalRawText
            .replace(Regex("^```json", RegexOption.IGNORE_CASE), "")
            .replace(Regex("^```", RegexOption.IGNORE_CASE), "")
            .replace(Regex("```$", RegexOption.IGNORE_CASE), "")
            .trim()

        Log.d("A2UIOrchestrator", "CLEANED JSON: $cleanJson")

        return jsonParser.fromJson(
            cleanJson,
            AgentUiResponse::class.java
        )
    }
}
