package com.example.todoapp.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.todoapp.domain.model.Category
import com.example.todoapp.domain.model.Priority
import com.example.todoapp.vm.TaskViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AddEditTaskScreen(
    vm: TaskViewModel,
    taskId: String? = null,
    onDone: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Category.OTHER) }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var dueDate by remember { mutableStateOf<Long?>(null) }

    val isEdit = taskId != null
    val snackbarHostState = remember { SnackbarHostState() }

    // Carico dati se edit (usa runCatching per sicurezza)
    LaunchedEffect(key1 = taskId) {
        if (!isEdit) return@LaunchedEffect
        val id = taskId ?: return@LaunchedEffect
        val t = runCatching { vm.getById(id) }.getOrNull()
        t?.let {
            title = it.title
            desc = it.description.orEmpty()
            // Category/Priority come stringhe nell'entità, conversione sicura
            category = runCatching { Category.valueOf(it.category) }.getOrDefault(Category.OTHER)
            priority = runCatching { Priority.valueOf(it.priority) }.getOrDefault(Priority.MEDIUM)
            dueDate = it.dueDate
        }
    }

    // Date formatter
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (isEdit) "Modifica Task" else "Nuovo Task") })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Titolo
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Titolo") },
                modifier = Modifier.fillMaxWidth()
            )

            // Descrizione
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Descrizione") },
                modifier = Modifier.fillMaxWidth()
            )

            // Categoria (chip-like)
            Text("Categoria:")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Category.entries.forEach { c ->
                    val selected = category == c
                    OutlinedButton(
                        onClick = { category = c },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            backgroundColor = if (selected) MaterialTheme.colors.primary.copy(alpha = 0.12f) else MaterialTheme.colors.surface
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                    ) {
                        Text(text = c.name)
                    }
                }
            }

            // Priorità (chip-like)
            Text("Priorità:")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Priority.entries.forEach { p ->
                    val selected = priority == p
                    OutlinedButton(
                        onClick = { priority = p },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            backgroundColor = if (selected) MaterialTheme.colors.primary.copy(alpha = 0.12f) else MaterialTheme.colors.surface
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                    ) {
                        Text(text = p.name)
                    }
                }
            }

            // DatePicker: usa DatePickerDialog nativo
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = {
                        // inizializza calendario con dueDate oppure ora
                        val cal = Calendar.getInstance()
                        dueDate?.let { cal.timeInMillis = it }

                        val year = cal.get(Calendar.YEAR)
                        val month = cal.get(Calendar.MONTH)
                        val day = cal.get(Calendar.DAY_OF_MONTH)

                        val dialog = DatePickerDialog(context, { _, y, m, d ->
                            val c = Calendar.getInstance().apply { set(y, m, d, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
                            dueDate = c.timeInMillis
                        }, year, month, day)
                        dialog.show()
                    }
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = "Seleziona data")
                    Spacer(Modifier.width(8.dp))
                    Text("Seleziona scadenza")
                }

                dueDate?.let { d ->
                    val expired = d < System.currentTimeMillis()
                    Text(
                        text = dateFormat.format(Date(d)) + if (expired) "  ⛔ SCADUTO" else "",
                        color = if (expired) MaterialTheme.colors.error else MaterialTheme.colors.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Pulsante Salva/Crea
            Button(
                onClick = {
                    scope.launch {
                        if (title.isBlank()) {
                            snackbarHostState.showSnackbar("⚠ Inserisci un titolo!")
                            return@launch
                        }

                        if (isEdit) {
                            val id = taskId ?: return@launch
                            val t = vm.getById(id)
                            t?.let {
                                vm.updateTask(
                                    it.copy(
                                        title = title.trim(),
                                        description = desc.ifBlank { null },
                                        category = category.name,
                                        priority = priority.name,
                                        dueDate = dueDate
                                    )
                                )
                            }
                        } else {
                            vm.addTask(
                                title.trim(),
                                desc.ifBlank { null },
                                category.name,
                                priority.name,
                                dueDate
                            )
                        }
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEdit) "Salva" else "Crea")
            }
        }
    }
}
