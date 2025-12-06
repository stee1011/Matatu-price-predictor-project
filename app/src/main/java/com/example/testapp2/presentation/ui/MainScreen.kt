package com.example.testapp2.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
// import androidx.hilt.navigation.compose.hiltViewModel
import com.example.testapp2.domain.model.Location
import com.example.testapp2.presentation.viewmodel.RouteViewModel

/**
 * Main screen for the Matatu Route and Fare Predictor app
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: RouteViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
        com.example.testapp2.di.DependencyProvider.provideRouteViewModel()
    }
) {
    val uiState by viewModel.uiState.collectAsState()
    val routes by viewModel.routes.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Matatu Route & Fare Predictor",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App description
            Text(
                "Find the best Matatu routes and get accurate fare predictions in Nairobi",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Location selection
            LocationSelectionSection(
                selectedOrigin = uiState.selectedOrigin,
                selectedDestination = uiState.selectedDestination,
                onOriginSelected = viewModel::setOriginLocation,
                onDestinationSelected = viewModel::setDestinationLocation
            )

            // Route selection
            if (uiState.hasValidSelection && uiState.availableRoutes.isNotEmpty()) {
                RouteSelectionSection(
                    routes = uiState.availableRoutes,
                    selectedRoute = uiState.selectedRoute,
                    onRouteSelected = viewModel::selectRoute
                )
            }

            // Predictions display
            if (uiState.hasPredictions) {
                PredictionsSection(
                    farePrediction = uiState.farePrediction,
                    routePrediction = uiState.routePrediction,
                    fareAccuracy = uiState.fareAccuracyStatus,
                    routeAccuracy = uiState.routeAccuracyStatus
                )
            }

            // Loading indicator
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Error display
            uiState.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Location selection section
 */
@Composable
private fun LocationSelectionSection(
    selectedOrigin: Location?,
    selectedDestination: Location?,
    onOriginSelected: (Location) -> Unit,
    onDestinationSelected: (Location) -> Unit
) {
    val commonLocations = listOf(
        Location.CBD,
        Location.WESTLANDS,
        Location.KILIMANI,
        Location.KOINANGE_STREET,
        Location.RIVER_ROAD
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Select Origin & Destination",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Origin selection
        Text("From:", style = MaterialTheme.typography.bodyMedium)
        LazyColumn(
            modifier = Modifier.height(120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(commonLocations) { location ->
                LocationButton(
                    location = location,
                    isSelected = selectedOrigin?.id == location.id,
                    onClick = { onOriginSelected(location) }
                )
            }
        }

        // Destination selection
        Text("To:", style = MaterialTheme.typography.bodyMedium)
        LazyColumn(
            modifier = Modifier.height(120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(commonLocations) { location ->
                LocationButton(
                    location = location,
                    isSelected = selectedDestination?.id == location.id,
                    onClick = { onDestinationSelected(location) }
                )
            }
        }
    }
}

/**
 * Route selection section
 */
@Composable
private fun RouteSelectionSection(
    routes: List<com.example.testapp2.domain.model.Route>,
    selectedRoute: com.example.testapp2.domain.model.Route?,
    onRouteSelected: (com.example.testapp2.domain.model.Route) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Available Routes",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        LazyColumn(
            modifier = Modifier.height(150.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(routes) { route ->
                RouteCard(
                    route = route,
                    isSelected = selectedRoute?.id == route.id,
                    onClick = { onRouteSelected(route) }
                )
            }
        }
    }
}

/**
 * Predictions display section
 */
@Composable
private fun PredictionsSection(
    farePrediction: com.example.testapp2.domain.model.Fare?,
    routePrediction: com.example.testapp2.domain.model.RoutePrediction?,
    fareAccuracy: String,
    routeAccuracy: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Predictions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Fare prediction
        farePrediction?.let { fare ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Fare Prediction",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Predicted: KES ${fare.predictedFare}")
                    Text("Range: KES ${fare.getFareRange().minFare} - ${fare.getFareRange().maxFare}")
                    Text(
                        fareAccuracy,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (fare.meetsAccuracyRequirement())
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Route prediction
        routePrediction?.let { route ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Route Prediction",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Duration: ${route.estimatedDuration} minutes")
                    Text("Arrival: ${route.estimatedArrivalTime}")
                    if (route.trafficDelay > 0) {
                        Text("Traffic delay: +${route.trafficDelay} minutes")
                    }
                    Text(
                        routeAccuracy,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (route.meetsAccuracyRequirement())
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * Location selection button
 */
@Composable
private fun LocationButton(
    location: Location,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth(0.8f)
    ) {
        Text(location.name)
    }
}

/**
 * Route card for selection
 */
@Composable
private fun RouteCard(
    route: com.example.testapp2.domain.model.Route,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                route.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${route.origin.name} → ${route.destination.name}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Distance: ${route.distanceKm} km | Duration: ${route.estimatedDurationMinutes} min",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
