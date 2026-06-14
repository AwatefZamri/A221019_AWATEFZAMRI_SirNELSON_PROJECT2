package data

// Data model for a logged sustainable action
data class Action(
    val name: String, // Action title
    val category: String, // Action type/category
    val description: String = "", // Extra action details
    val imageUri: String? = null // Optional photo evidence URI
)