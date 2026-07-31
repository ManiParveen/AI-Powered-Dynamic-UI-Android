package com.example.dynamictravel.feature.travel.model

data class FlightInfo(
    val airline: String,
    val flightId: String,
    val price: String,
    val departureDate: String = "",
    val returnDate: String = ""
)