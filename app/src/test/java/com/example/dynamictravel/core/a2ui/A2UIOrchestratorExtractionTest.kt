package com.example.dynamictravel.core.a2ui

import com.example.dynamictravel.core.util.JsonParser
import com.google.adk.kt.models.Model
import com.google.adk.kt.models.LlmRequest
import com.google.adk.kt.models.LlmResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class A2UIOrchestratorExtractionTest {

    private val dummyModel = object : Model {
        override val name: String = "dummy"
        override fun generateContent(request: LlmRequest, stream: Boolean): Flow<LlmResponse> = emptyFlow()
    }

    private val orchestrator = A2UIOrchestrator(dummyModel, JsonParser())

    @Test
    fun `test extractJson with markdown code block`() {
        val input = "Here is the JSON: ```json\n{\"key\": \"value\"}\n```"
        val expected = "{\"key\": \"value\"}"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson with raw JSON and conversation`() {
        val input = "Sure, here is your UI: { \"a2uiVersion\": \"0.9\" } Hope this helps!"
        val expected = "{ \"a2uiVersion\": \"0.9\" }"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson with nested braces`() {
        val input = "JSON: { \"outer\": { \"inner\": 1 } } done."
        val expected = "{ \"outer\": { \"inner\": 1 } }"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson with backticks but no json tag`() {
        val input = "```\n{\"key\": \"value\"}\n```"
        val expected = "{\"key\": \"value\"}"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson with truncated string`() {
        val input = "{\"key\": \"val"
        val expected = "{\"key\": \"val\"}"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson with truncated object`() {
        val input = "{\"key\": {\"inner\": 1"
        val expected = "{\"key\": {\"inner\": 1}}"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson with truncated array`() {
        val input = "{\"list\": [1, 2, 3"
        val expected = "{\"list\": [1, 2, 3]}"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson with complex truncation`() {
        val input = "{\"a\": [{\"b\": \"c"
        val expected = "{\"a\": [{\"b\": \"c\"}]}"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson stops at first valid object`() {
        val input = "Here is JSON: {\"a\": 1} and then some more text."
        val expected = "{\"a\": 1}"
        assertEquals(expected, orchestrator.extractJson(input))
    }

    @Test
    fun `test extractJson repairs mismatching closing braces`() {
        // AI sends ']' but stack expects '}' for the object inside the array
        val input = "{\"list\": [{\"id\": 1]}"
        // Wait, input is valid. Let's try mismatch:
        val inputMismatch = "{\"list\": [{\"id\": 1]}"
        // If it was "{"list": [{"id": 1}]}" -> it's valid.
        
        // Truncated with missing internal brace:
        // {"a": {"b": [1, 2]}} is correct.
        // AI sends: {"a": {"b": [1, 2]}} but missing the one for 'a' component.
        // We simulate the failure case: "props": {"list": []} ] } }
        val inputFail = "{\"root\": {\"comp\": {\"props\": {\"list\": []}]}}"
        val repaired = orchestrator.extractJson(inputFail)
        // Should inject '}' before ']' to close 'props' if stack last is '{'
        // Wait, stack: {root, {comp, {props, [list
        // ']' comes. Matches [list. Stack: {root, {comp, {props
        // ']' comes. Mismatch! Inject '}' to close 'props'. Stack: {root, {comp
        // Match ']'. Stack: {root, {comp ... wait, [components
        
        // Let's use a real-world example from the crash:
        // ... "props": {"recs": [{}]} ] } }
        // missing '}' for the component object.
        val crashSim = "{\"content\": {\"components\": [{\"id\": \"c1\", \"props\": {\"r\": []}}]}}"
        // This is valid.
        val crashSimMissing = "{\"content\": {\"components\": [{\"id\": \"c1\", \"props\": {\"r\": []}}]}}"
        // The crash was: "props": { ... } ] } }
        // Note the ']' closes 'components'. But the object for 'c1' wasn't closed.
        
        val inputMissingBrace = "{\"comps\": [{\"props\": {}}]}"
        // Valid.
        val inputMissingInternal = "{\"comps\": [{\"props\": {}}]}" 
        // If AI sends "{"comps": [{"props": {}}]}" -> valid.
        // AI sent "{"comps": [{"props": {}}]}" but actually it was "{"comps": [{"props": {}} ] }"
        
        // The logic I added: if char is ']' and stack last is '{', inject '}'
        val mismatch = "{\"a\": {\"b\": []]}"
        // If AI sends "{"a": {"b": []}]}"
        val mismatchInput = "{\"a\": {\"b\": []}]}"
        val mismatchRepaired = orchestrator.extractJson(mismatchInput)
        // Trace: {a, {b, []. AI sends ']' -> match. Stack: {a, {b. 
        // AI sends ']' -> mismatch! Inject '}'. Stack: {a. Match ']'. Stack: empty.
        // Result: {"a": {"b": []}]}
        assertTrue(mismatchRepaired.contains("{\"a\": {\"b\": []}}"))
    }
}
