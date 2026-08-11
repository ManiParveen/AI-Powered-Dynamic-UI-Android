package com.example.dynamictravel.core.a2ui.catalog

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton

typealias ComponentRenderer = @Composable (
    component: A2UIComponent,
    gson: Gson
) -> Unit

val LocalA2UISurface = staticCompositionLocalOf<Map<String, A2UIComponent>> {
    error("No A2UISurface provided")
}

@Singleton
class A2UIComponentRegistry @Inject constructor() {
    private val registry = mutableMapOf<String, ComponentRenderer>()
    private val gson = Gson()

    fun register(type: String, renderer: ComponentRenderer) {
        registry[type] = renderer
    }

    @Composable
    fun Render(componentId: String) {
        val currentSurface = LocalA2UISurface.current
        val component = currentSurface[componentId]
        if (component != null) {
            val renderer = registry[component.type]
            if (renderer != null) {
                renderer(component, gson)
            } else {
                DefaultUnknownComponent(component)
            }
        } else {
            MissingComponent(componentId)
        }
    }

    @Composable
    private fun MissingComponent(id: String) {
        androidx.compose.material3.Text(
            text = "Missing component ID: $id",
            color = androidx.compose.material3.MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(8.dp)
        )
    }

    @Composable
    private fun DefaultUnknownComponent(component: A2UIComponent) {
        androidx.compose.material3.Text(
            text = "Unknown component type: ${component.type} (ID: ${component.id})",
            color = androidx.compose.material3.MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(8.dp)
        )
    }
}
