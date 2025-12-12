package com.example.OpportunityOrg.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "opportunities")
data class Opportunity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val link: String,
    val notes: String,
    val category: String,
    val deadline: String?,
    val status: OpportunityStatus,
    val createdAt: Long = System.currentTimeMillis()
)

