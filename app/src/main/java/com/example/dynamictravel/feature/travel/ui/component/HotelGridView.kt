package com.example.dynamictravel.feature.travel.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ContextualFlowRow
import androidx.compose.foundation.layout.ContextualFlowRowOverflow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dynamictravel.core.constants.AgentActions
import com.example.dynamictravel.core.util.HotelGridViewPayload
import com.example.dynamictravel.feature.travel.action.AppFunctionAction

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HotelGridView(
    payload: HotelGridViewPayload,
    selectedHotelId: String?,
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
                text = payload.destination?.let { "Hotels in $it" } ?: "Hotel Recommendations",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (!payload.checkInDate.isNullOrEmpty() && !payload.checkOutDate.isNullOrEmpty()) {
                Text(
                    text = "Dates: ${payload.checkInDate} to ${payload.checkOutDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val hotelList = payload.hotels ?: emptyList()

            ContextualFlowRow(
                itemCount = hotelList.size,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2,
                overflow = ContextualFlowRowOverflow.Visible
            ) { index ->
                val hotel = hotelList[index]

                // Guard check: Explicitly ensures selection triggers only when IDs match and are valid
                val isSelected = !selectedHotelId.isNullOrEmpty() && selectedHotelId == hotel.id

                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.48f)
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
                            text = hotel.hotelName ?: "Premium Stay",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = "⭐ ${hotel.rating ?: 0.0} / 5.0",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        hotel.locationDescription?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${hotel.currency ?: "USD"} ${hotel.pricePerNight ?: 0.0} / night",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (isSelected) {
                                    onAction(
                                        AppFunctionAction(
                                            actionName = "DESELECT_HOTEL",
                                            parameters = emptyMap()
                                        )
                                    )
                                } else {
                                    val actionData = mapOf(
                                        "hotelId" to (hotel.id ?: ""),
                                        "hotelName" to (hotel.hotelName ?: ""),
                                        "rating" to (hotel.rating?.toString() ?: "0.0"),
                                        "price" to (hotel.pricePerNight?.toString() ?: "0.0")
                                    )
                                    onAction(
                                        AppFunctionAction(
                                            actionName = AgentActions.SELECT_HOTEL,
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
                            Text(if (isSelected) "Deselect" else "Select")
                        }
                    }
                }
            }
        }
    }
}
