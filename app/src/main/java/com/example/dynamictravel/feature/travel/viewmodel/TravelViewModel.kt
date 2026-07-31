package com.example.dynamictravel.feature.travel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dynamictravel.core.network.AgentUiResponse
import com.example.dynamictravel.core.session.SessionManager
import com.example.dynamictravel.feature.travel.agent.TravelAgentOrchestrator
import com.example.dynamictravel.feature.travel.model.FlightInfo
import com.example.dynamictravel.feature.travel.model.HotelInfo
import com.example.dynamictravel.feature.travel.model.TravelSession
import com.example.dynamictravel.feature.travel.model.TravelStep
import com.example.dynamictravel.feature.travel.action.AppFunctionAction
import com.google.gson.JsonObject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
    fun processUserInput(query: String, isInitialSearch: Boolean = false) {
        viewModelScope.launch {
            try {
                if (isInitialSearch) {
                    // FIXED: Clears the visible screen list AND resets background memory tokens
                    // so your next city query (e.g. London to Tokyo) starts with a completely clean slate!
                    _travelSession.value = TravelSession()
                }

                _uiState.value = UiState.Loading

                val response = orchestrator.processUserRequest(
                    userInput = query,
                    session = _travelSession.value
                )

                updateSessionWithNewStep(response)

                _uiState.value = UiState.Success(response)

            } catch (exception: Exception) {
                _uiState.value = UiState.Error(
                    exception.message ?: "Something went wrong"
                )
            }
        }
    }

   /* fun processUserInput(query: String) {
        viewModelScope.launch {
            try {
                // FIXED GENTLE GUARD: Only clear out the steps list immediately if the user is typing
                // a brand new destination search or starting over, but NOT during button click automated chains!
                val isNewDestinationSearch = query.contains("trip", ignoreCase = true) ||
                        query.contains("plan", ignoreCase = true) ||
                        query.contains("to", ignoreCase = true)

                if (isNewDestinationSearch) {
                    _travelSession.value = _travelSession.value.copy(steps = emptyList())
                }

                _uiState.value = UiState.Loading

                val response = orchestrator.processUserRequest(
                    userInput = query,
                    session = _travelSession.value
                )

                updateSessionWithNewStep(response)

                _uiState.value = UiState.Success(response)

            } catch (exception: Exception) {
                _uiState.value = UiState.Error(
                    exception.message ?: "Something went wrong"
                )
            }
        }
    }
*/
    private fun updateSessionWithNewStep(response: AgentUiResponse) {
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
            else -> null
        }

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

        // RESTORED ORIGINAL WORKFLOW LOGIC: Maps your complete progressive list back to the session state object wrapper tree
        val updatedSession = when (response.componentType) {
            "ITINERARY_TIMELINE" -> {
                currentSession.copy(
                    destination = extractedDestination,
                    itinerary = payloadObject.get("tripTitle")?.asString ?: "Itinerary Generated",
                    steps = updatedStepsList
                )
            }
            "RECOMMENDATION_CAROUSEL" -> {
                currentSession.copy(
                    destination = extractedDestination,
                    recommendations = payloadObject.get("categoryTitle")?.asString ?: "Recommendations Generated",
                    steps = updatedStepsList
                )
            }
            else -> {
                currentSession.copy(
                    destination = extractedDestination,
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
                    "I booked hotel $selectedHotelName in $destinationCity. " +
                            "Generate a detailed daily ITINERARY_TIMELINE structured timeline card based around this hotel location."
                )
            }
            "SHOW_RECOMMENDATIONS" -> {
                val destinationCity = updatedSession.destination ?: "the destination"
                processUserInput(
                    "Generate a highly visual RECOMMENDATION_CAROUSEL for local points of interest, food spots, and landmarks in $destinationCity."
                )
            }
        }
    }
    fun resetTravelSession() {
        // 1. Create a clean mock response object locally to show a beautiful welcome card
        val welcomeResponse = com.example.dynamictravel.core.network.AgentUiResponse(
            uiThreadId = java.util.UUID.randomUUID().toString(),
            componentType = "TRIP_PLANNER_CARD", // Targets your TripPlannerCard rendering path
            metaData = com.example.dynamictravel.core.network.ComponentMetaData(
                title = "Welcome to AI Dynamic Travel"
            ),

            payload = com.google.gson.JsonParser.parseString(
                "{\"summary\": \"Travel session has been successfully reset! I am ready to assist you. Where would you like to plan your next journey? (e.g., Tokyo, London, or Paris)\"}"
            )
        )

        _travelSession.value = TravelSession().copy(
            steps = listOf(com.example.dynamictravel.feature.travel.model.TravelStep(welcomeResponse))
        )

        _uiState.value = UiState.Success(welcomeResponse)
    }

   /* fun resetTravelSession() {
        _travelSession.value = TravelSession()
        _uiState.value = UiState.Idle
    }*/
}
