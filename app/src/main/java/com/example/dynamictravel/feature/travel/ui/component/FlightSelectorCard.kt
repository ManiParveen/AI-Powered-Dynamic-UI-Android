package com.example.dynamictravel.feature.travel.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dynamictravel.core.constants.AgentActions
import com.example.dynamictravel.core.util.FlightSelectorPayload
import com.example.dynamictravel.feature.travel.action.AppFunctionAction

@Composable
fun FlightSelectorCard(
    payload: FlightSelectorPayload,
    selectedFlightId: String?,
    onAction: (AppFunctionAction) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Flight Selection",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            val targetDestination = payload.searchCriteria?.destination ?: payload.destination ?: ""
            val targetOrigin = payload.searchCriteria?.origin ?: payload.origin ?: ""

            if (targetDestination.isNotBlank()) {
                Text(
                    text = "Route: $targetOrigin to $targetDestination",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            payload.flights?.forEach { flight ->
                // Guard check: Prevents null == null from marking every button as active
                val isSelected = !selectedFlightId.isNullOrEmpty() && selectedFlightId == flight.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "${flight.airline ?: "Unknown Airline"} (${flight.flightNumber ?: ""})",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(text = "Route: ${flight.displayDepartureAirport} ➔ ${flight.displayArrivalAirport}")
                        Text(text = "Time: ${flight.displayDepartureTime} - ${flight.displayArrivalTime} (${flight.duration ?: ""})")

                        Text(
                            text = "Price: ${flight.currency ?: "USD"} ${flight.price ?: 0.0}",
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (isSelected) {
                                    onAction(
                                        AppFunctionAction(
                                            actionName = "DESELECT_FLIGHT",
                                            parameters = emptyMap()
                                        )
                                    )
                                } else {
                                    val actionData = mapOf(
                                        "flightId" to (flight.id ?: ""),
                                        "airline" to (flight.airline ?: ""),
                                        "price" to (flight.price?.toString() ?: "0.0"),
                                        "flightNumber" to (flight.flightNumber ?: "")
                                    )
                                    onAction(
                                        AppFunctionAction(
                                            actionName = AgentActions.SELECT_FLIGHT,
                                            parameters = actionData
                                        )
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (isSelected) "Deselect Flight" else "Select Flight")
                        }
                    }
                }
            }
        }
    }
}
