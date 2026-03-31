package com.example.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.notes.RoomDatabase.Notesdata

@Composable
fun NotesScreen(
    notes: List<Notesdata>,
    onAddNote: (Notesdata) -> Unit,
    onDeleteNote: (Notesdata) -> Unit
) {

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        // --- Add Note Section ---
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Content") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val note = Notesdata(
                        title = title,
                        content = content,
                        date = java.time.LocalDate.now().toString()
                    )
                    onAddNote(note)
                    title = ""
                    content = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Add Note")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Notes List ---
        LazyColumn {
            items(notes) { note ->
                NoteItem(note = note, onDelete = { onDeleteNote(note) })
            }
        }
    }
}

@Composable
fun NoteItem(note: Notesdata, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { /* Optional: Open edit screen */ },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = note.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = note.content, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = note.date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Text(
                text = "Delete",
                color = Color.Red,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .clickable { onDelete() }
            )
        }
    }
}
