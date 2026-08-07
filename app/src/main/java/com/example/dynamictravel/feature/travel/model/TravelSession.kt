package com.example.dynamictravel.feature.travel.model

import com.example.dynamictravel.core.network.AgentUiResponse
import java.util.Currency
import java.util.Locale

data class TravelSession(
    val destination: String? = null,
    val flight: FlightInfo? = null,
    val hotel: HotelInfo? = null,
    val itinerary: String? = null,
    val recommendations: String? = null,
    val steps: List<TravelStep> = emptyList(),
    val selectedFlightId: String? = null,
    val selectedHotelId: String? = null,

    // Persistence variables to sustain input form values during screen scrolling
    val formSourceCity: String = "",
    val formDestCity: String = "",
    val formDepartureDate: String = "",
    val formReturnDate: String = "",
    val formTripType: String = "One-way",
    val formBudget: String = "Economy",
    val formTimeWindow: String = "Morning",
    val formStayNights: String = "",
    val formCurrency: String = try {
        Currency.getInstance(Locale.getDefault()).currencyCode
    } catch (e: Exception) {
        "INR"
    }
)

