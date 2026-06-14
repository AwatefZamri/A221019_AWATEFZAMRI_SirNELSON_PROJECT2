
package com.example.a221019_awatefzamri_sirnelson_project2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ActionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ActionDatabase : RoomDatabase() {

    abstract fun actionDao(): ActionDao

    companion object {
        @Volatile
        private var INSTANCE: ActionDatabase? = null

        fun getDatabase(context: Context): ActionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ActionDatabase::class.java,
                    "action_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}

