package com.example.OpportunityOrg.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.OpportunityOrg.data.models.Category
import com.example.OpportunityOrg.data.models.Opportunity

@Database(
    entities = [Opportunity::class, Category::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(OpportunityTypeConverters::class)
abstract class OpportunityDatabase : RoomDatabase() {

    abstract fun opportunityDao(): OpportunityDao
    abstract fun categoryDao(): CategoryDao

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
            )
            .fallbackToDestructiveMigration()
            .build()
        }
    }
}
