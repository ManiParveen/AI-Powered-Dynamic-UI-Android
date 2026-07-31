package com.example.dynamictravel.feature.travel.model

data class TravelSession(
    val destination: String? = null,
    val flight: FlightInfo? = null,
    val hotel: HotelInfo? = null,
    val itinerary: String? = null,
    val recommendations: String? = null,
    val steps: List<TravelStep> = emptyList(),


    val selectedFlightId: String? = null,
    val selectedHotelId: String? = null
)
