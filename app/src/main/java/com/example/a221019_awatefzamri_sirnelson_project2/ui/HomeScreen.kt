package ui

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Recycling
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import data.Action
import viewmodel.ActionViewModel
import api.RetrofitInstance

// Data used for quick action cards on the Home screen
private data class Lab4SDGInfo(
    val title: String,
    val shortDescription: String,
    val category: String
)

// Predefined sustainable actions displayed in the grid
private val lab4Items = listOf(
    Lab4SDGInfo(
        title = "Save Electricity",
        shortDescription = "Reduce unnecessary electricity usage at home or campus.",
        category = "Energy"
    ),
    Lab4SDGInfo(
        title = "Use Public Transport",
        shortDescription = "Choose buses, trains, or carpooling when possible.",
        category = "Transport"
    ),
    Lab4SDGInfo(
        title = "Practice Recycling",
        shortDescription = "Separate recyclable waste and reduce single-use materials.",
        category = "Waste"
    ),
    Lab4SDGInfo(
        title = "Reduce Food Waste",
        shortDescription = "Plan meals and finish leftovers to avoid unnecessary food waste.",
        category = "Waste"
    )

)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: ActionViewModel) {
    // Detect screen orientation for responsive layout
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Main progress data from ViewModel
    val completedActions = viewModel.actions.size
    val progress = completedActions.toFloat() / 10f
    var actionText by rememberSaveable { mutableStateOf("") }

    var environmentSuggestion by remember { mutableStateOf("Checking today's environment condition...") }

    LaunchedEffect(Unit) {
        try {
            val response = RetrofitInstance.api.getAirQuality(
                latitude = 2.9444,
                longitude = 101.7873
            )
            val latestIndex = response.hourly.time.lastIndex
            val pm10 = response.hourly.pm10.getOrNull(latestIndex) ?: 0.0
            val pm25 = response.hourly.pm2_5.getOrNull(latestIndex) ?: 0.0
            val uvIndex = response.hourly.uv_index.getOrNull(latestIndex) ?: 0.0

            val advice = when {
                pm25 <= 12.0 -> "Air quality looks good today. Suitable for walking, cycling, or outdoor clean-up activities."
                pm25 <= 35.4 -> "Air quality is moderate today. Outdoor eco actions are okay, but keep them light if you are sensitive to air pollution."
                else -> "Air quality is less healthy today. Try indoor eco actions such as sorting recyclables or reducing food waste."
            }

            environmentSuggestion = "PM2.5: $pm25 µg/m³ | PM10: $pm10 µg/m³ | UV: $uvIndex\n$advice"
        } catch (e: Exception) {
            environmentSuggestion = "Unable to load live environment data. Please check your internet connection."
        }
    }

    // Plant growth is based on collected seed points
    val totalSeeds = viewModel.seedPoints
    val plantStage = when {
        totalSeeds == 0 -> "Empty Soil"
        totalSeeds < 25 -> "Seed Planted"
        totalSeeds < 60 -> "Sprout"
        totalSeeds < 120 -> "Young Plant"
        else -> "Blooming Plant"
    }
    val plantEmoji = when {
        totalSeeds == 0 -> "🟫"
        totalSeeds < 25 -> "🌰"
        totalSeeds < 60 -> "🌱"
        totalSeeds < 120 -> "🪴"
        else -> "🌿"
    }

    // Landscape layout: header and action grid side by side
    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                shadowElevation = 6.dp,
                shape = RoundedCornerShape(24.dp)
            ) {
                HeaderPanel(
                    actionText = actionText,
                    onActionTextChange = { actionText = it },
                    onPlusClick = {
                        if (actionText.isNotBlank()) {
                            viewModel.selectAction(
                                Action(
                                    name = actionText,
                                    category = "Manual",
                                    description = "Manually logged action"
                                )
                            )
                            actionText = ""
                            navController.navigate("input")
                        }
                    },
                    completedActions = completedActions,
                    progress = progress,
                    recentAction = viewModel.actions.lastOrNull()?.name
                )
            }
            ActionListSection(
                modifier = Modifier.weight(0.58f),
                navController = navController,
                viewModel = viewModel,
                totalSeeds = totalSeeds,
                plantStage = plantStage,
                plantEmoji = plantEmoji,
                environmentSuggestion = environmentSuggestion
            )
        }
    // Portrait layout: header at top and bottom navigation below
    } else {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            topBar = {
                Surface(shadowElevation = 6.dp) {
                    HeaderPanel(
                        actionText = actionText,
                        onActionTextChange = { actionText = it },
                        onPlusClick = {
                            if (actionText.isNotBlank()) {
                                viewModel.selectAction(
                                    Action(
                                        name = actionText,
                                        category = "Manual",
                                        description = "Custom action entered from the home screen"
                                    )
                                )
                                actionText = ""
                                navController.navigate("input")
                            }
                        },
                        completedActions = completedActions,
                        progress = progress,
                        recentAction = viewModel.actions.lastOrNull()?.name
                    )
                }
            },
            bottomBar = {
                NavigationShortcutBar(navController = navController)
            }
        ) { innerPadding ->
            ActionListSection(
                modifier = Modifier.padding(innerPadding),
                navController = navController,
                viewModel = viewModel,
                totalSeeds = totalSeeds,
                plantStage = plantStage,
                plantEmoji = plantEmoji,
                environmentSuggestion = environmentSuggestion
            )
        }
    }
}

