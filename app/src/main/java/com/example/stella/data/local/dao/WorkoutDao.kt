package com.example.stella.data.local.dao

import androidx.room.*
import com.example.stella.data.local.entity.WeightRecord
import com.example.stella.data.local.entity.WorkoutExercise
import com.example.stella.data.local.entity.WorkoutSession
import com.example.stella.data.local.entity.WorkoutSet
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: WorkoutExercise): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(workoutSet: WorkoutSet): Long

    @Query("DELETE FROM workout_exercises WHERE sessionId = :sessionId")
    suspend fun deleteExercisesForSession(sessionId: Long): Int

    @Query("DELETE FROM workout_sets WHERE exerciseId IN (SELECT id FROM workout_exercises WHERE sessionId = :sessionId)")
    suspend fun deleteSetsForSession(sessionId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightRecord(weightRecord: WeightRecord): Long

    @Query("SELECT * FROM workout_sessions WHERE isFinished = 0 ORDER BY date DESC LIMIT 1")
    fun getUnfinishedSession(): Flow<WorkoutSession?>

    @Query("SELECT * FROM workout_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<WorkoutSession>>

    @Query("SELECT * FROM workout_sessions WHERE date >= :startOfDay AND date < :endOfDay LIMIT 1")
    suspend fun getSessionByDate(startOfDay: Long, endOfDay: Long): WorkoutSession?

    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: Long): WorkoutSession?

    @Query("SELECT * FROM workout_exercises WHERE sessionId = :sessionId")
    suspend fun getExercisesForSession(sessionId: Long): List<WorkoutExercise>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId")
    suspend fun getSetsForExercise(exerciseId: Long): List<WorkoutSet>

    @Query("SELECT * FROM weight_records ORDER BY date ASC")
    fun getAllWeightRecords(): Flow<List<WeightRecord>>

    @Query("SELECT * FROM weight_records ORDER BY date DESC LIMIT 1")
    suspend fun getLatestWeightRecord(): WeightRecord?

    @Query("""
        SELECT * FROM workout_sets 
        WHERE exerciseId IN (
            SELECT id FROM workout_exercises 
            WHERE exerciseName = :exerciseName
        ) 
        AND exerciseId != :currentExerciseId
        ORDER BY id DESC LIMIT 10
    """)
    suspend fun getPreviousSetsForExercise(exerciseName: String, currentExerciseId: Long): List<WorkoutSet>
}
