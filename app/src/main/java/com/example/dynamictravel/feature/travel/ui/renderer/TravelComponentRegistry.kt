package com.example.dynamictravel.feature.travel.ui.renderer

import com.example.dynamictravel.core.a2ui.catalog.A2UIComponentRegistry
import com.example.dynamictravel.core.constants.UiComponents
import com.example.dynamictravel.feature.travel.action.AppFunctionAction
import com.example.dynamictravel.feature.travel.model.TravelSession
import com.example.dynamictravel.feature.travel.ui.component.*
import com.example.dynamictravel.core.network.FormFields
import com.example.dynamictravel.core.util.*

/**
 * Registers travel-specific cards as A2UI components.
 */
fun A2UIComponentRegistry.registerTravelComponents(
    session: TravelSession,
    onActionTriggered: (AppFunctionAction) -> Unit
) {
    register(UiComponents.FLIGHT_INPUT_FORM_CARD) { component, gson ->
        val props = component.props?.asJsonObject ?: return@register
        val fields = gson.fromJson(props.get("fields"), FormFields::class.java)

        FlightInputFormCard(
            formTitle = props.get("formTitle")?.asString,
            submitButtonText = props.get("submitButtonText")?.asString,
            originCity = props.get("originCity")?.asString,
            destinationCity = props.get("destinationCity")?.asString,
            tripType = props.get("tripType")?.asString,
            budget = props.get("budget")?.asString,
            departureDate = props.get("departureDate")?.asString,
            returnDate = props.get("returnDate")?.asString,
            preferredTime = props.get("preferredTime")?.asString,
            preferredCurrency = props.get("preferredCurrency")?.asString,
            fields = fields,
            session = session,
            onSubmitFormCompiledText = { compiledPrompt ->
                onActionTriggered(AppFunctionAction.createSubmitFormAction(compiledPrompt))
            }
        )
    }

    register(UiComponents.FLIGHT_SELECTOR_CARD) { component, gson ->
        val payload = gson.fromJson(component.props, FlightSelectorPayload::class.java)
        FlightSelectorCard(
            payload = payload,
            selectedFlightId = session.selectedFlightId,
            onAction = onActionTriggered
        )
    }

    register(UiComponents.HOTEL_INPUT_FORM_CARD) { component, gson ->
        val props = component.props?.asJsonObject ?: return@register
        val fields = gson.fromJson(props.get("fields"), FormFields::class.java)

        HotelInputFormCard(
            formTitle = props.get("formTitle")?.asString,
            submitButtonText = props.get("submitButtonText")?.asString,
            destination = props.get("destination")?.asString,
            checkInDate = props.get("checkInDate")?.asString,
            checkOutDate = props.get("checkOutDate")?.asString,
            fields = fields,
            session = session,
            onSubmitFormCompiledText = { compiledPrompt ->
                onActionTriggered(AppFunctionAction.createSubmitFormAction(compiledPrompt))
            }
        )
    }

    register(UiComponents.TRIP_PLANNER_CARD) { component, gson ->
        val payload = gson.fromJson(component.props, TripPlannerPayload::class.java)
        TripPlannerCard(payload = payload)
    }

    register(UiComponents.HOTEL_GRID_VIEW) { component, gson ->
        val payload = gson.fromJson(component.props, HotelGridViewPayload::class.java)
        HotelGridView(
            payload = payload,
            selectedHotelId = session.selectedHotelId,
            onAction = onActionTriggered
        )
    }

    register(UiComponents.ITINERARY_TIMELINE) { component, gson ->
        val payload = gson.fromJson(component.props, ItineraryTimelinePayload::class.java)
        ItineraryTimelineCard(
            payload = payload,
            onAction = onActionTriggered
        )
    }

    register(UiComponents.RECOMMENDATION_CAROUSEL) { component, gson ->
        val payload = gson.fromJson(component.props, RecommendationCarouselPayload::class.java)
        RecommendationCarousel(payload = payload)
    }
}
