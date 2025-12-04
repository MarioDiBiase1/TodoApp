package com.example.todoapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Sort
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.local.entity.TaskEntity
import com.example.todoapp.ui.components.TaskItem
import com.example.todoapp.vm.SortType
import com.example.todoapp.vm.TaskViewModel
import kotlinx.coroutines.launch

@Composable
fun TaskListScreen(
    vm: TaskViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToEdit: (String) -> Unit
) {
    val tasks by vm.filtered.collectAsState(initial = emptyList())
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ToDo Potenziata") },
                actions = {
                    IconButton(onClick = {
                        val newSort = when (vm.sortType.value) {
                            SortType.CREATED_AT -> SortType.PRIORITY
                            SortType.PRIORITY -> SortType.DUE_DATE
                            SortType.DUE_DATE -> SortType.CREATED_AT
                        }
                        vm.setSort(newSort)
                    }) {
                        Icon(Icons.Default.Sort, contentDescription = "Ordina")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Nessun task")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onToggle = { vm.toggleDone(task) },
                        onEdit = { onNavigateToEdit(task.id) },
                        onDelete = {
                            scope.launch {
                                vm.deleteTask(task)
                                snackbarHostState.showSnackbar("Task eliminato")
                            }
                        }
                    )
                }
            }
        }
    }
}
