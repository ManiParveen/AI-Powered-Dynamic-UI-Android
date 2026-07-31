package com.example.dynamictravel.di

import com.example.dynamictravel.core.network.GeminiApiService
import com.example.dynamictravel.feature.travel.agent.TravelAgentOrchestrator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AgentModule {

    @Provides
    @Singleton
    fun provideTravelAgentOrchestrator(
        apiService: GeminiApiService
    ): TravelAgentOrchestrator {
        return TravelAgentOrchestrator(apiService)
    }
}