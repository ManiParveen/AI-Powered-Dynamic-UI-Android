package com.example.dynamictravel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dynamictravel.feature.travel.ui.screen.TravelMainScreen
import com.example.dynamictravel.feature.travel.viewmodel.TravelViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val viewModel: TravelViewModel =
                hiltViewModel()

            TravelMainScreen(
                viewModel = viewModel
            )
        }
    }
}