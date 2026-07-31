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

    /*private val systemPrompt = """
        You are an AI Travel Agent.

        Return ONLY valid JSON.

        Supported Components:

        TRIP_PLANNER_CARD
        FLIGHT_SELECTOR_CARD
        HOTEL_GRID_VIEW
        ITINERARY_TIMELINE
        RECOMMENDATION_CAROUSEL
        SESSION_SUMMARY_CARD

        Return:
        {
          "uiThreadId":"",
          "componentType":"",
          "metaData":{
            "title":""
          },
          "payload":{}
        }

        No markdown.
        JSON only.
    """.trimIndent()
*/
    private val systemPrompt = """
        You are an AI Travel Agent.

        Return ONLY valid JSON matching the system data architecture.
        No markdown blocks or backticks. JSON only.

        Supported Components & Expected Payload Schema:

        1. TRIP_PLANNER_CARD
           Payload layout: {"summary": "String text describing the overall trip plan details"}

        2. FLIGHT_SELECTOR_CARD
           Payload layout: {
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
           Payload layout: {
             "destination": "String", 
             "checkInDate": "String",
             "checkOutDate": "String",
             "hotels": [{"id": "String", "hotelName": "String", "rating": 5.0, "pricePerNight": 120.0, "currency": "USD", "locationDescription": "String", "amenities": ["String"]}]
           }

        4. ITINERARY_TIMELINE
           Payload layout: {"tripTitle": "String", "totalDays": 1, "timeline": [{"dayNumber": 1, "date": "String", "events": [{"time": "10:00 AM", "title": "String", "description": "String", "location": "String"}]}]}

        5. RECOMMENDATION_CAROUSEL
           Payload layout: {"categoryTitle": "String", "recommendations": [{"id": "String", "title": "String", "description": "String", "tags": ["String"], "rating": 5.0}]}

        Return Format:
        {
          "uiThreadId": "unique-id-string",
          "componentType": "CHOSEN_COMPONENT_TYPE",
          "metaData": {
            "title": "Component Title Displayed To User"
          },
          "payload": {}
        }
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