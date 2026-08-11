package com.example.dynamictravel.feature.travel.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.example.dynamictravel.core.a2ui.catalog.A2UIComponentRegistry
import com.example.dynamictravel.core.a2ui.catalog.LocalA2UISurface
import com.example.dynamictravel.core.network.AgentUiResponse
import com.example.dynamictravel.feature.travel.action.AppFunctionAction
import com.example.dynamictravel.feature.travel.model.TravelSession
import com.example.dynamictravel.feature.travel.ui.renderer.registerTravelComponents

@Composable
fun DynamicUiRenderer(
    response: AgentUiResponse,
    session: TravelSession,
    registry: A2UIComponentRegistry,
    onActionTriggered: (AppFunctionAction) -> Unit
) {
    // Register travel components for this specific rendering pass (binding session and actions)
    registry.registerTravelComponents(session, onActionTriggered)
    
    val componentsMap = remember(response.content) {
        response.content?.components?.associateBy { it.id } ?: emptyMap()
    }

    val rootId = response.content?.rootId
    if (rootId != null) {
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + expandVertically()
        ) {
            CompositionLocalProvider(LocalA2UISurface provides componentsMap) {
                registry.Render(rootId)
            }
        }
    }
}
