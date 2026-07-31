package com.example.dynamictravel.feature.travel.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dynamictravel.core.constants.AgentActions
import com.example.dynamictravel.core.util.ItineraryTimelinePayload
import com.example.dynamictravel.feature.travel.action.AppFunctionAction

@Composable
fun ItineraryTimelineCard(
    payload: ItineraryTimelinePayload,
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
                text = payload.tripTitle ?: "Travel Itinerary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            val daysList = payload.timeline ?: emptyList()

            if (daysList.isEmpty()) {
                Text(
                    text = "No itinerary details available.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                // Loop through Days
                daysList.forEach { day ->
                    Text(
                        text = "Day ${day.dayNumber ?: 1}${day.date?.let { " - $it" } ?: ""}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    val eventList = day.events ?: emptyList()

                    // Loop through precise schedule items
                    eventList.forEachIndexed { index, event ->
                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Left-side dynamic timeline node graphics
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .sizeModifier(10.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                )

                                if (index != eventList.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(45.dp) // Fixed length layout removes Intrinsic constraints errors completely
                                            .background(MaterialTheme.colorScheme.outlineVariant)
                                    )
                                }
                            }

                            // Right-side Event content text rows
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            ) {
                                Text(
                                    text = event.time ?: "Anytime",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = event.title ?: "Activity",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!event.description.isNullOrEmpty()) {
                                    Text(
                                        text = event.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!event.location.isNullOrEmpty()) {
                                    Text(
                                        text = "📍 ${event.location}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onAction(
                        AppFunctionAction(
                            actionName = AgentActions.SHOW_RECOMMENDATIONS,
                            parameters = emptyMap()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Show Recommendations")
            }
        }
    }
}

// FIXED: Clean explicit custom width/height expansion helper modifier
private fun Modifier.sizeModifier(size: androidx.compose.ui.unit.Dp): Modifier = this
    .width(size)
    .height(size)
