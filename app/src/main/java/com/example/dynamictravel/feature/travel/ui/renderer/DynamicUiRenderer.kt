package com.example.dynamictravel.feature.travel.ui

import androidx.compose.runtime.Composable
import com.example.dynamictravel.core.constants.UiComponents
import com.example.dynamictravel.core.network.AgentUiResponse
import com.example.dynamictravel.feature.travel.action.AppFunctionAction
import com.example.dynamictravel.feature.travel.model.TravelSession
import com.example.dynamictravel.feature.travel.ui.component.FlightInputFormCard
import com.example.dynamictravel.feature.travel.ui.component.FlightSelectorCard
import com.example.dynamictravel.feature.travel.ui.component.HotelGridView
import com.example.dynamictravel.feature.travel.ui.component.HotelInputFormCard
import com.example.dynamictravel.feature.travel.ui.component.ItineraryTimelineCard
import com.example.dynamictravel.feature.travel.ui.component.RecommendationCarousel
import com.example.dynamictravel.feature.travel.ui.component.TripPlannerCard
import com.google.gson.Gson
import com.google.gson.JsonObject

@Composable
fun DynamicUiRenderer(
    response: AgentUiResponse,
    session: TravelSession,
    onActionTriggered: (AppFunctionAction) -> Unit
) {
    val gson = Gson()
    val payloadObject = if (response.content.payload.isJsonObject) response.content.payload.asJsonObject else JsonObject()

    val componentType = response.content.componentType

    when (componentType) {
        UiComponents.FLIGHT_INPUT_FORM_CARD -> {
            val fieldsElement = payloadObject.get("fields")
            val fields = gson.fromJson(fieldsElement, com.example.dynamictravel.core.network.FormFields::class.java)

            FlightInputFormCard(
                formTitle = payloadObject.get("formTitle")?.asString,
                submitButtonText = payloadObject.get("submitButtonText")?.asString,
                fields = fields,
                session = session,
                onSubmitFormCompiledText = { compiledPrompt ->
                    onActionTriggered(
                        AppFunctionAction.createSubmitFormAction(compiledPrompt)
                    )
                }
            )
        }

        UiComponents.FLIGHT_SELECTOR_CARD -> {
            // FIXED: Parses payload directly into FlightSelectorPayload class to match your exact component parameter mapping
            val selectorPayload = gson.fromJson(
                payloadObject,
                com.example.dynamictravel.core.util.FlightSelectorPayload::class.java
            )

            FlightSelectorCard(
                payload = selectorPayload,
                selectedFlightId = session.selectedFlightId, // Binds the active chosen flight ID natively from context
                onAction = { functionAction ->
                    // Forwards the created AppFunctionAction directly back to ViewModel orchestration channel
                    onActionTriggered(functionAction)
                }
            )
        }

        UiComponents.HOTEL_INPUT_FORM_CARD -> {
            val fieldsElement = payloadObject.get("fields")
            val fields = gson.fromJson(fieldsElement, com.example.dynamictravel.core.network.FormFields::class.java)

            HotelInputFormCard(
                formTitle = payloadObject.get("formTitle")?.asString,
                submitButtonText = payloadObject.get("submitButtonText")?.asString,
                fields = fields,
                session = session,
                onSubmitFormCompiledText = { compiledPrompt ->
                    onActionTriggered(
                        AppFunctionAction.createSubmitFormAction(compiledPrompt)
                    )
                }
            )
        }

        UiComponents.TRIP_PLANNER_CARD -> {
            val tripPayload = gson.fromJson(payloadObject, com.example.dynamictravel.core.util.TripPlannerPayload::class.java)
            TripPlannerCard(payload = tripPayload)
        }

        UiComponents.HOTEL_GRID_VIEW -> {
            val hotelPayload = gson.fromJson(payloadObject, com.example.dynamictravel.core.util.HotelGridViewPayload::class.java)
            HotelGridView(
                payload = hotelPayload,
                selectedHotelId = session.selectedHotelId,
                onAction = { action -> onActionTriggered(action) }
            )
        }

        UiComponents.ITINERARY_TIMELINE -> {
            val timelinePayload = gson.fromJson(payloadObject, com.example.dynamictravel.core.util.ItineraryTimelinePayload::class.java)
            ItineraryTimelineCard(
                payload = timelinePayload,
                onAction = { action -> onActionTriggered(action) }
            )
        }

        UiComponents.RECOMMENDATION_CAROUSEL -> {
            val recommendationPayload = gson.fromJson(payloadObject, com.example.dynamictravel.core.util.RecommendationCarouselPayload::class.java)
            RecommendationCarousel(
                payload = recommendationPayload
            )
        }
    }
}
