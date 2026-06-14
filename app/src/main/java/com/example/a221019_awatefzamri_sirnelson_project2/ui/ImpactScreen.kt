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
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import viewmodel.ActionViewModel

// Screen showing overall activity, seed rewards, plant growth, and impact insight
@Composable
fun ImpactScreen(navController: NavController, viewModel: ActionViewModel) {

    // Count logged actions by category
    val totalActions = viewModel.actions.size
    val energyCount = viewModel.actions.count { it.category == "Energy" }
    val transportCount = viewModel.actions.count { it.category == "Transport" }
    val wasteCount = viewModel.actions.count { it.category == "Waste" }
    val manualCount = viewModel.actions.count { it.category == "Manual" }

    // Seed reward totals
    val totalSeeds = viewModel.seedPoints
    val actionSeeds = totalActions * 10
    val storySeeds = (totalSeeds - actionSeeds).coerceAtLeast(0)

    // Determine plant growth stage based on seeds
    val plantStage = when {
        totalSeeds == 0 -> "Empty Soil"
        totalSeeds < 25 -> "Seed Planted"
        totalSeeds < 60 -> "Sprout"
        totalSeeds < 120 -> "Young Plant"
        else -> "Blooming Plant"
    }

    // Visual plant symbol for each growth stage
    val plantEmoji = when {
        totalSeeds == 0 -> "🟫"
        totalSeeds < 25 -> "🌰"
        totalSeeds < 60 -> "🌱"
        totalSeeds < 120 -> "🪴"
        else -> "🌿"
    }

    // Message telling user how to reach the next plant stage
    val nextGrowthMessage = when {
        totalSeeds == 0 -> "Collect seeds by logging actions or completing Eco Stories."
        totalSeeds < 25 -> "Collect ${25 - totalSeeds} more seeds to grow a sprout."
        totalSeeds < 60 -> "Collect ${60 - totalSeeds} more seeds to grow a young plant."
        totalSeeds < 120 -> "Collect ${120 - totalSeeds} more seeds to reach the blooming stage."
        else -> "Your plant is blooming! Keep collecting seeds to maintain your sustainable habit."
    }

    // Category data used for habit insight
    val categoryCounts = mapOf(
        "Energy" to energyCount,
        "Transport" to transportCount,
        "Waste" to wasteCount,
        "Custom" to manualCount
    )

    val strongestCategory = categoryCounts.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.key ?: "None yet"
    val focusCategory = categoryCounts.minByOrNull { it.value }?.key ?: "Energy"

    // Impact level based on total actions logged
    val impactLevel = when {
        totalActions == 0 -> "Not Started"
        totalActions < 5 -> "Beginner"
        totalActions < 10 -> "Building Habit"
        else -> "Consistent Contributor"
    }

    // Suggest next action based on weakest category
    val suggestion = when (focusCategory) {
        "Energy" -> "Try reducing electricity use by switching off unused lights or devices."
        "Transport" -> "Try using public transport, walking, or carpooling for one trip this week."
        "Waste" -> "Try recycling or avoiding one single-use item today."
        else -> "Try adding one custom action that matches your daily routine."
    }

    // Motivational message based on user progress
    val impactMessage = when {
        totalActions == 0 -> "Start with one small action today."
        totalActions < 5 -> "You are building awareness through small daily choices."
        totalActions < 10 -> "Your actions are becoming consistent sustainable habits."
        else -> "Amazing progress! You are actively supporting responsible consumption."
    }

    // Scrollable impact dashboard layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top
    ) {

        // Header section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                text = "🌍 Your Impact",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Insight into your sustainable habits and next action.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Seed wallet card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3EBCB)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🌱 Seed Wallet",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$totalSeeds seeds collected",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Seeds help grow your virtual plant. Earn 10 seeds for logging an action and 5 seeds for completing an Eco Story.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF243019)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Plant growth card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3EBCB)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Plant Growth",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = plantEmoji,
                    style = MaterialTheme.typography.displayMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = plantStage,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = nextGrowthMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF243019)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Seed source breakdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImpactMiniCard(
                title = "Action Seeds",
                value = actionSeeds,
                emoji = "✅",
                modifier = Modifier.weight(1f)
            )

            ImpactMiniCard(
                title = "Story Seeds",
                value = storySeeds,
                emoji = "📚",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Impact level summary card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3EBCB)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Impact Level",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = impactLevel,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$totalActions actions logged and $totalSeeds seeds collected. $impactMessage",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF243019)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Category count cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImpactMiniCard(
                title = "Energy",
                value = energyCount,
                emoji = "⚡",
                modifier = Modifier.weight(1f)
            )

            ImpactMiniCard(
                title = "Transport",
                value = transportCount,
                emoji = "🚌",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ImpactMiniCard(
                title = "Waste",
                value = wasteCount,
                emoji = "♻️",
                modifier = Modifier.weight(1f)
            )

            ImpactMiniCard(
                title = "Custom",
                value = manualCount,
                emoji = "🌱",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Habit insight and suggestion card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3EBCB)
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Habit Insight",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Strongest habit: $strongestCategory",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Focus area: $focusCategory",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Suggested next action",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF243019)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = suggestion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF243019)
                )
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

// Small reusable card for displaying a value with an icon
@Composable
private fun ImpactMiniCard(
    title: String,
    value: Int,
    emoji: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3EBCB)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = emoji,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF243019)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$value",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF243019)
            )
        }
    }
}
