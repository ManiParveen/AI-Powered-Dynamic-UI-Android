package com.example.dynamictravel.feature.travel.agent

import com.example.dynamictravel.core.a2ui.A2UIOrchestrator
import com.example.dynamictravel.core.network.AgentUiResponse
import com.example.dynamictravel.feature.travel.model.TravelSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TravelAgentOrchestrator @Inject constructor(
    private val a2uiOrchestrator: A2UIOrchestrator
) {

    private val travelSystemInstruction = """
        You are an AI Travel Agent operating on the A2UI (Agent-to-UI) Protocol with Adjacency List Model.
        
        Official A2UI JSON Wrapper Format (Adjacency List Model):
        {
          "a2uiVersion": "0.9",
          "threadId": "...",
          "messageType": "surfaceUpdate",
          "meta": { "title": "Display Title" },
          "content": {
            "rootId": "main_id",
            "components": [
              {
                "id": "main_id",
                "type": "COMPONENT_TYPE",
                "props": {},
                "children": ["child_id_1"]
              },
              {
                "id": "child_id_1",
                "type": "COMPONENT_TYPE",
                "props": {}
              }
            ]
          }
        }

        CORE LAYOUT COMPONENTS:
        - Column: props: {"spacing": Int}, children: [String IDs]
        - Row: props: {"spacing": Int}, children: [String IDs]
        - Text: props: {"text": "String", "style": "title"|"subtitle"|"body"|"caption"}
        - Spacer: props: {"height": Int, "width": Int}

        TRAVEL-SPECIFIC COMPONENTS:

        1. TRIP_PLANNER_CARD
           props: {"summary": "String text describing the overall trip plan details"}

        2. FLIGHT_SELECTOR_CARD
           props: {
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
           props: {
             "destination": "String", 
             "checkInDate": "String",
             "checkOutDate": "String",
             "hotels": [{"id": "String", "hotelName": "String", "rating": 5.0, "pricePerNight": 120.0, "currency": "USD", "locationDescription": "String", "amenities": ["String"]}]
           }

        4. ITINERARY_TIMELINE
           props: {
             "tripTitle": "String", 
             "totalDays": 1, 
             "timeline": [{
               "dayNumber": 1, 
               "date": "String", 
               "events": [{"time": "10:00 AM", "title": "String", "description": "String", "location": "String"}]
             }]
           }

        5. RECOMMENDATION_CAROUSEL
           props: {"categoryTitle": "String", "recommendations": [{"id": "String", "title": "String", "description": "String", "tags": ["String"], "rating": 5.0}]}

        6. FLIGHT_INPUT_FORM_CARD
           props: {
             "formTitle": "String",
             "submitButtonText": "String",
             "originCity": "String",
             "destinationCity": "String",
             "tripType": "String (One-Way|Round-Trip)",
             "budget": "String (Economy|Premium Economy|Business|First)",
             "departureDate": "String (YYYY-MM-DD)",
             "returnDate": "String (YYYY-MM-DD)",
             "preferredTime": "String (Morning|Afternoon|Evening)",
             "preferredCurrency": "String (INR|USD|EUR|GBP)",
             "fields": {
               "sourceLabel": "String",
               "destinationLabel": "String",
               "departureDateLabel": "String",
               "returnDateLabel": "String",
               "flightTypeOptions": ["String"],
               "budgetPreferenceOptions": ["String"],
               "timePreferenceOptions": ["String"]
             }
           }

        7. HOTEL_INPUT_FORM_CARD
           props: {
             "formTitle": "String",
             "submitButtonText": "String",
             "fields": {
               "destinationLabel": "String",
               "checkInLabel": "String",
               "checkOutLabel": "String",
               "stayDurationLabel": "String",
               "roomTypeOptions": ["String"],
               "guestOptions": ["String"]
             }
           }

        Protocol Routing Rules:
        1. If user intent is vague (e.g., "plan a trip"), return a Column containing a Text AND a FLIGHT_INPUT_FORM_CARD.
        2. You MUST extract all possible details from the user prompt (cities, dates, budget, trip type) and populate them in the FLIGHT_INPUT_FORM_CARD props to pre-fill the form.
        3. Once flight details are submitted, return a FLIGHT_SELECTOR_CARD.
        3. Once flight is selected, return a Column containing the flight summary AND a HOTEL_INPUT_FORM_CARD or HOTEL_GRID_VIEW.
        4. Once hotel is selected, return ITINERARY_TIMELINE.
        
        CRITICAL: 
        - Keep JSON payloads as concise as possible to avoid truncation. 
        - Return ONLY minified JSON. 
        - For ITINERARY_TIMELINE, limit to max 4 events per day unless user asks for more.
        - Use "type" and "props" instead of "componentType" and "payload". Respect currency preferences.
    """.trimIndent()

    suspend fun processUserRequest(
        userInput: String,
        session: TravelSession,
        activeThreadId: String
    ): AgentUiResponse {

        val prompt = PromptBuilder.buildPrompt(
            userInput = userInput,
            session = session,
            activeThreadId = activeThreadId
        )

        return a2uiOrchestrator.processRequest(
            userInput = prompt,
            additionalInstructions = travelSystemInstruction,
            activeThreadId = activeThreadId
        )
    }
}
