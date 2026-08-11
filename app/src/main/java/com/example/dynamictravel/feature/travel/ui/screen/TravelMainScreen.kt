package com.example.dynamictravel.feature.travel.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.example.dynamictravel.feature.travel.action.AppFunctionAction
import com.example.dynamictravel.feature.travel.ui.DynamicUiRenderer
import com.example.dynamictravel.feature.travel.ui.component.SessionSummaryCard

import com.example.dynamictravel.feature.travel.viewmodel.TravelViewModel
import com.example.dynamictravel.feature.travel.viewmodel.UiState
import com.example.dynamictravel.core.a2ui.catalog.A2UIComponentRegistry
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelMainScreen(
    viewModel: TravelViewModel,
    registry: A2UIComponentRegistry
) {
    val uiState by viewModel.uiState.collectAsState()
    val session by viewModel.travelSession.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    // Auto-scroll to latest card when history grows
    LaunchedEffect(session.steps.size) {
        if (session.steps.isNotEmpty()) {
            listState.animateScrollToItem(session.steps.size - 1)
        }
    }

    var query by remember {
        mutableStateOf("")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Dynamic Travel Planner")
                },
               /* actions = {
                    Button(
                        onClick = {
                            // Keeps your cool reset flow layout block fully operational!
                            viewModel.resetTravelSession()
                            viewModel.processUserInput("Reset travel session context and start fresh.")
                        }
                    ) {
                        Text("Reset")
                    }
                }*/actions = {
                    Button(
                        onClick = {
                            // FIXED: Wipes all background memory and clears the screen instantly on the client side
                            // without wasting network resources or creating sticky placeholder cards!
                            viewModel.resetTravelSession()
                        }
                    ) {
                        Text("Reset")
                    }
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .imePadding()
                .padding(16.dp)
        ) {

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(session.steps) { step ->
                    DynamicUiRenderer(
                        response = step.response,
                        session = session,
                        registry = registry,
                        onActionTriggered = { action ->
                            handleAction(
                                action = action,
                                viewModel = viewModel
                            )
                        }
                    )
                }

                if (session.steps.isNotEmpty()) {
                    item {
                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )
                        SessionSummaryCard(
                            session = session
                        )
                    }
                }
            }

            when (uiState) {
                UiState.Loading -> {
                    CircularProgressIndicator()
                }

                is UiState.Error -> {
                    Text(
                        text = (uiState as UiState.Error).errorMessage
                    )
                }

                else -> Unit
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Plan a trip to Japan"
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (query.isNotBlank()) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            viewModel.processUserInput(
                                query = query,
                                isInitialSearch = session.steps.isEmpty()
                            )
                            query = ""
                        }
                    })
                )

                Spacer(
                    modifier = Modifier.padding(4.dp)
                )
                Button(
                    onClick = {
                        if (query.isNotBlank()) {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            viewModel.processUserInput(
                                query = query,
                                isInitialSearch = session.steps.isEmpty()
                            )
                            query = ""
                        }
                    }
                ) {
                    Text("Send")
                }
               /* Button(
                    onClick = {
                        if (query.isNotBlank()) {
                            viewModel.processUserInput(query)
                            query = ""
                        }
                    }
                ) {
                    Text("Send")
                }*/

            }
        }
    }
}

private fun handleAction(
    action: AppFunctionAction,
    viewModel: TravelViewModel
) {
    viewModel.handleUiComponentAction(action)
}
