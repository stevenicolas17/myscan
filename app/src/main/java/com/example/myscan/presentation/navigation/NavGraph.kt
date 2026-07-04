package com.example.myscan.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.myscan.presentation.home.HomeScreen
import com.example.myscan.presentation.home.HomeViewModel
import com.example.myscan.presentation.scan.ScanScreen
import com.example.myscan.presentation.scan.ScanViewModel

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = "home") {
        composable("home") {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                viewModel = viewModel,
                onScanClick = { navController.navigate("scan") }
            )
            val scanResult = navController.currentBackStackEntry?.savedStateHandle?.get<com.example.myscan.domain.model.ScannedItem>("scanResult")
            LaunchedEffect(scanResult) {
                scanResult?.let {
                    viewModel.processScannedItem(it)
                    navController.currentBackStackEntry?.savedStateHandle?.remove<com.example.myscan.domain.model.ScannedItem>("scanResult")
                }
            }
        }
        composable("scan") {
            val scanViewModel: ScanViewModel = hiltViewModel()
            ScanScreen(
                viewModel = scanViewModel,
                onCancel = { navController.popBackStack() }
            )
            LaunchedEffect(Unit) {
                scanViewModel.saveEvent.collect { item ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("scanResult", item)
                }
            }
        }
    }
}