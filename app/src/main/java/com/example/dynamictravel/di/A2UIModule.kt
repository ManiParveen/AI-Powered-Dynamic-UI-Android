package com.example.dynamictravel.di

import com.example.dynamictravel.BuildConfig
import com.example.dynamictravel.core.a2ui.catalog.A2UIComponentRegistry
import com.example.dynamictravel.core.a2ui.catalog.registerDefaults
import com.example.dynamictravel.core.util.JsonParser
import com.google.adk.kt.models.Gemini
import com.google.adk.kt.models.Model
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object A2UIModule {

    @Provides
    @Singleton
    fun provideGenerativeModel(): Model {
        // Using the Gemini implementation from ADK which wraps the GenAI SDK
        // Switching to the specific model version that was working in Retrofit
        return Gemini(
            name = "gemini-3.1-flash-lite",
            apiKey = BuildConfig.GEMINI_API_KEY
        )
    }

    @Provides
    @Singleton
    fun provideJsonParser(): JsonParser {
        return JsonParser()
    }

    @Provides
    @Singleton
    fun provideA2UIComponentRegistry(): A2UIComponentRegistry {
        return A2UIComponentRegistry().apply {
            registerDefaults()
        }
    }
}
