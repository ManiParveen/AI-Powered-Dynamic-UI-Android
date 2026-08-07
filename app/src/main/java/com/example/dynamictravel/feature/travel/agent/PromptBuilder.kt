package com.example.dynamictravel.feature.travel.agent

import com.example.dynamictravel.feature.travel.model.TravelSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PromptBuilder {

    /**
     * Builds a structured state snapshot string to force Gemini to maintain session tracking,
     * calculate temporal alignments, and evaluate contextual completeness.
     */
    fun buildPrompt(userInput: String, session: TravelSession, activeThreadId: String): String {
        return buildString {
            // Generates current date anchor (e.g., "Friday, 7 August 2026")
            val currentSystemDate = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.US).format(Date())

            // 1. Structural Identity Bindings
            append("SYSTEM METADATA CONSTRAINTS:\n")
            append("- Exact System Thread ID: $activeThreadId\n")
            append("- Current Absolute System Date: $currentSystemDate\n\n")

            // 2. Active Session Context Snapshot
            append("CURRENT TRAVEL SESSION CONTEXT (CRITICAL MEMORY):\n")
            append("-------------------------------------------\n")

            val targetDest = session.destination ?: "Not selected yet"
            append("- Current Target Destination: $targetDest\n")

            if (session.flight != null) {
                append("- Selected Flight: ${session.flight.airline} (${session.flight.flightId})\n")
            } else {
                append("- Selected Flight: None\n")
            }

            if (session.hotel != null) {
                append("- Selected Hotel Accommodation: ${session.hotel.hotelName}\n")
            } else {
                append("- Selected Hotel Accommodation: None\n")
            }
            append("-------------------------------------------\n\n")

            // 3. Concrete Instructions for Data Validation and Routing Rules
            append("SCHEMA CONSTRAINTS FOR THE AGENT:\n")
            append("- You MUST populate the \"threadId\" JSON key with the exact string specified in 'Exact System Thread ID' ($activeThreadId).\n")
            append("- Evaluate any date mentioned by the user against the 'Current Absolute System Date'. If the user's date choice is in the past, treat it as an incomplete/invalid input and routing rules apply.\n")
            append("- If the current target destination is 'Not selected yet' AND the user request does not contain concrete flight parameters (source, destination, or date), stop processing flight matches. You MUST drop into the FLIGHT_INPUT_FORM_CARD layout routing loop directly.\n\n")

            // 4. Raw Client Request payload
            append("USER REQUEST:\n")
            append(userInput)
        }
    }
}
