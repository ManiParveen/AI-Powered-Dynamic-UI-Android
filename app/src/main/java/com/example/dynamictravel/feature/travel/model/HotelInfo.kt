package com.example.dynamictravel.feature.travel.model


data class HotelInfo(
    val hotelName: String,
    val rating: String,
    val pricePerNight: String = ""
)