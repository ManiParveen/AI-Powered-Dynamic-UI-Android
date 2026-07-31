package com.example.dynamictravel.feature.travel.agent

import com.example.dynamictravel.feature.travel.model.TravelSession



object PromptBuilder {

    /**
     * Builds a structured state snapshot string to force Gemini to remember past screens.
     */
    fun buildPrompt(userInput: String, session: TravelSession): String {
        return buildString {
            append("CURRENT TRAVEL SESSION CONTEXT (CRITICAL MEMORY):\n")
            append("-------------------------------------------\n")
            append("- Current Target Destination: ${session.destination ?: "Not selected yet"}\n")

            if (session.flight != null) {
                append("- Selected Flight: ${session.flight.airline} (${session.flight.flightId}) at Price: ${session.flight.price}\n")
            } else {
                append("- Selected Flight: None\n")
            }

            if (session.hotel != null) {
                append("- Selected Hotel Accommodation: ${session.hotel.hotelName} (Rating: ${session.hotel.rating})\n")
            } else {
                append("- Selected Hotel Accommodation: None\n")
            }
            append("-------------------------------------------\n\n")

            append("USER REQUEST:\n")
            append(userInput)
        }
    }
}
