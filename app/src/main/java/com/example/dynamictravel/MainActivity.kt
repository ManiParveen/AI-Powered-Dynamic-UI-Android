package com.example.dynamictravel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dynamictravel.core.a2ui.catalog.A2UIComponentRegistry
import com.example.dynamictravel.feature.travel.ui.screen.TravelMainScreen
import com.example.dynamictravel.feature.travel.viewmodel.TravelViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var registry: A2UIComponentRegistry

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val viewModel: TravelViewModel =
                hiltViewModel()

            TravelMainScreen(
                viewModel = viewModel,
                registry = registry
            )
        }
    }
}
