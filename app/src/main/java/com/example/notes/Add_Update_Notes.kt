package com.example.notes

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ComposableInferredTarget
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.notes.RoomDatabase.NoteDao
import com.example.notes.RoomDatabase.NotesDatabase
import com.example.notes.RoomDatabase.Notesdata
import kotlinx.coroutines.launch

class Add_Update_Notes : ComponentActivity() {

    private lateinit var db: NotesDatabase
    private lateinit var noteDao: NoteDao

    var title by mutableStateOf("")
    var context by mutableStateOf("")

    private var noteId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        noteId = intent.getIntExtra("id", -1)

        title = intent.getStringExtra("title") ?: ""
        context = intent.getStringExtra("content") ?: ""

        db = Room.databaseBuilder(applicationContext, NotesDatabase::class.java, "notes_db").build()
        noteDao = db.noteDao()

        enableEdgeToEdge()
        setContent {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = { Topbar() }) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .padding(innerPadding)

                ) {
                    Addnotes()
                }
            }
        }
    }

    @Composable
    fun Addnotes() {

        Box(
            modifier = Modifier
                .background(Color.Black)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column {
                OutlinedTextField(
                    textStyle = TextStyle(
                        fontSize = 22.sp,
                        color = Color.White
                    ),
                    onValueChange = { title = it },
                    value = title,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Heading", fontSize = 22.sp, color = Color(128, 128, 128)
                        )
                    }, colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,   // instead of border
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = Color.White,
                        cursorColor = Color.White
                    )
                )

                OutlinedTextField(
                    onValueChange = { context = it }, value = context,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,   // instead of border
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = Color.White,
                        cursorColor = Color.White
                    )
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun Topbar() {

        TopAppBar(
            title = {},
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black
            ),
            actions = {
                IconButton(
                    onClick = {
                        if (title.isNotEmpty() && context.isNotEmpty()) {
                            lifecycleScope.launch {
                                if (noteId != -1) {
                                    val updatedNote = Notesdata(
                                        id = noteId,
                                        title = title,
                                        content = context,
                                        date = java.time.LocalDate.now().toString()
                                    )
                                    noteDao.updateNote(updatedNote)
                                } else {
                                    noteDao.insertNote(
                                        Notesdata(
                                            title = title,
                                            content = context,
                                            date = java.time.LocalDate.now().toString()
                                        )
                                    )
                                }
                                val intent = Intent(this@Add_Update_Notes, MainActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                        } else {
                            if (title.isEmpty()) Toast.makeText(
                                this@Add_Update_Notes,
                                "Add Heading",
                                Toast.LENGTH_SHORT
                            ).show() else Toast.makeText(
                                this@Add_Update_Notes,
                                "Add note",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            },
            navigationIcon = {
                Icon(
                    Icons.Default.Clear,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .clickable { finish() }
                        .padding(start = 13.dp)
                )
            }
        )
    }
}







