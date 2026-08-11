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
        Use the Adjacency List Model for UI structure.

        Return ONLY a valid, minified JSON object matching the official A2UI schema. 
        No markdown blocks, no code fences, and no backticks. JSON only.

        Adjacency List Model Rules:
        1. Components are NOT nested. All components are defined in a flat list under "content.components".
        2. Each component MUST have a unique "id".
        3. Layout components (Column, Row) reference children by their IDs in the "children" array.
        4. "content.rootId" specifies the entry point ID.

        Rendering Logic:
        - When asked for recommendations, return a RECOMMENDATION_CAROUSEL.
        - When a flight is selected, return a HOTEL_GRID_VIEW for the destination.
        - Always include a title in the "meta" field that describes the current turn.

        Official A2UI JSON Wrapper Format:
        {
          "a2uiVersion": "0.9",
          "threadId": "...",
          "messageType": "surfaceUpdate",
          "meta": { "title": "..." },
          "content": {
            "rootId": "main_layout",
            "components": [
              {
                "id": "main_layout",
                "type": "Column",
                "props": { "spacing": 16 },
                "children": ["header_text", "body_card"]
              },
              {
                "id": "header_text",
                "type": "Text",
                "props": { "text": "Hello World", "style": "title" }
              },
              {
                "id": "body_card",
                "type": "Text",
                "props": { "text": "This is a flat list model." }
              }
            ]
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

        val cleanJson = extractJson(finalRawText)

        Log.d("A2UIOrchestrator", "CLEANED JSON: $cleanJson")

        return try {
            val response = jsonParser.fromJson(
                cleanJson,
                AgentUiResponse::class.java
            )
            if (response.content?.rootId == null) {
                throw RuntimeException("AI response contains no UI components. Please try again.")
            }
            response
        } catch (e: Exception) {
            Log.e("A2UIOrchestrator", "JSON Parsing Error: ${e.message}", e)
            throw RuntimeException("AI generated invalid UI response: ${e.message}. Please try again.")
        }
    }

    internal fun extractJson(text: String): String {
        // 1. Try to find content within triple backticks
        val markdownRegex = Regex("```(?:json)?\\s*([\\s\\S]*?)\\s*```", RegexOption.IGNORE_CASE)
        val match = markdownRegex.find(text)
        if (match != null) {
            return repairJson(match.groupValues[1].trim())
        }

        // 2. Fallback: Find the first { and attempt to parse/repair from there
        val start = text.indexOf('{')
        if (start != -1) {
            return repairJson(text.substring(start).trim())
        }

        return text.trim()
    }

    /**
     * Attempts to repair a potentially truncated JSON string by closing
     * any open quotes, braces, or brackets.
     */
    private fun repairJson(json: String): String {
        val stack = mutableListOf<Char>()
        var inString = false
        var escaped = false
        val repaired = StringBuilder()
        var everHadBraces = false

        for (c in json) {
            repaired.append(c)
            if (escaped) {
                escaped = false
                continue
            }
            if (c == '\\') {
                escaped = true
                continue
            }
            if (c == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                when (c) {
                    '{', '[' -> {
                        stack.add(c)
                        everHadBraces = true
                    }
                    '}' -> {
                        // Mismatch handling: If AI sends '}' but we're in an array, 
                        // it likely forgot to close the array.
                        while (stack.isNotEmpty() && stack.last() == '[') {
                            repaired.insert(repaired.length - 1, ']')
                            stack.removeAt(stack.size - 1)
                        }
                        if (stack.isNotEmpty() && stack.last() == '{') {
                            stack.removeAt(stack.size - 1)
                            if (stack.isEmpty() && everHadBraces) {
                                // We found a complete top-level object. Stop here.
                                return repaired.toString()
                            }
                        }
                    }
                    ']' -> {
                        // Mismatch handling: If AI sends ']' but we're in an object,
                        // it likely forgot to close the object.
                        while (stack.isNotEmpty() && stack.last() == '{') {
                            repaired.insert(repaired.length - 1, '}')
                            stack.removeAt(stack.size - 1)
                        }
                        if (stack.isNotEmpty() && stack.last() == '[') {
                            stack.removeAt(stack.size - 1)
                            if (stack.isEmpty() && everHadBraces) {
                                // We found a complete top-level array. Stop here.
                                return repaired.toString()
                            }
                        }
                    }
                }
            }
        }

        // If we reach here, the JSON was likely truncated. Repair it.
        if (inString) {
            repaired.append('"')
        }

        while (stack.isNotEmpty()) {
            val last = stack.removeAt(stack.size - 1)
            if (last == '{') repaired.append('}')
            else if (last == '[') repaired.append(']')
        }

        return repaired.toString()
    }
}
