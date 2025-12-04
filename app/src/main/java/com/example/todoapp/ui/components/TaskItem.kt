package com.example.todoapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.local.entity.TaskEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TaskItem(
    task: TaskEntity,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val expired = task.dueDate?.let { it < System.currentTimeMillis() } ?: false

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .padding(4.dp),
        elevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Titolo
            Text(text = task.title, style = MaterialTheme.typography.h6)

            // Descrizione
            task.description?.let {
                Text(text = it, style = MaterialTheme.typography.body2)
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Categoria e Priorità
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Categoria: ${task.category}", style = MaterialTheme.typography.caption)
                Text("Priorità: ${task.priority}", style = MaterialTheme.typography.caption)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Data di creazione
            Text(
                "Creato il: ${dateFormat.format(Date(task.createdAt))}",
                style = MaterialTheme.typography.caption
            )

            // Data di scadenza
            task.dueDate?.let {
                Text(
                    "Scadenza: ${dateFormat.format(Date(it))}" + if (expired) " ⛔ SCADUTO" else "",
                    color = if (expired) MaterialTheme.colors.error else MaterialTheme.colors.onSurface,
                    style = MaterialTheme.typography.caption
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Checkbox e pulsanti
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = task.isDone, onCheckedChange = { onToggle() })
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDelete) { Text("Elimina") }
            }
        }
    }
}
