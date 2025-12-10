package com.example.test_project.data

import androidx.room.TypeConverter

class OpportunityTypeConverters {

    @TypeConverter
    fun fromStatus(value: OpportunityStatus): String = value.name

    @TypeConverter
    fun toStatus(value: String): OpportunityStatus = OpportunityStatus.valueOf(value)
}

