package com.example.test_project.data

import androidx.room.TypeConverter
import com.example.test_project.data.models.OpportunityStatus

class OpportunityTypeConverters {

    @TypeConverter
    fun fromStatus(value: OpportunityStatus): String = value.name

    @TypeConverter
    fun toStatus(value: String): OpportunityStatus = OpportunityStatus.valueOf(value)
}
