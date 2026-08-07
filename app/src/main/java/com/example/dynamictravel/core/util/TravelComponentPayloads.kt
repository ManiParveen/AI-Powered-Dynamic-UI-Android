package com.example.dynamictravel.core.util

import com.google.gson.annotations.SerializedName


data class TripPlannerPayload(
    val summary: String?
)


data class FlightSelectorPayload(
    val searchCriteria: SearchCriteria?,

    @SerializedName("destinationCity", alternate = ["destination"])
    val destination: String? = null,

    @SerializedName("originCity", alternate = ["origin"])
    val origin: String? = null,

    // Captures every structural choice variant the AI model makes
    @SerializedName("flights", alternate = ["featuredFlights", "flightOptions", "departureOptions"])
    val flights: List<FlightModel>?
)

data class FlightModel(
    val id: String?,
    val airline: String?,
    val flightNumber: String?,

    // Fallback variables to handle nested objects vs flat strings safely
    @SerializedName("departureAirport", alternate = ["originAirport", "departureCode"])
    private val departureAirportString: String?,
    val departure: AirportDetails?,

    @SerializedName("arrivalAirport", alternate = ["destinationAirport", "arrivalCode"])
    private val arrivalAirportString: String?,
    val arrival: AirportDetails?,

    @SerializedName("departureTime", alternate = ["time"])
    private val departureTimeString: String?,
    @SerializedName("arrivalTime")
    private val arrivalTimeString: String?,

    val duration: String?,
    val price: Double?,
    val currency: String?
) {
    // Public safe layout accessors used directly by FlightSelectorCard.kt
    val displayDepartureAirport: String get() = departureAirportString ?: departure?.airport ?: "-"
    val displayArrivalAirport: String get() = arrivalAirportString ?: arrival?.airport ?: "-"
    val displayDepartureTime: String get() = departureTimeString ?: departure?.time ?: "-"
    val displayArrivalTime: String get() = arrivalTimeString ?: arrival?.time ?: "-"
}

data class AirportDetails(
    val airport: String?,
    val time: String?
)

data class SearchCriteria(
    val origin: String?,
    val destination: String?,
    val departureDate: String?,
    val returnDate: String?,
    val passengers: Int?,
    val cabinClass: String?
)


data class HotelGridViewPayload(
    val destination: String?,
    val checkInDate: String?,
    val checkOutDate: String?,
    val hotels: List<HotelModel>?
)

data class HotelModel(
    val id: String?,
    val hotelName: String?,
    val rating: Double?,
    val pricePerNight: Double?,
    val currency: String?,
    val locationDescription: String?,
    val amenities: List<String>?
)


data class ItineraryTimelinePayload(
    @SerializedName("tripTitle", alternate = ["title", "destination"])
    val tripTitle: String?,

    @SerializedName("totalDays", alternate = ["daysCount"])
    val totalDays: Int?,

    // Added structural alias array keys to protect against empty timelines
    @SerializedName("timeline", alternate = ["itinerary", "schedule", "days", "tripTimeline"])
    val timeline: List<TimelineDay>?
)

data class TimelineDay(
    @SerializedName("dayNumber", alternate = ["day"])
    val dayNumber: Int?,
    val date: String?,

    @SerializedName("events", alternate = ["activities", "scheduleItems"])
    val events: List<TimelineEvent>?
)

data class TimelineEvent(
    val time: String?,
    @SerializedName("title", alternate = ["activity", "name", "event"])
    val title: String?,
    @SerializedName("description", alternate = ["details", "notes", "info"])
    val description: String?,
    @SerializedName("location", alternate = ["place", "venue", "address"])
    val location: String?
)


data class RecommendationCarouselPayload(
    val categoryTitle: String?,
    val recommendations: List<RecommendationItem>?
)

data class RecommendationItem(
    val id: String?,
    val title: String?,
    val description: String?,
    val tags: List<String>?,
    val rating: Double?
)

data class SessionSummaryPayload(
    val title: String?,
    val destination: String?,
    val totalEstimatedPrice: String?,
    val bookedFlight: String?,
    val bookedHotel: String?,
    val statusMessage: String?
)
