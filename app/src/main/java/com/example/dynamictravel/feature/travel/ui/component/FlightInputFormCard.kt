package com.example.dynamictravel.feature.travel.ui.component

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.dynamictravel.core.network.FormFields
import com.example.dynamictravel.feature.travel.model.TravelSession
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlightInputFormCard(
    formTitle: String?,
    submitButtonText: String?,
    originCity: String? = null,
    destinationCity: String? = null,
    tripType: String? = null,
    budget: String? = null,
    departureDate: String? = null,
    returnDate: String? = null,
    preferredTime: String? = null,
    preferredCurrency: String? = null,
    fields: FormFields?,
    session: TravelSession,
    onSubmitFormCompiledText: (compiledPrompt: String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val displayTitle = formTitle ?: "Plan Your Journey"
    val btnText = submitButtonText ?: "Search Flights"

    val sourceLabel = fields?.sourceLabel ?: "Departure City"
    val destLabel = fields?.destinationLabel ?: "Destination City"
    val departureDateLabel = fields?.departureDateLabel ?: "Departure Date"
    val returnDateLabel = fields?.returnDateLabel ?: "Return Date"

    val isDepartureInvalid = departureDateLabel.contains("invalid", ignoreCase = true)
    val isReturnInvalid = returnDateLabel.contains("invalid", ignoreCase = true)

    val tripTypeOptions = fields?.flightTypeOptions ?: listOf("One-Way", "Round-Trip")
    val budgetOptions = fields?.budgetPreferenceOptions ?: listOf("Economy", "Premium Economy", "Business", "First")
    val timeOptions = fields?.timePreferenceOptions ?: listOf("Morning", "Afternoon", "Evening")
    val currencyOptions = listOf("INR", "USD", "EUR", "GBP")

    // State Persistence Synchronization: Directly bound to session memory keys to prevent state loss
    var sourceText by remember(session.formSourceCity, originCity) { 
        mutableStateOf(originCity ?: session.formSourceCity.ifBlank { "" }) 
    }
    var destText by remember(session.formDestCity, destinationCity) { 
        mutableStateOf(destinationCity ?: session.formDestCity.ifBlank { "" }) 
    }
    var departureDateText by remember(session.formDepartureDate, departureDate) { 
        mutableStateOf(departureDate ?: session.formDepartureDate.ifBlank { "" }) 
    }
    var returnDateText by remember(session.formReturnDate, returnDate) { 
        mutableStateOf(returnDate ?: session.formReturnDate.ifBlank { "" }) 
    }

    var selectedTripType by remember(session.formTripType, tripType) { 
        mutableStateOf(tripType ?: session.formTripType.ifBlank { "One-Way" }) 
    }
    var selectedBudget by remember(session.formBudget, budget) { 
        mutableStateOf(budget ?: if (session.formBudget.isNotBlank()) session.formBudget else null) 
    }
    var selectedTime by remember(session.formTimeWindow, preferredTime) { 
        mutableStateOf(preferredTime ?: if (session.formTimeWindow.isNotBlank()) session.formTimeWindow else null) 
    }
    var selectedCurrency by remember(session.formCurrency, preferredCurrency) { 
        mutableStateOf(preferredCurrency ?: if (session.formCurrency.isNotBlank()) session.formCurrency else null) 
    }

    val isReturnRequired = selectedTripType.equals("Round-Trip", ignoreCase = true)
    val isSubmitEnabled = sourceText.isNotBlank() &&
            destText.isNotBlank() &&
            departureDateText.isNotBlank() &&
            (!isReturnRequired || returnDateText.isNotBlank())

    val calendar = Calendar.getInstance()

    val departureDatePicker = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            departureDateText = "$year-${month + 1}-$dayOfMonth"
            focusManager.clearFocus()
            keyboardController?.hide()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.minDate = System.currentTimeMillis()
    }

    val returnDatePicker = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            returnDateText = "$year-${month + 1}-$dayOfMonth"
            focusManager.clearFocus()
            keyboardController?.hide()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.minDate = System.currentTimeMillis()
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Column(
            modifier = Modifier
                .padding(top = 24.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            OutlinedTextField(
                value = sourceText,
                onValueChange = { sourceText = it },
                label = { Text(sourceLabel) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) })
            )

            OutlinedTextField(
                value = destText,
                onValueChange = { destText = it },
                label = { Text(destLabel) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { 
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            )

            Text(
                text = "Journey Type Preference",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tripTypeOptions.forEach { type ->
                    FilterChip(
                        selected = selectedTripType == type,
                        onClick = { 
                            selectedTripType = type 
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        label = { Text(type) },
                        colors = chipColors
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = departureDateText,
                    onValueChange = { },
                    label = { Text(if (isDepartureInvalid) "Invalid Departure Date Selected" else departureDateLabel) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { departureDatePicker.show() },
                    enabled = false,
                    readOnly = true,
                    isError = isDepartureInvalid,
                    trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                    colors = TextFieldDefaults.colors(
                        disabledTextColor = if (isDepartureInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        disabledLabelColor = if (isDepartureInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledTrailingIconColor = if (isDepartureInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (isDepartureInvalid) {
                    Text(
                        text = "Please select a valid upcoming future calendar date.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                    )
                }
            }

            if (isReturnRequired) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = returnDateText,
                        onValueChange = { },
                        label = { Text(if (isReturnInvalid) "Invalid Return Date Selected" else returnDateLabel) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { returnDatePicker.show() },
                        enabled = false,
                        readOnly = true,
                        isError = isReturnInvalid,
                        trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        colors = TextFieldDefaults.colors(
                            disabledTextColor = if (isReturnInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            disabledContainerColor = MaterialTheme.colorScheme.surface,
                            disabledLabelColor = if (isReturnInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledTrailingIconColor = if (isReturnInvalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    if (isReturnInvalid) {
                        Text(
                            text = "Please select a valid return date occurring after the departure date.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = "Budget Preference (Optional)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                budgetOptions.forEach { budget ->
                    FilterChip(
                        selected = selectedBudget == budget,
                        onClick = { 
                            selectedBudget = if (selectedBudget == budget) null else budget 
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        label = { Text(budget) },
                        colors = chipColors
                    )
                }
            }

            Text(
                text = "Preferred Schedule Window (Optional)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timeOptions.forEach { timeWindow ->
                    FilterChip(
                        selected = selectedTime == timeWindow,
                        onClick = { 
                            selectedTime = if (selectedTime == timeWindow) null else timeWindow 
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        label = { Text(timeWindow) },
                        colors = chipColors
                    )
                }
            }

            Text(
                text = "Preferred Currency (Optional)",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                currencyOptions.forEach { currency ->
                    FilterChip(
                        selected = selectedCurrency == currency,
                        onClick = { 
                            selectedCurrency = if (selectedCurrency == currency) null else currency 
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        label = { Text(currency) },
                        colors = chipColors
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isSubmitEnabled) {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        val returnContext = if (isReturnRequired) " returning back on $returnDateText" else ""
                        val budgetContext = if (selectedBudget != null) "$selectedBudget " else ""
                        val currencyContext = if (selectedCurrency != null) "in $selectedCurrency " else ""
                        val timeContext = if (selectedTime != null) "with departure schedule preference set to $selectedTime " else ""
                        val currencyFinal = selectedCurrency ?: "USD"
                        
                        val structuredRequest = "Search ${budgetContext}flights ${currencyContext}for a $selectedTripType journey departing from $sourceText travelling to $destText on date $departureDateText$returnContext ${timeContext}. ALL PRICES MUST BE IN $currencyFinal."
                        onSubmitFormCompiledText(structuredRequest.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = isSubmitEnabled
            ) {
                Text(text = btnText)
            }
        }
    }
}