// Top section: app title, manual input, progress bar, and recent action
@Composable
private fun HeaderPanel(
    actionText: String,
    onActionTextChange: (String) -> Unit,
    onPlusClick: () -> Unit,
    completedActions: Int,
    progress: Float,
    recentAction: String?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // App title area
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = "Responsible Consumption",
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = "Responsible Consumption Tracker",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Track your daily sustainable actions for SDG 12",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Manual action input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = actionText,
                onValueChange = onActionTextChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Log your action...") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                    cursorColor = MaterialTheme.colorScheme.tertiary
                )
            )

            IconButton(onClick = onPlusClick) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Progress indicator based on logged actions
        LinearProgressIndicator(
            progress = { progress.coerceAtMost(1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = Color(0xFFA3BF77),
            trackColor = Color(0xFFD8E4C0)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Progress: $completedActions actions logged",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )

        if (recentAction != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Recent: $recentAction",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

// Main content section: plant growth card and action cards grid
@Composable
private fun ActionListSection(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: ActionViewModel,
    totalSeeds: Int,
    plantStage: String,
    plantEmoji: String,
    environmentSuggestion: String
) {
    // Two-column grid for action cards
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Full-width plant growth card before action cards
        item(span = { GridItemSpan(maxLineSpan) }) {
            PlantGrowthCard(
                totalSeeds = totalSeeds,
                plantStage = plantStage,
                plantEmoji = plantEmoji
            )
        }

        // Full-width live environment check card from external API
        item(span = { GridItemSpan(maxLineSpan) }) {
            EnvironmentCheckCard(environmentSuggestion = environmentSuggestion)
        }

        // Quick action cards
        items(lab4Items) { item ->
            ExpandableActionCard(
                item = item,
                count = viewModel.actions.count { it.name == item.title },
                onAdd = {
                    viewModel.addAction(
                        Action(
                            name = item.title,
                            category = item.category,
                            description = item.shortDescription
                        )
                    )
                },
                onUndo = {
                    val current = viewModel.actions.lastOrNull()
                    if (current != null && current.name == item.title) {
                        viewModel.removeLastAction()
                    }
                }
            )
        }
    }
}

// Shows virtual plant progress based on seed points
@Composable
private fun PlantGrowthCard(
    totalSeeds: Int,
    plantStage: String,
    plantEmoji: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3EBCB)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = plantEmoji,
                style = MaterialTheme.typography.headlineMedium
            )

            Column {
                Text(
                    text = plantStage,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF243019)
                )
                Text(
                    text = "$totalSeeds seeds collected",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF243019)
                )
            }
        }
    }
}

// Shows live environment data loaded from the external Open-Meteo API
@Composable
private fun EnvironmentCheckCard(environmentSuggestion: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF5F6F32)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "🌤 Today's Eco Suggestion",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = environmentSuggestion,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}

// Expandable card for logging or undoing a sustainable action
@Composable
private fun ExpandableActionCard(
    item: Lab4SDGInfo,
    count: Int,
    onAdd: () -> Unit,
    onUndo: () -> Unit
) {
    // Local state for expanding/collapsing this card
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (expanded) 225.dp else 105.dp)
            .clickable { expanded = !expanded }
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary
        )
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val taskIcon = when (item.title) {
                    "Save Electricity" -> Icons.Default.Bolt
                    "Use Public Transport" -> Icons.Default.DirectionsBus
                    else -> Icons.Default.Recycling
                }

                Icon(
                    imageVector = taskIcon,
                    contentDescription = item.title,
                    tint = MaterialTheme.colorScheme.onSecondary
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondary
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Logged: $count time(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondary
            )

            // Show details and buttons only when card is expanded
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = item.shortDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onAdd,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    }

                    Button(
                        onClick = onUndo,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = "Undo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
// Bottom navigation bar for History, Stories, Impact, Gallery, and Community screens
@Composable
private fun NavigationShortcutBar(navController: NavController) {
    Surface(
        modifier = Modifier.navigationBarsPadding(),
        shadowElevation = 12.dp,
        color = MaterialTheme.colorScheme.primary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // History
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { navController.navigate("summary") }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "History",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "History",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // Stories
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { navController.navigate("story") }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = "Stories",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Stories",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // Impact
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { navController.navigate("impact") }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = "Impact",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Impact",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // Gallery
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { navController.navigate("gallery") }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = "Gallery",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Gallery",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            // Community
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { navController.navigate("community") }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = "Community",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Community",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}