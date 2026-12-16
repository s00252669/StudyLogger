package com.example.studylogger

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val module: String,
    val title: String,
    val minutes: Int,
    val date: Long,
    val notes: String,
    val photoPath: String? = null
)
