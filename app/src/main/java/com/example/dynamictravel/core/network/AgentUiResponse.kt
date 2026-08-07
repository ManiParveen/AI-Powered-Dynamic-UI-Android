package com.example.dynamictravel.core.network

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class AgentUiResponse(
    @SerializedName("a2uiVersion") val a2uiVersion: String,
    @SerializedName("threadId") val threadId: String,
    @SerializedName("messageType") val messageType: String,
    @SerializedName("meta") val meta: ResponseMeta,
    @SerializedName("content") val content: ResponseContent
)

data class ResponseMeta(
    @SerializedName("title") val title: String
)

data class ResponseContent(
    @SerializedName("componentType") val componentType: String,
    @SerializedName("payload") val payload: JsonElement
)

data class FormFields(
    @SerializedName("sourceLabel") val sourceLabel: String?,
    @SerializedName("destinationLabel") val destinationLabel: String?,
    @SerializedName("departureDateLabel") val departureDateLabel: String?,
    @SerializedName("returnDateLabel") val returnDateLabel: String?,
    @SerializedName("flightTypeOptions") val flightTypeOptions: List<String>?,
    @SerializedName("budgetPreferenceOptions") val budgetPreferenceOptions: List<String>?,
    @SerializedName("timePreferenceOptions") val timePreferenceOptions: List<String>?,

    @SerializedName("checkInLabel") val checkInLabel: String? = null,
    @SerializedName("checkOutLabel") val checkOutLabel: String? = null,
    @SerializedName("stayDurationLabel") val stayDurationLabel: String? = null,
    @SerializedName("roomTypeOptions") val roomTypeOptions: List<String>? = null,
    @SerializedName("guestOptions") val guestOptions: List<String>? = null
)

data class NetworkFlightInfo(
    @SerializedName("id") val id: String,
    @SerializedName("airline") val airline: String,
    @SerializedName("flightNumber") val flightNumber: String,
    @SerializedName("departureAirport") val departureAirport: String,
    @SerializedName("arrivalAirport") val arrivalAirport: String,
    @SerializedName("departureTime") val departureTime: String,
    @SerializedName("arrivalTime") val arrivalTime: String,
    @SerializedName("duration") val duration: String,
    @SerializedName("price") val price: Double,
    @SerializedName("currency") val currency: String
)

data class NetworkHotelInfo(
    @SerializedName("id") val id: String,
    @SerializedName("hotelName") val hotelName: String,
    @SerializedName("rating") val rating: Double,
    @SerializedName("pricePerNight") val pricePerNight: Double,
    @SerializedName("currency") val currency: String,
    @SerializedName("locationDescription") val locationDescription: String,
    @SerializedName("amenities") val amenities: List<String>
)
