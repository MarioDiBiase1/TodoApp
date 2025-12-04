package com.example.todoapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment

@Composable
fun FilterBar(onCompletedFilter: (Boolean?) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { onCompletedFilter(null) }) { Text("Tutti") }
            Button(onClick = { onCompletedFilter(false) }) { Text("Da fare") }
            Button(onClick = { onCompletedFilter(true) }) { Text("Completati") }
        }
    }
}
