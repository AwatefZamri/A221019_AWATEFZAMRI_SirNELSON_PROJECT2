package ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import viewmodel.ActionViewModel

// Data model for each eco story article
private data class EcoStory(
    val title: String,
    val subtitle: String,
    val content: String,
    val source: String
)

// Screen for reading SDG 12 eco stories and earning seeds
@Composable
fun StoryScreen(navController: NavController, viewModel: ActionViewModel) {

    // Local list of story content adapted from SDG 12 research themes
    val stories = listOf(
        EcoStory(
            title = "Plastic Waste",
            subtitle = "How daily choices affect waste generation",
            content = "Plastic waste is closely connected to daily consumption habits. Many plastic items are used only once before being thrown away. This creates long-term environmental pressure because plastic can remain in the environment for many years.\n\nSmall actions, such as refusing unnecessary plastic bags, bringing reusable containers, and sorting recyclable materials, can help reduce the amount of waste produced by individuals.\n\nFor SDG 12, this matters because responsible consumption is not only about buying less, but also about making better choices before, during, and after consumption.",
            source = "Source: Adapted from Springer Nature SDG 12 research themes"
        ),
        EcoStory(
            title = "Reusable vs Single-use",
            subtitle = "Why repeated use matters",
            content = "Reusable products can support sustainability, but only when they are used consistently. A reusable bottle, bag, or container needs to replace many single-use items before its benefit becomes meaningful.\n\nThis shows that sustainable behaviour is not just about owning eco-friendly items. It is about using them regularly and building habits that reduce unnecessary consumption.\n\nThis idea supports SDG 12 because responsible consumption depends on long-term behaviour, not one-time decisions.",
            source = "Source: Adapted from Springer Nature SDG 12 research themes"
        ),
        EcoStory(
            title = "Food Waste",
            subtitle = "Small habits can reduce unnecessary waste",
            content = "Food waste is a major issue linked to consumption behaviour. People may buy more than they need, forget stored food, or throw away leftovers that could still be used.\n\nSimple actions such as planning meals, checking expiry dates, storing food properly, and finishing leftovers can help reduce waste. These actions may look small, but they can create awareness about how daily choices affect resources.\n\nThis supports SDG 12 by encouraging users to become more mindful about what they consume and discard.",
            source = "Source: Adapted from Springer Nature SDG 12 research themes"
        )
    )

    // Random story shown to the user
    var currentStory by remember { mutableStateOf(stories.random()) }
    // Tracks whether the current story reward has been claimed
    var completedCurrentStory by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Header showing screen title and current seed points
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "📚 Eco Stories",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Text(
                text = "🌱 ${viewModel.seedPoints} seeds",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Scrollable story reading section
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Story content card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3EBCB)
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = currentStory.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF243019)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = currentStory.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF243019)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentStory.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF243019)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = currentStory.source,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF243019)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Completion button rewards the user with seeds once per story
            Button(
                onClick = {
                    if (!completedCurrentStory) {
                        viewModel.completeStoryReading()
                        completedCurrentStory = true
                    }
                },
                enabled = !completedCurrentStory,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE3EBCB),
                    disabledContainerColor = Color(0xFFBFC8A3)
                )
            ) {
                Text(
                    text = if (completedCurrentStory) "Completed +5 Seeds" else "Complete Reading (+5 Seeds)",
                    color = Color(0xFF243019)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Loads another random story and resets completion state
            Button(
                onClick = {
                    currentStory = stories.random()
                    completedCurrentStory = false
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = "Read Another Story",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Back button returns to the previous screen
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text("Back", color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}
