package com.example.a221019_awatefzamri_sirnelson_project2.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(action: ActionEntity)

    @Query("SELECT * FROM actions ORDER BY timestamp DESC")
    fun getAllActions(): Flow<List<ActionEntity>>

    @Query("DELETE FROM actions")
    suspend fun deleteAllActions()
}
