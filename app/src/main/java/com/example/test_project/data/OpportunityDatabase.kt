package com.example.test_project.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [Opportunity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(OpportunityTypeConverters::class)
abstract class OpportunityDatabase : RoomDatabase() {

    abstract fun opportunityDao(): OpportunityDao

    companion object {
        @Volatile
        private var instance: OpportunityDatabase? = null

        fun getInstance(context: Context): OpportunityDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): OpportunityDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                OpportunityDatabase::class.java,
                "opportunity-organizer.db"
            ).build()
        }
    }
}

