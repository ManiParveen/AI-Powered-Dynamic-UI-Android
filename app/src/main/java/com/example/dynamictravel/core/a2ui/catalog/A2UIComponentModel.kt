package com.example.dynamictravel.core.a2ui.catalog

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

/**
 * Represents a generic A2UI component as defined in the protocol.
 * Uses the Adjacency List Model where children are referenced by ID.
 */
data class A2UIComponent(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("props") val props: JsonElement? = null,
    @SerializedName("children") val children: List<String>? = null
)

/**
 * Represents the flat list of components in a UI surface.
 */
data class A2UISurface(
    @SerializedName("rootId") val rootId: String? = null,
    @SerializedName("components") val components: List<A2UIComponent>? = emptyList()
) {
    /**
     * Resolves the root component from the flat list.
     */
    val root: A2UIComponent?
        get() = components?.find { it.id == rootId }
}

/**
 * Extension to help parse props into specific classes safely.
 */
inline fun <reified T> A2UIComponent.getPropsAs(gson: com.google.gson.Gson): T? {
    return props?.let {
        try {
            gson.fromJson(it, T::class.java)
        } catch (e: Exception) {
            null
        }
    }
}
