package com.example.a221019_awatefzamri_sirnelson_project2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "actions")
data class ActionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val category: String,
    val description: String,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
