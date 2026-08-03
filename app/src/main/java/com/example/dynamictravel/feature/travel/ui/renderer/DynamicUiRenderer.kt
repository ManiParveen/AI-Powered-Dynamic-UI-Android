package com.example.dynamictravel.feature.travel.ui.renderer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.google.gson.Gson
import com.example.dynamictravel.core.constants.UiComponents
import com.example.dynamictravel.core.network.*
import com.example.dynamictravel.core.util.FlightSelectorPayload
import com.example.dynamictravel.core.util.HotelGridViewPayload
import com.example.dynamictravel.core.util.ItineraryTimelinePayload
import com.example.dynamictravel.core.util.RecommendationCarouselPayload
import com.example.dynamictravel.core.util.SessionSummaryPayload
import com.example.dynamictravel.core.util.TripPlannerPayload
import com.example.dynamictravel.feature.travel.action.AppFunctionAction
import com.example.dynamictravel.feature.travel.model.TravelSession // Added import
import com.example.dynamictravel.feature.travel.ui.component.*

@Composable
fun DynamicUiRenderer(
    response: AgentUiResponse,
    session: TravelSession, // Added to pass global selection context down
    onActionTriggered: (AppFunctionAction) -> Unit
) {
    val gson = remember { Gson() }

    when (response.componentType) {
        UiComponents.TRIP_PLANNER_CARD -> {
            val tripPayload = remember(response.payload) {
                gson.fromJson(response.payload, TripPlannerPayload::class.java)
            }
            TripPlannerCard(payload = tripPayload)
        }

        UiComponents.FLIGHT_SELECTOR_CARD -> {
            val flightPayload = remember(response.payload) {
                gson.fromJson(response.payload, FlightSelectorPayload::class.java)
            }
            FlightSelectorCard(
                payload = flightPayload,
                selectedFlightId = session.selectedFlightId, // Pass global selection ID down
                onAction = onActionTriggered
            )
        }

        UiComponents.HOTEL_GRID_VIEW -> {
            val hotelPayload = remember(response.payload) {
                gson.fromJson(response.payload, HotelGridViewPayload::class.java)
            }
            HotelGridView(
                payload = hotelPayload,
                selectedHotelId = session.selectedHotelId, // Pass global selection ID down
                onAction = onActionTriggered
            )
        }

        UiComponents.ITINERARY_TIMELINE -> {
            val itineraryPayload = remember(response.payload) {
                gson.fromJson(response.payload, ItineraryTimelinePayload::class.java)
            }
            ItineraryTimelineCard(
                payload = itineraryPayload,
                onAction = onActionTriggered
            )
        }

        UiComponents.RECOMMENDATION_CAROUSEL -> {
            val recommendationPayload = remember(response.payload) {
                gson.fromJson(response.payload, RecommendationCarouselPayload::class.java)
            }
            RecommendationCarousel(payload = recommendationPayload)
        }

        UiComponents.SESSION_SUMMARY_CARD -> {
            // Renders your live summary card by feeding it the global session context directly
            SessionSummaryCard(session = session)
        }
    }
}
