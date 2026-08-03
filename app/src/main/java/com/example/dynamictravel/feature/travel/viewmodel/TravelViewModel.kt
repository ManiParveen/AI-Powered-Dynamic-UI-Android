package com.example.dynamictravel.feature.travel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dynamictravel.core.session.SessionManager
import com.example.dynamictravel.feature.travel.agent.TravelAgentOrchestrator
import com.example.dynamictravel.feature.travel.model.TravelSession
import com.example.dynamictravel.feature.travel.model.TravelStep
import com.example.dynamictravel.feature.travel.model.FlightInfo
import com.example.dynamictravel.feature.travel.model.HotelInfo
import com.example.dynamictravel.feature.travel.action.AppFunctionAction
import com.example.dynamictravel.core.network.AgentUiResponse
import com.example.dynamictravel.core.constants.AgentActions
import com.google.gson.JsonObject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TravelViewModel @Inject constructor(
    private val orchestrator: TravelAgentOrchestrator,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState

    private val _travelSession = MutableStateFlow(TravelSession())
    val travelSession: StateFlow<TravelSession> = _travelSession

    suspend fun clearSessionSynchronously() {
        sessionManager.resetSession()
        _uiState.value = UiState.Idle
        _travelSession.value = TravelSession()
    }

    fun resetTravelSession() {
        viewModelScope.launch {
            clearSessionSynchronously()
        }
    }

    fun processUserInput(query: String, isInitialSearch: Boolean = false) {
        viewModelScope.launch {
            try {
                if (isInitialSearch) {
                    clearSessionSynchronously()
                }

                _uiState.value = UiState.Loading

                val activeThreadId = sessionManager.threadId.first()

                val response = orchestrator.processUserRequest(
                    userInput = query,
                    session = _travelSession.value
                )

                if (!response.uiThreadId.isNullOrBlank() && response.uiThreadId != activeThreadId) {
                    sessionManager.saveThreadId(response.uiThreadId)
                }

                val targetDestination = response.metaData?.title
                    ?.replace("Plan for", "", ignoreCase = true)
                    ?.replace("Trip to", "", ignoreCase = true)?.trim()

                updateSessionWithNewStep(response, targetDestination)

                _uiState.value = UiState.Success(response)

            } catch (exception: Exception) {
                exception.printStackTrace()
                _uiState.value = UiState.Error(
                    exception.message ?: "Something went wrong"
                )
            }
        }
    }

    private fun updateSessionWithNewStep(response: AgentUiResponse, fallbackDestination: String?) {
        val currentSession = _travelSession.value
        val payloadObject = if (response.payload.isJsonObject) response.payload.asJsonObject else JsonObject()

        val extractedDestination = currentSession.destination ?: when (response.componentType) {
            "FLIGHT_SELECTOR_CARD" -> {
                payloadObject.getAsJsonObject("searchCriteria")?.get("destination")?.asString
                    ?: payloadObject.get("destination")?.asString
            }
            "HOTEL_GRID_VIEW" -> {
                payloadObject.get("destination")?.asString
            }
            "TRIP_PLANNER_CARD" -> {
                payloadObject.get("summary")?.asString?.let { text ->
                    if (text.contains("Tokyo", ignoreCase = true)) "Tokyo"
                    else if (text.contains("Mumbai", ignoreCase = true)) "Mumbai"
                    else null
                } ?: payloadObject.get("destination")?.asString
            }
            else -> null
        } ?: fallbackDestination

        val newStep = TravelStep(response)
        val updatedStepsList = currentSession.steps.toMutableList()

        val existingIndex = updatedStepsList.indexOfFirst { it.response.componentType == response.componentType }

        if (existingIndex != -1 && (response.componentType == "HOTEL_GRID_VIEW" || response.componentType == "ITINERARY_TIMELINE" || response.componentType == "RECOMMENDATION_CAROUSEL")) {
            updatedStepsList[existingIndex] = newStep

            if (response.componentType == "HOTEL_GRID_VIEW") {
                updatedStepsList.removeAll { it.response.componentType == "ITINERARY_TIMELINE" || it.response.componentType == "RECOMMENDATION_CAROUSEL" }
            }
        } else {
            updatedStepsList.add(newStep)
        }

        val updatedSession = when (response.componentType) {
            "ITINERARY_TIMELINE" -> {
                currentSession.copy(
                    destination = extractedDestination ?: currentSession.destination,
                    itinerary = payloadObject.get("tripTitle")?.asString ?: "Itinerary Generated",
                    steps = updatedStepsList
                )
            }
            "RECOMMENDATION_CAROUSEL" -> {
                currentSession.copy(
                    destination = extractedDestination ?: currentSession.destination,
                    recommendations = payloadObject.get("categoryTitle")?.asString ?: "Recommendations Generated",
                    steps = updatedStepsList
                )
            }
            else -> {
                currentSession.copy(
                    destination = extractedDestination ?: currentSession.destination,
                    steps = updatedStepsList
                )
            }
        }

        _travelSession.value = updatedSession
    }

    fun handleUiComponentAction(action: AppFunctionAction) {
        val currentSession = _travelSession.value

        val updatedSession = when (action.actionName) {
            "SELECT_FLIGHT" -> {
                currentSession.copy(
                    selectedFlightId = action.parameters["flightId"],
                    flight = FlightInfo(
                        airline = action.parameters["airline"].orEmpty(),
                        flightId = action.parameters["flightId"].orEmpty(),
                        price = action.parameters["price"].orEmpty(),
                        departureDate = action.parameters["departureDate"].orEmpty()
                    )
                )
            }
            "DESELECT_FLIGHT" -> {
                currentSession.copy(flight = null, selectedFlightId = null)
            }
            "SELECT_HOTEL" -> {
                currentSession.copy(
                    selectedHotelId = action.parameters["hotelId"],
                    hotel = HotelInfo(
                        hotelName = action.parameters["hotelName"].orEmpty(),
                        rating = action.parameters["rating"].orEmpty(),
                        pricePerNight = action.parameters["price"].orEmpty()
                    )
                )
            }
            "DESELECT_HOTEL" -> {
                currentSession.copy(hotel = null, selectedHotelId = null)
            }
            else -> currentSession
        }

        _travelSession.value = updatedSession

        when (action.actionName) {
            "SELECT_FLIGHT" -> {
                val chosenAirline = action.parameters["airline"].orEmpty()
                val chosenFlightNo = action.parameters["flightNumber"].orEmpty()
                val destinationCity = updatedSession.destination ?: "the destination"
                val date = action.parameters["departureDate"].orEmpty()

                processUserInput(
                    "I have selected flight $chosenAirline $chosenFlightNo to $destinationCity. " +
                            "Now, search and display a HOTEL_GRID_VIEW for hotel accommodations in $destinationCity checking in on $date."
                )
            }
            "SELECT_HOTEL" -> {
                val selectedHotelName = action.parameters["hotelName"].orEmpty()
                val destinationCity = updatedSession.destination ?: "the destination"

                processUserInput(
                    "Selected hotel $selectedHotelName in $destinationCity"
                )
            }
            AgentActions.SHOW_RECOMMENDATIONS -> {
                val destinationCity = updatedSession.destination ?: "the destination"
                processUserInput(
                    "Show recommendations, popular sightseeing spots, attractions, and local activities for $destinationCity."
                )
            }
        }
    }
}
