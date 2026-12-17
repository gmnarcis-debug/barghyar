package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BarghYarDao {
  @Query("SELECT * FROM saved_circuits ORDER BY updatedAt DESC")
  fun getAllCircuits(): Flow<List<CircuitEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCircuit(circuit: CircuitEntity): Long

  @Query("DELETE FROM saved_circuits WHERE id = :id")
  suspend fun deleteCircuit(id: Long)

  @Query("SELECT * FROM lesson_progress")
  fun getAllProgress(): Flow<List<LessonProgressEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun setLessonProgress(progress: LessonProgressEntity)

  @Query("DELETE FROM lesson_progress WHERE lessonId = :lessonId")
  suspend fun removeLessonProgress(lessonId: String)
}
