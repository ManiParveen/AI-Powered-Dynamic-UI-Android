package com.example.dynamictravel.feature.travel.viewmodel

import com.example.dynamictravel.core.network.AgentUiResponse

sealed interface UiState {

    data object Idle : UiState

    data object Loading : UiState

    data class Success(
        val data: AgentUiResponse
    ) : UiState

    data class Error(
        val errorMessage: String
    ) : UiState
}


