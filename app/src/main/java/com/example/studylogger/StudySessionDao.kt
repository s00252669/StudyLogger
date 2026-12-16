package com.example.studylogger

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<StudySession>>

    @Query("SELECT COUNT(*) FROM sessions WHERE date >= :startTime")
    suspend fun countSessionsSince(startTime: Long): Int

    @Insert
    suspend fun insert(session: StudySession)

    @Update
    suspend fun update(session: StudySession)

    @Delete
    suspend fun delete(session: StudySession)

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()
}