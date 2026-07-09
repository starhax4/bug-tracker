package com.example.bugtracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "issues")
data class Issue(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val priority: String, // e.g., LOW, MEDIUM, HIGH
    val status: String,   // e.g., OPEN, IN_PROGRESS, CLOSED
    val creationDate: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
