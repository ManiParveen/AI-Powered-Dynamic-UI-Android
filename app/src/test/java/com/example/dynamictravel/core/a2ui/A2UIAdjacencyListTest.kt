package com.example.dynamictravel.core.a2ui

import com.example.dynamictravel.core.a2ui.catalog.A2UIComponent
import com.example.dynamictravel.core.a2ui.catalog.A2UISurface
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class A2UIAdjacencyListTest {
    private val gson = Gson()

    @Test
    fun `test adjacency list model parsing`() {
        val json = """
            {
              "rootId": "root_col",
              "components": [
                {
                  "id": "root_col",
                  "type": "Column",
                  "children": ["text_1", "text_2"]
                },
                {
                  "id": "text_1",
                  "type": "Text",
                  "props": { "text": "Hello" }
                },
                {
                  "id": "text_2",
                  "type": "Text",
                  "props": { "text": "World" }
                }
              ]
            }
        """.trimIndent()

        val surface = gson.fromJson(json, A2UISurface::class.java)

        assertNotNull(surface)
        assertEquals("root_col", surface.rootId)
        assertEquals(3, surface.components?.size)
        
        val root = surface.root
        assertNotNull(root)
        assertEquals("root_col", root?.id)
        assertEquals(2, root?.children?.size)
        assertEquals("text_1", root?.children?.get(0))
        assertEquals("text_2", root?.children?.get(1))
    }
}
