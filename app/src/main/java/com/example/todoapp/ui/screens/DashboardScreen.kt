package com.example.todoapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.todoapp.data.Collection
import com.example.todoapp.data.Task
import com.example.todoapp.data.TaskStatus
import com.example.todoapp.ui.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    val tasks by viewModel.allTasks.collectAsState()
    val collections by viewModel.allCollections.collectAsState()
    val selectedCollectionId by viewModel.selectedCollectionId.collectAsState()
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showNewCollectionDialog by remember { mutableStateOf(false) }
    var showRenameCollectionDialog by remember { mutableStateOf<Collection?>(null) }
    var showDeleteCollectionDialog by remember { mutableStateOf<Collection?>(null) }
    var showMenu by remember { mutableStateOf(false) }

    if (showNewCollectionDialog) {
        NewCollectionDialog(
            onDismiss = { showNewCollectionDialog = false },
            onSave = { name, color ->
                viewModel.addCollection(name, color)
                showNewCollectionDialog = false
            }
        )
    }

    showRenameCollectionDialog?.let {
        RenameCollectionDialog(
            collection = it,
            onDismiss = { showRenameCollectionDialog = null },
            onSave = { newName ->
                viewModel.updateCollection(it.copy(name = newName))
                showRenameCollectionDialog = null
            }
        )
    }

    showDeleteCollectionDialog?.let { collection ->
        DeleteCollectionConfirmationDialog(
            collection = collection,
            onDismiss = { showDeleteCollectionDialog = null },
            onConfirm = {
                viewModel.deleteCollection(collection)
                showDeleteCollectionDialog = null
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Inbox, contentDescription = "Tasks") },
                    label = { Text("Tasks") },
                    selected = selectedCollectionId == null,
                    onClick = {
                        viewModel.selectCollection(null)
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                collections.forEach { collection ->
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Folder, contentDescription = collection.name) },
                        label = { Text(collection.name) },
                        selected = selectedCollectionId == collection.id,
                        onClick = {
                            viewModel.selectCollection(collection.id)
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        badge = {
                            Row {
                                IconButton(onClick = { showRenameCollectionDialog = collection }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Rename collection")
                                }
                                IconButton(onClick = { showDeleteCollectionDialog = collection }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete collection")
                                }
                            }
                        }
                    )
                }
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Add, contentDescription = "New Collection") },
                    label = { Text("New Collection") },
                    selected = false,
                    onClick = {
                        showNewCollectionDialog = true
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = false,
                    onClick = {
                        navController.navigate("settings")
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.ArrowBack, contentDescription = "Close") },
                    label = { Text("Close") },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) { 
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("TaskMan") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    actions = {
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Export Data") },
                                onClick = {
                                    showMenu = false
                                    val file = java.io.File(context.getExternalFilesDir(null), "todo_backup.json")
                                    viewModel.exportData(file)
                                    android.widget.Toast.makeText(context, "Exported to ${file.absolutePath}", android.widget.Toast.LENGTH_LONG).show()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Import Data") },
                                onClick = {
                                    showMenu = false
                                    val file = java.io.File(context.getExternalFilesDir(null), "todo_backup.json")
                                    if (file.exists()) {
                                        viewModel.importData(file)
                                        android.widget.Toast.makeText(context, "Imported data", android.widget.Toast.LENGTH_SHORT).show()
                                    } else {
                                        android.widget.Toast.makeText(context, "Backup file not found", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    val route = "task_detail/-1" + (selectedCollectionId?.let { "?collectionId=$it" } ?: "")
                    navController.navigate(route)
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Task")
                }
            }
        ) { innerPadding ->
            val filteredTasks = tasks.filter { it.collectionId == selectedCollectionId }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                val title = collections.find { it.id == selectedCollectionId }?.name ?: "Tasks"
                Text(
                    title,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (filteredTasks.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SentimentVerySatisfied,
                            contentDescription = "All tasks done!",
                            modifier = Modifier.size(128.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "All clear! Nothing to see here.",
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(filteredTasks) { task ->
                            TaskItem(
                                task = task,
                                onTaskClick = { navController.navigate("task_detail/${task.id}") },
                                onStatusChange = {
                                    viewModel.updateTask(task.copy(status = it))
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteCollectionConfirmationDialog(
    collection: Collection,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Collection") },
        text = { Text("Are you sure you want to delete the collection '${collection.name}'? This will also delete all tasks within it.") },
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

@Composable
fun TaskItem(
    task: Task,
    onTaskClick: () -> Unit,
    onStatusChange: (TaskStatus) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTaskClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                val newStatus = if (task.status == TaskStatus.DONE) TaskStatus.TODO else TaskStatus.DONE
                onStatusChange(newStatus)
            }) {
                Icon(
                    imageVector = if (task.status == TaskStatus.DONE) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Status",
                    tint = if (task.status == TaskStatus.DONE) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.status == TaskStatus.DONE) TextDecoration.LineThrough else null
                )
                if (task.summary.isNotEmpty()) {
                    Text(
                        text = task.summary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2
                    )
                }
                if (task.dueDate != null) {
                    Text(
                        text = "Due: ${SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(task.dueDate))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            task.imageUri?.let {
                Spacer(modifier = Modifier.width(16.dp))
                Image(
                    painter = rememberAsyncImagePainter(it),
                    contentDescription = "Task image",
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}
