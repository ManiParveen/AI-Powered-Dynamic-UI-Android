package com.example.dynamictravel.core.a2ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.gson.JsonObject

/**
 * Extension to register standard A2UI primitive components.
 */
fun A2UIComponentRegistry.registerDefaults() {
    
    register("Column") { component, _ ->
        val props = component.props?.asJsonObject ?: JsonObject()
        val spacing = props.get("spacing")?.asInt ?: 0
        
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.dp)
        ) {
            component.children?.forEach { childId ->
                Render(childId)
            }
        }
    }

    register("Row") { component, _ ->
        val props = component.props?.asJsonObject ?: JsonObject()
        val spacing = props.get("spacing")?.asInt ?: 0
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            component.children?.forEach { childId ->
                Render(childId)
            }
        }
    }

    register("Text") { component, _ ->
        val props = component.props?.asJsonObject ?: JsonObject()
        val text = props.get("text")?.asString ?: ""
        val style = props.get("style")?.asString ?: "body"
        
        val textStyle = when (style) {
            "title" -> MaterialTheme.typography.titleLarge
            "subtitle" -> MaterialTheme.typography.titleMedium
            "caption" -> MaterialTheme.typography.bodySmall
            else -> MaterialTheme.typography.bodyMedium
        }
        
        Text(
            text = text,
            style = textStyle,
            modifier = Modifier.padding(vertical = 2.dp)
        )
    }

    register("Spacer") { component, _ ->
        val props = component.props?.asJsonObject ?: JsonObject()
        val height = props.get("height")?.asInt ?: 0
        val width = props.get("width")?.asInt ?: 0
        
        if (height > 0) {
            Spacer(modifier = Modifier.height(height.dp))
        } else if (width > 0) {
            Spacer(modifier = Modifier.width(width.dp))
        }
    }
}
