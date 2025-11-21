package com.example.todoapp.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.todoapp.data.ReminderType
import com.example.todoapp.data.Task
import com.example.todoapp.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class DeadlineType {
    DueDate,
    Reminder
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    navController: NavController,
    viewModel: MainViewModel,
    taskId: Long,
    collectionId: Long = -1L
) {
    val tasks by viewModel.allTasks.collectAsState()
    val task = tasks.find { it.id == taskId }
    val context = LocalContext.current

    var title by remember { mutableStateOf(task?.title ?: "") }
    var summary by remember { mutableStateOf(task?.summary ?: "") }
    var dueDate by remember { mutableStateOf(task?.dueDate) }
    var reminderType by remember { mutableStateOf(task?.reminderType) }
    var reminderValue by remember { mutableStateOf(task?.reminderValue) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    var deadlineType by remember { 
        mutableStateOf(
            when {
                task?.dueDate != null -> DeadlineType.DueDate
                task?.reminderType != null -> DeadlineType.Reminder
                else -> null
            }
        )
    }

    if (showDeleteConfirmation && task != null) {
        DeleteTaskConfirmationDialog(
            task = task,
            onDismiss = { showDeleteConfirmation = false },
            onConfirm = {
                viewModel.deleteTask(task)
                navController.popBackStack()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (taskId == -1L) "New Task" else "Edit Task") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (taskId != -1L) {
                        IconButton(onClick = { showDeleteConfirmation = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Task")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (taskId == -1L) {
                    viewModel.addTask(title, summary, dueDate, reminderType, reminderValue, if (collectionId != -1L) collectionId else null)
                } else {
                    task?.let {
                        viewModel.updateTask(it.copy(title = title, summary = summary, dueDate = dueDate, reminderType = reminderType, reminderValue = reminderValue))
                    }
                }
                navController.popBackStack()
            }) {
                Icon(Icons.Default.Save, contentDescription = "Save Task")
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Summary") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            DeadlineSelector( 
                deadlineType = deadlineType, 
                onTypeSelected = {
                    deadlineType = it
                    if (it == DeadlineType.DueDate) {
                        reminderType = null
                        reminderValue = null
                    } else {
                        dueDate = null
                    }
                },
                onClear = {
                    deadlineType = null
                    dueDate = null
                    reminderType = null
                    reminderValue = null
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (deadlineType == DeadlineType.DueDate) {
                 Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dueDate?.let { "Due: ${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(it))}" } ?: "Set due date",
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        val calendar = Calendar.getInstance()
                        dueDate?.let { calendar.timeInMillis = it }
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        dueDate = Calendar.getInstance().apply {
                                            set(year, month, dayOfMonth, hourOfDay, minute)
                                        }.timeInMillis
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    false
                                ).show()
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }) {
                        Text("Select Date")
                    }
                }
            } else if (deadlineType == DeadlineType.Reminder) {
                ReminderOptions(reminderType, reminderValue, onReminderChanged = { type, value ->
                    reminderType = type
                    reminderValue = value
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineSelector(deadlineType: DeadlineType?, onTypeSelected: (DeadlineType) -> Unit, onClear: () -> Unit) {
    Column {
        Text("Reminder", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth()) {
            SingleChoiceSegmentedButtonRow {
                SegmentedButton(
                    shape = RoundedCornerShape(topStart = 50f, bottomStart = 50f),
                    selected = deadlineType == DeadlineType.DueDate, 
                    onClick = { onTypeSelected(DeadlineType.DueDate) }
                ) {
                    Text("Due Date")
                }
                SegmentedButton(
                    shape = RoundedCornerShape(topEnd = 50f, bottomEnd = 50f),
                    selected = deadlineType == DeadlineType.Reminder, 
                    onClick = { onTypeSelected(DeadlineType.Reminder) }
                ) {
                    Text("Interval")
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (deadlineType != null) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear selection")
                }
            }
        }
    }
}

@Composable
fun ReminderOptions(
    reminderType: ReminderType?,
    reminderValue: Int?,
    onReminderChanged: (ReminderType?, Int?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Repeat", modifier = Modifier.weight(1f))
            Box {
                Button(onClick = { expanded = true }) {
                    Text(reminderType?.name ?: "Select Type")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    ReminderType.values().forEach { type ->
                        DropdownMenuItem(text = { Text(type.name) }, onClick = {
                            onReminderChanged(type, null)
                            expanded = false
                        })
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (reminderType) {
            ReminderType.DAILY -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Time", modifier = Modifier.weight(1f))
                    Button(onClick = {
                        val calendar = Calendar.getInstance()
                        reminderValue?.let { calendar.set(Calendar.HOUR_OF_DAY, it) }
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, _ -> onReminderChanged(reminderType, hourOfDay) },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            0,
                            true
                        ).show()
                    }) {
                        Text(reminderValue?.let { "At $it:00" } ?: "Select Time")
                    }
                }
            }
            ReminderType.WEEKLY -> {
                val days = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
                var dayExpanded by remember { mutableStateOf(false) }
                 Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Day", modifier = Modifier.weight(1f))
                    Box {
                        Button(onClick = { dayExpanded = true }) {
                            Text(reminderValue?.let { "On ${days[it - 1]}" } ?: "Select Day")
                        }
                        DropdownMenu(expanded = dayExpanded, onDismissRequest = { dayExpanded = false }) {
                            days.forEachIndexed { index, day ->
                                DropdownMenuItem(text = { Text(day) }, onClick = {
                                    onReminderChanged(reminderType, index + 1) // Calendar.DAY_OF_WEEK is 1-7
                                    dayExpanded = false
                                })
                            }
                        }
                    }
                }
            }
            ReminderType.MONTHLY -> {
                var dayOfMonthExpanded by remember { mutableStateOf(false) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                     Text("Day of month", modifier = Modifier.weight(1f))
                    Box {
                        Button(onClick = { dayOfMonthExpanded = true }) {
                            Text(reminderValue?.let { "On day $it" } ?: "Select Day")
                        }
                        DropdownMenu(expanded = dayOfMonthExpanded, onDismissRequest = { dayOfMonthExpanded = false }) {
                            (1..31).forEach { day ->
                                DropdownMenuItem(text = { Text(day.toString()) }, onClick = {
                                    onReminderChanged(reminderType, day)
                                    dayOfMonthExpanded = false
                                })
                            }
                        }
                    }
                }
            }
            null -> {
                Text("Select a reminder type to see more options.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun DeleteTaskConfirmationDialog(
    task: Task,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Task") },
        text = { Text("Are you sure you want to delete the task '${task.title}'?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
