package com.example.dynamictravel.feature.travel.ui.component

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.dynamictravel.core.network.FormFields
import com.example.dynamictravel.feature.travel.model.TravelSession
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HotelInputFormCard(
    formTitle: String?,
    submitButtonText: String?,
    destination: String? = null,
    checkInDate: String? = null,
    checkOutDate: String? = null,
    fields: FormFields?,
    session: TravelSession,
    onSubmitFormCompiledText: (compiledPrompt: String) -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val displayTitle = formTitle ?: "Hotel Accommodation Details"
    val btnText = submitButtonText ?: "Find Hotels"

    val roomOptions = fields?.roomTypeOptions ?: listOf("Standard", "Deluxe", "Suite")
    val guestOptions = fields?.guestOptions ?: listOf("1 Guest", "2 Guests", "Family")

    val destCity = destination ?: session.destination ?: "Mumbai"
    val flightDateStr = checkInDate ?: session.flight?.departureDate ?: "2026-08-28"

    val isOneWay = session.formTripType.equals("One-Way", ignoreCase = true)
    val showStayDurationInput = fields?.stayDurationLabel != null && isOneWay

    var stayDurationInput by rememberSaveable(session.formStayNights) { 
        mutableStateOf(session.formStayNights.ifBlank { "" }) 
    }

    // AUTOMATIC TIMELINE MATHEMATICS: Pulls flight dates natively to drop manual choices entirely
    val calculatedDaysText = remember(session.formDepartureDate, session.formReturnDate, stayDurationInput, showStayDurationInput) {
        if (showStayDurationInput && stayDurationInput.isNotBlank()) {
            "$stayDurationInput Nights"
        } else if (session.formDepartureDate.isNotBlank() && session.formReturnDate.isNotBlank()) {
            try {
                val dateFormat = SimpleDateFormat("yyyy-M-d", Locale.getDefault())
                val date1 = dateFormat.parse(session.formDepartureDate)
                val date2 = dateFormat.parse(session.formReturnDate)
                if (date1 != null && date2 != null) {
                    val diffInMillis = date2.time - date1.time
                    val days = TimeUnit.MILLISECONDS.toDays(diffInMillis)
                    if (days > 0) "$days Days" else "4 Days"
                } else "4 Days"
            } catch (e: Exception) {
                "4 Days"
            }
        } else {
            "4 Days"
        }
    }

    var selectedRoom by rememberSaveable { mutableStateOf(roomOptions.firstOrNull() ?: "Standard") }
    var selectedGuests by rememberSaveable { mutableStateOf(guestOptions.firstOrNull() ?: "2 Guests") }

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

            // AUTOMATED STAY INFORMATION LAYER: Displays calculated duration cleanly
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showStayDurationInput) {
                    OutlinedTextField(
                        value = stayDurationInput,
                        onValueChange = { stayDurationInput = it },
                        label = { Text(fields?.stayDurationLabel ?: "Number of Nights") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        })
                    )
                } else {
                    Text(
                        text = "Stay Duration",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = calculatedDaysText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = "Room Class Preference",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roomOptions.forEach { roomClass ->
                    FilterChip(
                        selected = selectedRoom == roomClass,
                        onClick = { 
                            selectedRoom = roomClass 
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        label = { Text(roomClass) },
                        colors = chipColors
                    )
                }
            }

            Text(
                text = "Number of Guests",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                guestOptions.forEach { guests ->
                    FilterChip(
                        selected = selectedGuests == guests,
                        onClick = { 
                            selectedGuests = guests 
                            focusManager.clearFocus()
                            keyboardController?.hide()
                        },
                        label = { Text(guests) },
                        colors = chipColors
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))
    Button(
        onClick = {
            focusManager.clearFocus()
            keyboardController?.hide()
            // Reinforce currency preference in the hotel search prompt
            val currencyContext = "ALL PRICES MUST BE IN ${session.formCurrency}."
            val structuredRequest = if (showStayDurationInput) {
                "Search premium hotels in $destCity checking in on flight arrival date $flightDateStr for a stay of $stayDurationInput nights with a $selectedRoom room option for $selectedGuests. $currencyContext"
            } else {
                "Search premium hotels in $destCity checking in on flight arrival date $flightDateStr for a precise duration of $calculatedDaysText with a $selectedRoom room option for $selectedGuests. $currencyContext"
            }
            onSubmitFormCompiledText(structuredRequest)
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        enabled = if (showStayDurationInput) stayDurationInput.isNotBlank() else true
    ) {
        Text(text = btnText)
    }
}
