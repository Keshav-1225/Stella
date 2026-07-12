package com.example.stella.ui.workout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordWorkoutScreen(
    viewModel: WorkoutViewModel,
    onFinish: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var isInitialized by remember { mutableStateOf(false) }
    
    // Step 1: Muscle Groups
    var selectedMuscleGroups by remember { mutableStateOf(setOf<String>()) }
    
    // Step 2: Body Weight
    var bodyWeight by remember { mutableStateOf("") }

    val unfinishedSession by viewModel.unfinishedSession.collectAsState()
    val latestWeight by viewModel.latestWeight.collectAsState()
    val exerciseInputs = remember { mutableStateListOf<ExerciseInput>() }
    
    LaunchedEffect(unfinishedSession?.id) {
        if (isInitialized) return@LaunchedEffect
        val draft = unfinishedSession
        if (draft != null) {
            viewModel.loadDraftSession(draft.id)?.let { session ->
                selectedMuscleGroups = session.muscleGroups
                bodyWeight = if (session.bodyWeight > 0f) session.bodyWeight.toString() else ""
                exerciseInputs.clear()
                exerciseInputs.addAll(session.exercises)
                step = session.step
            }
        } else {
            val default = viewModel.getDefaultMuscleGroupForToday()
            if (default.isNotEmpty()) {
                selectedMuscleGroups = default.split(", ").toSet()
            }
            if (latestWeight != 0f) {
                bodyWeight = latestWeight.toString()
            }
        }
        isInitialized = true
    }
    LaunchedEffect(latestWeight) {
        if (isInitialized && bodyWeight.isEmpty() && latestWeight != 0f && unfinishedSession == null) {
            bodyWeight = latestWeight.toString()
        }
    }

    LaunchedEffect(isInitialized) {
        if (!isInitialized) return@LaunchedEffect
        snapshotFlow {
            Triple(
                step,
                WorkoutAutosaveSnapshot(
                    muscleGroups = selectedMuscleGroups.joinToString(", "),
                    bodyWeight = bodyWeight.toFloatOrNull() ?: 0f,
                    exercises = exerciseInputs.toList()
                ),
                unfinishedSession?.id
            )
        }.collectLatest { (currentStep, snapshot, _) ->
            delay(250)
            viewModel.updateAutosave(
                step = currentStep,
                muscleGroups = snapshot.muscleGroups,
                bodyWeight = snapshot.bodyWeight,
                exercises = snapshot.exercises
            )
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Record Workout - Step $step/3") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            when (step) {
                1 -> {
                    Text("Which muscle groups did you train?", style = MaterialTheme.typography.titleLarge)
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    val muscleIcons = mapOf(
                        "Chest" to Icons.Default.FitnessCenter,
                        "Triceps" to Icons.Default.Extension,
                        "Back" to Icons.AutoMirrored.Filled.FormatListBulleted,
                        "Biceps" to Icons.Default.Bolt,
                        "Legs" to Icons.AutoMirrored.Filled.DirectionsWalk,
                        "Shoulders" to Icons.Default.Accessibility,
                        "Abs" to Icons.Default.Grid3x3,
                        "Cardio" to Icons.AutoMirrored.Filled.DirectionsRun
                    )

                    Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                        val chunks = viewModel.muscleGroupOptions.chunked(2)
                        chunks.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { muscle ->
                                    val isSelected = selectedMuscleGroups.contains(muscle)
                                    Card(
                                        onClick = {
                                            selectedMuscleGroups = if (isSelected) {
                                                selectedMuscleGroups - muscle
                                            } else {
                                                selectedMuscleGroups + muscle
                                            }
                                        },
                                        modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                    muscleIcons[muscle] ?: Icons.Default.FitnessCenter,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(muscle, style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { 
                            step = 2 
                        }, 
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        enabled = selectedMuscleGroups.isNotEmpty()
                    ) {
                        Text("Next")
                    }
                }
                2 -> {
                    Text("What is your weight today?", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = bodyWeight,
                        onValueChange = { bodyWeight = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = { 
                            viewModel.saveWeight(bodyWeight.toFloatOrNull() ?: 0f)
                            step = 3 
                        }, 
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text("Next")
                    }
                }
                3 -> {
                    ExerciseRecordingStep(
                        exerciseInputs = exerciseInputs,
                        selectedMuscleGroups = selectedMuscleGroups,
                        exerciseBank = viewModel.exerciseBank,
                        onUpdate = {},
                        onSave = {
                            viewModel.saveWorkout(
                                date = System.currentTimeMillis(),
                                muscleGroups = selectedMuscleGroups.joinToString(", "),
                                bodyWeight = bodyWeight.toFloatOrNull() ?: 0f,
                                exercises = exerciseInputs
                            )
                            viewModel.resetSession()
                            onFinish()
                        }
                    )
                }
            }
        }
    }
}

private data class WorkoutAutosaveSnapshot(
    val muscleGroups: String,
    val bodyWeight: Float,
    val exercises: List<ExerciseInput>
)

@Composable
fun ExerciseRecordingStep(
    exerciseInputs: MutableList<ExerciseInput>,
    selectedMuscleGroups: Set<String>,
    exerciseBank: Map<String, List<String>>,
    onUpdate: () -> Unit,
    onSave: () -> Unit
) {
    val availableExercises = selectedMuscleGroups.flatMap { exerciseBank[it] ?: emptyList() }.distinct()
    
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsIndexed(exerciseInputs) { index, exercise ->
            ExerciseInputItem(
                exercise = exercise,
                availableExercises = if (availableExercises.isEmpty()) listOf("Other") else availableExercises,
                onUpdate = { updated -> 
                    exerciseInputs[index] = updated
                    onUpdate()
                },
                onDelete = { 
                    exerciseInputs.removeAt(index)
                    onUpdate()
                }
            )
        }
        item {
            Button(
                onClick = { 
                    exerciseInputs.add(ExerciseInput("", selectedMuscleGroups.firstOrNull() ?: "", mutableListOf())) 
                    onUpdate()
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Add Exercise")
            }
        }
        item {
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
            ) {
                Text("Finish and Save")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseInputItem(
    exercise: ExerciseInput,
    availableExercises: List<String>,
    onUpdate: (ExerciseInput) -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var isOtherSelected by remember { mutableStateOf(exercise.name.isNotEmpty() && !availableExercises.contains(exercise.name)) }

    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = if (isOtherSelected) "Other" else exercise.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Select Exercise") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            availableExercises.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        if (option == "Other") {
                                            isOtherSelected = true
                                            onUpdate(exercise.copy(name = ""))
                                        } else {
                                            isOtherSelected = false
                                            onUpdate(exercise.copy(name = option))
                                        }
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (isOtherSelected) {
                        OutlinedTextField(
                            value = exercise.name,
                            onValueChange = { onUpdate(exercise.copy(name = it)) },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            label = { Text("Manual Exercise Name") },
                            singleLine = true
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            exercise.sets.forEachIndexed { sIndex, set ->
                var weightStr by rememberSaveable(sIndex, exercise.name) { mutableStateOf(if (set.weight == 0f) "" else set.weight.toString()) }
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("Set ${sIndex + 1}:", modifier = Modifier.width(50.dp), style = MaterialTheme.typography.bodySmall)
                    
                    // Reps with +/- buttons
                    Row(
                        verticalAlignment = Alignment.CenterVertically, 
                        modifier = Modifier.weight(1.2f),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(
                            onClick = { 
                                val newReps = (set.reps - 1).coerceAtLeast(0)
                                onUpdate(exercise.copy(sets = exercise.sets.toMutableList().apply { 
                                    this[sIndex] = set.copy(reps = newReps) 
                                }))
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease Reps", modifier = Modifier.size(18.dp))
                        }
                        
                        Text(
                            text = (if (set.reps == 0 && set.weight == 0f) 10 else set.reps).toString(),
                            modifier = Modifier.width(24.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        
                        IconButton(
                            onClick = { 
                                val currentReps = if (set.reps == 0 && set.weight == 0f) 10 else set.reps
                                onUpdate(exercise.copy(sets = exercise.sets.toMutableList().apply { 
                                    this[sIndex] = set.copy(reps = currentReps + 1) 
                                }))
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase Reps", modifier = Modifier.size(18.dp))
                        }
                    }

                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { 
                            if (it.isEmpty() || it.toDoubleOrNull() != null || it.endsWith(".")) {
                                weightStr = it
                                val weight = it.toFloatOrNull() ?: 0f
                                if (weight != set.weight) {
                                    val newSets = exercise.sets.toMutableList()
                                    newSets[sIndex] = set.copy(weight = weight)
                                    onUpdate(exercise.copy(sets = newSets))
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text("kg", fontSize = 10.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                }
            }
            
            TextButton(onClick = {
                val newSets = exercise.sets.toMutableList()
                newSets.add(SetInput(10, 0f)) // Default reps to 10
                onUpdate(exercise.copy(sets = newSets))
            }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Add Set")
            }
        }
    }
}
