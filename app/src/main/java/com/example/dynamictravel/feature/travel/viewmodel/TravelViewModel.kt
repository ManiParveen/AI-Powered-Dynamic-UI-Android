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
import com.example.dynamictravel.core.constants.UiComponents
import com.google.gson.Gson
import com.google.gson.JsonObject
import android.util.Log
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

    private val gson = Gson()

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
                val currentSession = _travelSession.value
                val isPivotQuery = query.contains("plan a trip to", ignoreCase = true) ||
                        query.contains("go to", ignoreCase = true)

                if (isInitialSearch || (currentSession.destination != null && isPivotQuery)) {
                    clearSessionSynchronously()
                }

                _uiState.value = UiState.Loading

                val activeThreadId = sessionManager.threadId.first()

                val currencyEnforcement = " ALL PRICES MUST BE IN ${currentSession.formCurrency}."
                val promptWithCurrency = if (query.length < 100) query + currencyEnforcement else query

                val response = orchestrator.processUserRequest(
                    userInput = promptWithCurrency,
                    session = _travelSession.value,
                    activeThreadId = activeThreadId
                )

                if (response.threadId?.isNotBlank() == true && response.threadId != activeThreadId) {
                    sessionManager.saveThreadId(response.threadId)
                }

                val targetDestination = response.meta?.title
                    ?.replace("Plan for", "", ignoreCase = true)
                    ?.replace("Trip to", "", ignoreCase = true)?.trim()

                updateSessionWithNewStep(response, targetDestination)
                
                Log.d("TravelViewModel", "UI STATE UPDATING TO SUCCESS. Component: ${response.content?.root?.type}")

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
        val root = response.content?.root ?: return
        
        Log.d("TravelViewModel", "UPDATING SESSION. Component: ${root.type}")

        val payloadObject = if (root.props?.isJsonObject == true) root.props.asJsonObject else JsonObject()
        val componentType = root.type

        val rawExtractedDestination = when (componentType) {
            UiComponents.FLIGHT_SELECTOR_CARD -> {
                payloadObject.getAsJsonObject("searchCriteria")?.get("destination")?.asString
                    ?: payloadObject.get("destinationCity")?.asString
            }
            UiComponents.FLIGHT_INPUT_FORM_CARD -> {
                payloadObject.get("destinationCity")?.asString
            }
            UiComponents.HOTEL_GRID_VIEW -> {
                payloadObject.get("destination")?.asString
            }
            UiComponents.ITINERARY_TIMELINE -> {
                payloadObject.get("tripTitle")?.asString ?: payloadObject.get("destination")?.asString
            }
            UiComponents.TRIP_PLANNER_CARD -> {
                payloadObject.get("summary")?.asString ?: payloadObject.get("destination")?.asString
            }
            else -> null
        }

        val extractedDestination = rawExtractedDestination ?: currentSession.destination ?: fallbackDestination

        val newStep = TravelStep(response)
        val updatedStepsList = currentSession.steps.toMutableList()

        // ONLY replace steps if they are specific leaf cards. 
        // Layout containers (Column, Row) should never overwrite each other as they represent different "turns" in history.
        val shouldReplace = componentType != "Column" && componentType != "Row"
        
        val existingIndex = if (shouldReplace) {
            updatedStepsList.indexOfFirst { it.response.content?.root?.type == componentType }
        } else {
            -1
        }

        if (existingIndex != -1) {
            updatedStepsList[existingIndex] = newStep
        } else {
            updatedStepsList.add(newStep)
        }

        val updatedSession = when (componentType) {
            UiComponents.ITINERARY_TIMELINE -> {
                currentSession.copy(
                    destination = extractedDestination ?: currentSession.destination,
                    itinerary = payloadObject.get("tripTitle")?.asString ?: "Itinerary Generated",
                    steps = updatedStepsList
                )
            }
            UiComponents.RECOMMENDATION_CAROUSEL -> {
                currentSession.copy(
                    destination = extractedDestination ?: currentSession.destination,
                    recommendations = payloadObject.get("categoryTitle")?.asString ?: "Recommendations Generated",
                    steps = updatedStepsList
                )
            }
            UiComponents.FLIGHT_INPUT_FORM_CARD -> {
                currentSession.copy(
                    destination = extractedDestination ?: currentSession.destination,
                    formSourceCity = payloadObject.get("originCity")?.asString ?: currentSession.formSourceCity,
                    formDestCity = payloadObject.get("destinationCity")?.asString ?: currentSession.formDestCity,
                    formTripType = payloadObject.get("tripType")?.asString ?: currentSession.formTripType,
                    formBudget = payloadObject.get("budget")?.asString ?: currentSession.formBudget,
                    formDepartureDate = payloadObject.get("departureDate")?.asString ?: currentSession.formDepartureDate,
                    formReturnDate = payloadObject.get("returnDate")?.asString ?: currentSession.formReturnDate,
                    formTimeWindow = payloadObject.get("preferredTime")?.asString ?: currentSession.formTimeWindow,
                    formCurrency = payloadObject.get("preferredCurrency")?.asString ?: currentSession.formCurrency,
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

        viewModelScope.launch {
            val activeThreadId = sessionManager.threadId.first()

            when (action.actionName) {
                "SELECT_FLIGHT" -> {
                    val chosenAirline = action.parameters["airline"].orEmpty()
                    val chosenFlightNo = action.parameters["flightNumber"].orEmpty()
                    val destinationCity = updatedSession.destination ?: "Mumbai"
                    val date = action.parameters["departureDate"] ?: updatedSession.flight?.departureDate ?: ""
                    
                    val isRoundTrip = updatedSession.formTripType.equals("Round-Trip", ignoreCase = true)
                    
                    val checkInPrompt = if (isRoundTrip) {
                        val returnDate = updatedSession.formReturnDate
                        "staying until $returnDate (Round-Trip context). Please provide HOTEL_GRID_VIEW directly. ALL PRICES MUST BE IN ${updatedSession.formCurrency}."
                    } else {
                        "and since this is a ONE-WAY trip, please return a HOTEL_INPUT_FORM_CARD asking for the stay duration (number of nights). ALL PRICES MUST BE IN ${updatedSession.formCurrency}."
                    }

                    _uiState.value = UiState.Loading
                    val response = orchestrator.processUserRequest(
                        userInput = "I have selected flight $chosenAirline $chosenFlightNo to $destinationCity. Now, search for hotel accommodations in $destinationCity $checkInPrompt",
                        session = updatedSession,
                        activeThreadId = activeThreadId
                    )
                    updateSessionWithNewStep(response, updatedSession.destination)
                    _uiState.value = UiState.Success(response)
                }
                "SELECT_HOTEL" -> {
                    val selectedHotelName = action.parameters["hotelName"].orEmpty()
                    val destinationCity = updatedSession.destination ?: "Mumbai"
                    val chosenAirline = updatedSession.flight?.airline ?: ""
                    val chosenFlightId = updatedSession.flight?.flightId ?: ""
                    val travelDate = updatedSession.flight?.departureDate ?: ""
                    val currency = updatedSession.formCurrency

                    _uiState.value = UiState.Loading
                    val response = orchestrator.processUserRequest(
                        userInput = "User selected hotel '$selectedHotelName' in $destinationCity. Traveler is on flight $chosenAirline ($chosenFlightId) departing $travelDate. Generate a detailed ITINERARY_TIMELINE with at least 5 events per day. MANDATORY: The 'timeline' array MUST NOT BE EMPTY. Include specific sightseeing, local food, and cultural spots in $destinationCity. ALL PRICES IN $currency.",
                        session = updatedSession,
                        activeThreadId = activeThreadId
                    )
                    updateSessionWithNewStep(response, updatedSession.destination)
                    _uiState.value = UiState.Success(response)
                }
                AppFunctionAction.ACTION_SUBMIT_FORM -> {
                    val compiledFormText = action.parameters[AppFunctionAction.PARAM_COMPILED_TEXT].orEmpty()
                    if (compiledFormText.isNotBlank()) {
                        _uiState.value = UiState.Loading

                        // PARSING AND STATE EXTRACTION LAYER: Syncs the user's typed values back to session memory
                        var sessionWithFormState = updatedSession
                        try {
                            if (compiledFormText.contains("departing from", ignoreCase = true)) {
                                val words = compiledFormText.split(" ")
                                val sourceIdx = words.indexOfFirst { it.equals("from", ignoreCase = true) }
                                val destIdx = words.indexOfFirst { it.equals("to", ignoreCase = true) || it.equals("travelling", ignoreCase = true) }
                                val dateIdx = words.indexOfFirst { it.equals("date", ignoreCase = true) }
                                val returnIdx = words.indexOfFirst { it.equals("returning", ignoreCase = true) }

                                val extractedSource = if (sourceIdx != -1 && sourceIdx + 1 < words.size) words[sourceIdx + 1] else ""
                                val extractedDest = if (destIdx != -1 && destIdx + 2 < words.size) words[destIdx + 2] else ""
                                val extractedDepDate = if (dateIdx != -1 && dateIdx + 2 < words.size) words[dateIdx + 2] else ""
                                val extractedRetDate = if (returnIdx != -1 && returnIdx + 3 < words.size) words[returnIdx + 3] else ""
                                val tripType = if (compiledFormText.contains("Round-Trip", ignoreCase = true)) "Round-Trip" else "One-Way"
                                
                                val currencyIdx = words.indexOfFirst { it.equals("in", ignoreCase = true) }
                                val extractedCurrency = if (currencyIdx != -1 && currencyIdx + 1 < words.size) words[currencyIdx + 1].uppercase() else "INR"

                                sessionWithFormState = updatedSession.copy(
                                    formSourceCity = extractedSource,
                                    formDestCity = extractedDest,
                                    formDepartureDate = extractedDepDate,
                                    formReturnDate = extractedRetDate,
                                    formTripType = tripType,
                                    formCurrency = extractedCurrency,
                                    destination = if (extractedDest.isNotBlank()) extractedDest else updatedSession.destination
                                )
                                _travelSession.value = sessionWithFormState
                            } else if (compiledFormText.contains("nights", ignoreCase = true)) {
                                // Extract stay duration for one-way trips
                                val words = compiledFormText.split(" ")
                                val nightsIdx = words.indexOfFirst { it.contains("night", ignoreCase = true) }
                                val extractedNights = if (nightsIdx != -1 && nightsIdx > 0) words[nightsIdx - 1] else ""
                                if (extractedNights.isNotBlank()) {
                                    sessionWithFormState = updatedSession.copy(formStayNights = extractedNights)
                                    _travelSession.value = sessionWithFormState
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        // STRICT PROMPT GUARD: Guarantees Gemini drops input loops and generates flights list instantly
                        val finalPrompt = if (compiledFormText.contains("flights", ignoreCase = true) ||
                            compiledFormText.contains("journey", ignoreCase = true)) {
                            "$compiledFormText. CRITICAL A2UI COMMAND: Stop asking for inputs or text labels. You MUST immediately respond with a valid minified JSON payload containing ONLY the FLIGHT_SELECTOR_CARD component type populated with 2 or 3 active flight choices."
                        } else {
                            compiledFormText
                        }

                        val response = orchestrator.processUserRequest(
                            userInput = finalPrompt,
                            session = sessionWithFormState,
                            activeThreadId = activeThreadId
                        )

                        updateSessionWithNewStep(
                            response = response,
                            fallbackDestination = sessionWithFormState.destination
                        )

                        _uiState.value = UiState.Success(response)
                    }
                }

                AgentActions.SHOW_RECOMMENDATIONS -> {
                    val destinationCity = updatedSession.destination ?: "Mumbai"
                    _uiState.value = UiState.Loading
                    val response = orchestrator.processUserRequest(
                        userInput = "Show recommendations, popular sightseeing spots, attractions, and local activities for $destinationCity.",
                        session = updatedSession,
                        activeThreadId = activeThreadId
                    )
                    updateSessionWithNewStep(response, updatedSession.destination)
                    _uiState.value = UiState.Success(response)
                }
            }
        }
    }
}
