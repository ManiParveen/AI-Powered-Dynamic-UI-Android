package com.example.dynamictravel

import com.example.dynamictravel.core.agent.TravelAppFunctions
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicUiEngineTest {

    private val gson = Gson()

    @Test
    fun testFlightFunction_returnsCorrectUiSchema() {
        val jsonPayload = TravelAppFunctions.executeFunction("search_flights", emptyMap())

        // Assert structure properties match A2UI requirements
        assertTrue(jsonPayload.contains("FLIGHT_SELECTOR_CARD"))
        assertTrue(jsonPayload.contains("IndiGo"))
        assertTrue(jsonPayload.contains("6E-201"))
    }

    @Test
    fun testHotelFunction_returnsCorrectUiSchema() {
        val jsonPayload = TravelAppFunctions.executeFunction("search_hotels", emptyMap())

        assertTrue(jsonPayload.contains("HOTEL_GRID_VIEW"))
        assertTrue(jsonPayload.contains("Taj Palace"))
    }

    @Test
    fun testUnknownIntent_gracefullyFallsBackToCarousel() {
        val jsonPayload = TravelAppFunctions.executeFunction("invalid_intent_xyz", emptyMap())

        // Verifies the error-resilient fallback routing mapping
        assertTrue(jsonPayload.contains("RECOMMENDATION_CAROUSEL"))
        assertTrue(jsonPayload.contains("Local Street Market"))
    }
}
