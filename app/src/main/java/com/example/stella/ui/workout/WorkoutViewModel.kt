package com.example.stella.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stella.data.local.dao.WorkoutDao
import com.example.stella.data.local.entity.WeightRecord
import com.example.stella.data.local.entity.WorkoutExercise
import com.example.stella.data.local.entity.WorkoutSession
import com.example.stella.data.local.entity.WorkoutSet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val workoutDao: WorkoutDao
) : ViewModel() {

    // Updated muscle groups
    val muscleGroupOptions = listOf("Chest", "Triceps", "Back", "Biceps", "Legs", "Shoulders", "Abs", "Cardio")

    val defaultWorkouts = mapOf(
        Calendar.MONDAY to "Back, Biceps",
        Calendar.TUESDAY to "Shoulders, Legs",
        Calendar.WEDNESDAY to "Chest, Triceps",
        Calendar.THURSDAY to "Back, Biceps",
        Calendar.FRIDAY to "Shoulders, Legs",
        Calendar.SATURDAY to "Chest, Triceps",
        Calendar.SUNDAY to "Abs, Cardio"
    )

    val exerciseBank = mapOf(
        "Chest" to listOf("Pushups", "Incline Bench Press", "Flat Bench Press", "Decline Bench Press", "Cable Fly", "Fly Machine", "Other"),
        "Triceps" to listOf("Rope Tricep Extension", "Dumbbell Tricep Extension", "Lying Dumbbell Extension", "Triceps Dips", "Triceps Kickbacks", "Reverse Grip Cable Tricep Extension", "Other"),
        "Back" to listOf("Pullups", "Lat Pulldown", "Bent Over Row", "Deadlift", "Seated Cable Row", "Other"),
        "Biceps" to listOf("Barbell Curl", "Dumbbell Curl", "Hammer Curl", "Preacher Curl", "Other"),
        "Shoulders" to listOf("Overhead Press", "Lateral Raise", "Front Raise", "Reverse Fly", "Other"),
        "Legs" to listOf("Squat", "Leg Press", "Leg Extension", "Leg Curl", "Calf Raise", "Other"),
        "Abs" to listOf("Crunches", "Plank", "Leg Raise", "Russian Twist", "Other"),
        "Cardio" to listOf("Running", "Cycling", "Swimming", "Jump Rope", "Other")
    )

    private val _allSessions = workoutDao.getAllSessions().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allSessions = _allSessions

    val unfinishedSession: StateFlow<WorkoutSession?> = workoutDao.getUnfinishedSession()
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    private val _weightRecords = workoutDao.getAllWeightRecords().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val weightRecords = _weightRecords

    private val _latestWeight = MutableStateFlow(0f)
    val latestWeight = _latestWeight.asStateFlow()

    private val _selectedDateDetails = MutableStateFlow<List<WorkoutExerciseDetails>>(emptyList())
    val selectedDateDetails = _selectedDateDetails.asStateFlow()

    init {
        viewModelScope.launch {
            val records = workoutDao.getAllWeightRecords().first()
            if (records.isEmpty()) {
                workoutDao.insertWeightRecord(WeightRecord(date = getStartOfDay(System.currentTimeMillis()), weight = 61f))
            }
            workoutDao.getLatestWeightRecord()?.let {
                _latestWeight.value = it.weight
            }
        }
    }

    fun getSessionDetails(date: Long) {
        viewModelScope.launch {
            val start = getStartOfDay(date)
            val end = start + 24 * 60 * 60 * 1000
            val session = workoutDao.getSessionByDate(start, end)
            if (session != null) {
                val exercises = workoutDao.getExercisesForSession(session.id)
                val details = exercises.map { exercise ->
                    WorkoutExerciseDetails(
                        name = exercise.exerciseName,
                        sets = workoutDao.getSetsForExercise(exercise.id)
                    )
                }
                _selectedDateDetails.value = details
            } else {
                _selectedDateDetails.value = emptyList()
            }
        }
    }

    fun getDefaultMuscleGroupForToday(): String {
        val calendar = Calendar.getInstance()
        return defaultWorkouts[calendar.get(Calendar.DAY_OF_WEEK)] ?: ""
    }

    fun saveWorkout(
        date: Long,
        muscleGroups: String,
        bodyWeight: Float,
        exercises: List<ExerciseInput>
    ) {
        viewModelScope.launch {
            val sessionId = workoutDao.insertSession(
                WorkoutSession(
                    id = currentSessionId ?: 0,
                    date = date,
                    muscleGroups = muscleGroups,
                    bodyWeight = bodyWeight,
                    currentStep = 3,
                    isFinished = true
                )
            )
            
            // Also save weight record for the day
            workoutDao.insertWeightRecord(WeightRecord(date = getStartOfDay(date), weight = bodyWeight))

            // Clear old data for this session to "sync" the current state
            workoutDao.deleteSetsForSession(sessionId)
            workoutDao.deleteExercisesForSession(sessionId)

            exercises.forEach { exerciseInput ->
                val exerciseId = workoutDao.insertExercise(
                    WorkoutExercise(
                        sessionId = sessionId,
                        exerciseName = exerciseInput.name,
                        muscleGroup = exerciseInput.muscleGroup
                    )
                )
                exerciseInput.sets.forEachIndexed { index, setInput ->
                    workoutDao.insertSet(
                        WorkoutSet(
                            exerciseId = exerciseId,
                            setNumber = index + 1,
                            reps = setInput.reps,
                            weight = setInput.weight
                        )
                    )
                }
            }
        }
    }

    fun saveWeight(weight: Float) {
        viewModelScope.launch {
            val date = getStartOfDay(System.currentTimeMillis())
            workoutDao.insertWeightRecord(WeightRecord(date = date, weight = weight))
            _latestWeight.value = weight
        }
    }

    private var currentSessionId: Long? = null
    private var currentSessionDate: Long? = null

    fun updateAutosave(
        step: Int,
        muscleGroups: String,
        bodyWeight: Float,
        exercises: List<ExerciseInput>
    ) {
        viewModelScope.launch {
            val date = currentSessionDate ?: System.currentTimeMillis()
            val session = WorkoutSession(
                id = currentSessionId ?: 0,
                date = date,
                muscleGroups = muscleGroups,
                bodyWeight = bodyWeight,
                currentStep = step,
                isFinished = false
            )
            val sessionId = workoutDao.insertSession(session)
            currentSessionId = sessionId
            currentSessionDate = date

            // Clear old data for this session to "sync" the current state
            workoutDao.deleteSetsForSession(sessionId)
            workoutDao.deleteExercisesForSession(sessionId)

            exercises.forEach { exerciseInput ->
                val exerciseId = workoutDao.insertExercise(
                    WorkoutExercise(
                        sessionId = sessionId,
                        exerciseName = exerciseInput.name,
                        muscleGroup = exerciseInput.muscleGroup
                    )
                )
                exerciseInput.sets.forEachIndexed { index, setInput ->
                    workoutDao.insertSet(
                        WorkoutSet(
                            exerciseId = exerciseId,
                            setNumber = index + 1,
                            reps = setInput.reps,
                            weight = setInput.weight
                        )
                    )
                }
            }
        }
    }

    fun resetSession() {
        currentSessionId = null
        currentSessionDate = null
    }

    suspend fun getDraftExercises(sessionId: Long): List<ExerciseInput> {
        val exercises = workoutDao.getExercisesForSession(sessionId)
        return exercises.map { exercise ->
            val sets = workoutDao.getSetsForExercise(exercise.id)
            ExerciseInput(
                name = exercise.exerciseName,
                muscleGroup = exercise.muscleGroup,
                sets = sets.map { SetInput(it.reps, it.weight) }
            )
        }
    }

    suspend fun loadDraftSession(sessionId: Long): DraftWorkoutSession? {
        val session = workoutDao.getSessionById(sessionId) ?: return null
        val exercises = getDraftExercises(sessionId)
        currentSessionId = sessionId
        currentSessionDate = session.date
        return DraftWorkoutSession(
            sessionId = session.id,
            step = session.currentStep.coerceIn(1, 3),
            muscleGroups = session.muscleGroups.split(", ").filter { it.isNotBlank() }.toSet(),
            bodyWeight = session.bodyWeight,
            exercises = exercises
        )
    }

    fun resumeSession(sessionId: Long) {
        currentSessionId = sessionId
        viewModelScope.launch {
            currentSessionDate = workoutDao.getSessionById(sessionId)?.date
        }
    }

    private fun getStartOfDay(timestamp: Long): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}

data class ExerciseInput(
    val name: String,
    val muscleGroup: String,
    val sets: List<SetInput>
)

data class SetInput(
    val reps: Int,
    val weight: Float
)

data class WorkoutExerciseDetails(
    val name: String,
    val sets: List<WorkoutSet>
)

data class DraftWorkoutSession(
    val sessionId: Long,
    val step: Int,
    val muscleGroups: Set<String>,
    val bodyWeight: Float,
    val exercises: List<ExerciseInput>
)
