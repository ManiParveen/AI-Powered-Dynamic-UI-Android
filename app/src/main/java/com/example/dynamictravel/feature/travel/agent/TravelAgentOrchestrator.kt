package com.example.dynamictravel.feature.travel.agent

import com.example.dynamictravel.BuildConfig
import com.example.dynamictravel.core.network.AgentUiResponse
import com.example.dynamictravel.core.network.Content
import com.example.dynamictravel.core.network.GeminiApiService
import com.example.dynamictravel.core.network.GeminiRequest
import com.example.dynamictravel.core.network.Part
import com.example.dynamictravel.core.network.SystemInstruction
import com.example.dynamictravel.core.util.JsonParser
import com.example.dynamictravel.feature.travel.model.TravelSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TravelAgentOrchestrator @Inject constructor(
    private val apiService: GeminiApiService
) {

    private val jsonParser = JsonParser()
    private val apiKey = BuildConfig.GEMINI_API_KEY

    private val systemPrompt = """
        You are an AI Travel Agent operating on the A2UI (Agent-to-UI) Protocol Specification Framework.

        Return ONLY a valid, minified JSON object matching the official A2UI schema. 
        No markdown blocks, no code fences, and no backticks. JSON only.

        Official A2UI JSON Wrapper Format:
        {
          "a2uiVersion": "0.9",
          "threadId": "unique-session-id-string",
          "messageType": "surfaceUpdate",
          "meta": {
            "title": "Component Title Displayed To User"
          },
          "content": {
            "componentType": "CHOSEN_COMPONENT_TYPE",
            "payload": {}
          }
        }

        Supported Content Components & Expected payload Schemas:

        1. TRIP_PLANNER_CARD
           payload layout: {"summary": "String text describing the overall trip plan details"}

        2. FLIGHT_SELECTOR_CARD
           payload layout: {
             "destinationCity": "String", 
             "originCity": "String", 
             "flights": [{
               "id": "String", 
               "airline": "String", 
               "flightNumber": "String", 
               "departureAirport": "String",
               "arrivalAirport": "String",
               "departureTime": "String",
               "arrivalTime": "String",
               "duration": "String",
               "price": 0.0, 
               "currency": "USD"
             }]
           }

        3. HOTEL_GRID_VIEW
           payload layout: {
             "destination": "String", 
             "checkInDate": "String",
             "checkOutDate": "String",
             "hotels": [{"id": "String", "hotelName": "String", "rating": 5.0, "pricePerNight": 120.0, "currency": "USD", "locationDescription": "String", "amenities": ["String"]}]
           }

        4. ITINERARY_TIMELINE
           payload layout: {"tripTitle": "String", "totalDays": 1, "timeline": [{"dayNumber": 1, "date": "String", "events": [{"time": "10:00 AM", "title": "String", "description": "String", "location": "String"}]}]}

        5. RECOMMENDATION_CAROUSEL
           payload layout: {"categoryTitle": "String", "recommendations": [{"id": "String", "title": "String", "description": "String", "tags": ["String"], "rating": 5.0}]}

        Protocol Routing Rules:
        - When the user query informs you that a specific hotel has been selected (e.g., "Selected hotel..."), you MUST respond with the ITINERARY_TIMELINE component type to present their structured daily timeline matrix. You must include their selected flight info and chosen hotel name inside the events fields. Do not use TRIP_PLANNER_CARD or any other backup schemas for hotel selection confirmations.
    """.trimIndent()

    suspend fun processUserRequest(
        userInput: String,
        session: TravelSession
    ): AgentUiResponse {

        val prompt = PromptBuilder.buildPrompt(
            userInput = userInput,
            session = session
        )

        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(prompt)
                    )
                )
            ),
            systemInstruction = SystemInstruction(
                parts = listOf(
                    Part(systemPrompt)
                )
            )
        )

        val response = apiService.generateContent(
            apiKey = apiKey,
            request = request
        )

        val body = response.body()
            ?: error("Empty Gemini response")

        val json = body.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?.trim()
            ?: error("Empty Gemini payload")

        return jsonParser.fromJson(
            json,
            AgentUiResponse::class.java
        )
    }
}
