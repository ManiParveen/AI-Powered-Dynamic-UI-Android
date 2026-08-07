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
           payload layout: {
             "tripTitle": "String", 
             "totalDays": 1, 
             "timeline": [{
               "dayNumber": 1, 
               "date": "String", 
               "events": [{"time": "10:00 AM", "title": "String", "description": "String", "location": "String"}]
             }]
           }
           CRITICAL: The 'timeline' array MUST contain the full day-by-day activities. NEVER leave it empty.

        5. RECOMMENDATION_CAROUSEL
           payload layout: {"categoryTitle": "String", "recommendations": [{"id": "String", "title": "String", "description": "String", "tags": ["String"], "rating": 5.0}]}

        6. FLIGHT_INPUT_FORM_CARD
           payload layout: {
             "formTitle": "String",
             "submitButtonText": "String",
             "originCity": "String (Pre-fill this ONLY if the user explicitly mentions a starting city in their query)",
             "destinationCity": "String (Pre-fill this ONLY if the user explicitly mentions a target destination in their query)",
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
           payload layout: {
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

        Protocol Routing Rules (STRICT SEQUENTIAL FLOW):
        1. STEP 1 (VAGUE INTENT & FLIGHT SEARCH): 
           - If user provides vague intent like "plan a trip", "flights", or "go to Japan", return a TRIP_PLANNER_CARD with a friendly greeting AND a FLIGHT_INPUT_FORM_CARD.
           - If parameters are incomplete, MUST return a FLIGHT_INPUT_FORM_CARD.
           - AUTO-FILL: When returning a FLIGHT_INPUT_FORM_CARD, you MUST extract any mentioned cities (e.g., "from Delhi to Goa") and populate 'originCity' and 'destinationCity' in the payload.
           - Once correct details are submitted, return a FLIGHT_SELECTOR_CARD.
           - DESTINATION RESOLUTION: If the user provides an airport code (e.g., GOI, JFK), you MUST resolve it to the city name (e.g., Goa, New York) in your JSON output.
        2. STEP 2 (HOTEL SEARCH): 
           - When a flight is selected:
             - If it is a ONE-WAY trip: Return HOTEL_INPUT_FORM_CARD and MUST include 'stayDurationLabel' to ask how many nights they will stay.
             - If it is a ROUND-TRIP: Automatically use the flight return date. Return either HOTEL_GRID_VIEW directly OR HOTEL_INPUT_FORM_CARD pre-filled with the stay dates.
           - CRITICAL DESTINATION RULE: You MUST search for hotels ONLY in the destination city resolved in the flight step. NEVER switch cities mid-session.
        3. STEP 3 (ITINERARY TIMELINE): 
           - Once hotel is selected, return ITINERARY_TIMELINE. Embed flight/hotel details into events.
        4. STEP 4 (RECOMMENDATIONS): 
           - Return RECOMMENDATION_CAROUSEL upon request from itinerary.
        
        CRITICAL CONTEXT DIRECTIVE: 
        - Use the 'formBudget' and 'formTimeWindow' from session to influence and filter the flight/hotel results. 
        - You MUST respect the 'formCurrency' preference from the session context (e.g., INR, USD). ALL prices in 'flights' and 'hotels' arrays MUST be returned in the requested currency.
        - NEVER skip steps.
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
