package ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import data.Action
import viewmodel.ActionViewModel

// Screen showing history of logged actions
@Composable
fun SummaryScreen(navController: NavController, viewModel: ActionViewModel) {
    // Detect screen orientation for responsive layout
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Landscape layout: header and content side by side
    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SummaryHeader(
                modifier = Modifier
                    .weight(0.35f)
                    .fillMaxHeight()
            )

            SummaryContent(
                modifier = Modifier.weight(0.65f),
                navController = navController,
                viewModel = viewModel
            )
        }
    // Portrait layout: header above content
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            SummaryHeader(modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(16.dp))

            SummaryContent(
                modifier = Modifier.fillMaxSize(),
                navController = navController,
                viewModel = viewModel
            )
        }
    }
}

// Header section for the Summary screen
@Composable
private fun SummaryHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(20.dp)
            )
            .border(1.dp, Color(0xFFE3EBCB), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Summary Screen",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Logged actions",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

// Content section showing logged actions from ViewModel
@Composable
private fun SummaryContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: ActionViewModel
) {
    Column(modifier = modifier) {
        // Empty state when no actions have been logged
        if (viewModel.actions.isEmpty()) {
            Text(
                text = "No actions logged yet.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            // Grid layout for action history cards
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.actions) { action: Action ->
                    // Clickable card opens the selected action detail screen
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.selectAction(action)
                                navController.navigate("detail")
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE3EBCB)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = action.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF243019)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = action.category,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF243019)
                            )
                            if (action.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = action.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF243019)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Back button returns to previous screen
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.navigationBarsPadding(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = "Back",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}