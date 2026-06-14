package viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a221019_awatefzamri_sirnelson_project2.data.local.ActionDao
import com.example.a221019_awatefzamri_sirnelson_project2.data.local.ActionDatabase
import com.example.a221019_awatefzamri_sirnelson_project2.data.local.ActionEntity
import data.Action
import kotlinx.coroutines.launch

// ViewModel manages shared app data across screens
class ActionViewModel : ViewModel() {
    private var actionDao: ActionDao? = null
    private var isRoomInitialized = false

    // List of logged sustainable actions
    var actions = mutableStateListOf<Action>()
        private set
    // Selected action for editing or detail view
    var selectedAction by mutableStateOf<Action?>(null)
        private set
    // Reward points used for plant growth
    var seedPoints by mutableStateOf(0)
        private set

    // Reward values
    private val actionReward = 10
    private val storyReward = 5

    // Initialize Room database and load saved actions safely
    fun initializeRoom(context: Context) {
        if (isRoomInitialized) return

        try {
            val database = ActionDatabase.getDatabase(context)
            actionDao = database.actionDao()
            isRoomInitialized = true

            viewModelScope.launch {
                actionDao?.getAllActions()?.collect { savedActions ->
                    actions.clear()
                    actions.addAll(savedActions.map { it.toAction() })
                }
            }
        } catch (e: Exception) {
            // Keep app stable if Room compiler/generation is unavailable
            actionDao = null
            isRoomInitialized = true
        }
    }

    // Convert Room entity to UI data class
    private fun ActionEntity.toAction(): Action {
        return Action(
            name = name,
            category = category,
            description = description,
            imageUri = imageUri
        )
    }

    // Convert UI data class to Room entity
    private fun Action.toEntity(): ActionEntity {
        return ActionEntity(
            name = name,
            category = category,
            description = description,
            imageUri = imageUri
        )
    }

    // Add seed points
    fun addSeeds(points: Int) {
        seedPoints += points
    }

    // Reward user after completing a story
    fun completeStoryReading() {
        addSeeds(storyReward)
    }

    // Store selected action before navigating
    fun selectAction(action: Action) {
        selectedAction = action
    }

    // Confirm custom action, save it locally with Room, and reward seeds
    fun confirmSelectedAction() {
        selectedAction?.let { action ->
            viewModelScope.launch {
                if (actionDao != null) {
                    actionDao?.insertAction(action.toEntity())
                } else {
                    actions.add(action)
                }
                addSeeds(actionReward)
            }
        }
    }

    // Add quick action, save it locally with Room, and reward seeds
    fun addAction(action: Action) {
        viewModelScope.launch {
            if (actionDao != null) {
                actionDao?.insertAction(action.toEntity())
            } else {
                actions.add(action)
            }
            addSeeds(actionReward)
        }
    }

    // Undo last action and remove reward
    fun removeLastAction() {
        if (actions.isNotEmpty()) {
            actions.removeAt(actions.lastIndex)
            seedPoints = (seedPoints - actionReward).coerceAtLeast(0)
        }
    }
}