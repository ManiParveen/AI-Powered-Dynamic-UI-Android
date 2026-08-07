package com.example.dynamictravel.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AgentModule {
    // Orchestrators are provided via @Inject constructor
}
