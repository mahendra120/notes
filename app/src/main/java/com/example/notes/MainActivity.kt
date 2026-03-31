package com.example.notes

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.notes.RoomDatabase.NoteDao
import com.example.notes.RoomDatabase.NotesDatabaseInstance
import com.example.notes.RoomDatabase.Notesdata
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var sharedPref: SharedPreferences
    private lateinit var noteDao: NoteDao

    enum class SortType {
        OLD_TO_NEW,
        NEW_TO_OLD,
        A_TO_Z,
        Z_TO_A
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize SharedPreferences
        sharedPref = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)

        // Initialize database and DAO
        val db = NotesDatabaseInstance.getDatabase(this)
        noteDao = db.noteDao()

        enableEdgeToEdge()
        setContent {
            MainScreen(noteDao = noteDao)
        }
    }

    @Composable
    fun MainScreen(noteDao: NoteDao) {
        // Load saved sort type from SharedPreferences
        val savedSort = remember { loadSortType() }

        // State variables
        var sortType by remember { mutableStateOf(savedSort) }
        var textname by remember { mutableStateOf(sortType.displayName()) }
        var expanded by remember { mutableStateOf(false) }

        // Update textname when sortType changes
        LaunchedEffect(sortType) {
            textname = sortType.displayName()
        }

        // Get notes based on current sort type
        val notes by when (sortType) {
            SortType.OLD_TO_NEW -> noteDao.getOldToNew()
            SortType.NEW_TO_OLD -> noteDao.getNewToOld()
            SortType.A_TO_Z -> noteDao.getAToZ()
            SortType.Z_TO_A -> noteDao.getZToA()
        }.collectAsState(initial = emptyList())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                MyTopBar(
                    expanded = expanded,
                    onMenuClick = { expanded = !expanded },
                    onDismissMenu = { expanded = false },
                    onSortSelected = { newSortType ->
                        sortType = newSortType
                        saveSortType(newSortType)
                        expanded = false
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        val intent = Intent(this@MainActivity, Add_Update_Notes::class.java)
                        startActivity(intent)
                    },
                    containerColor = Color(255, 215, 0),
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Note")
                }
            }
        ) { paddingValues ->
            if (notes.isEmpty()) {
                EmptyNotesView()
            } else {
                NotesGridView(
                    notes = notes,
                    textname = textname,
                    onNoteClick = { note ->
                        val intent = Intent(this@MainActivity, Add_Update_Notes::class.java)
                        intent.putExtra("id", note.id)
                        intent.putExtra("title", note.title)
                        intent.putExtra("content", note.content)
                        intent.putExtra("date", note.date)
                        startActivity(intent)
                    },
                    onDeleteClick = { note ->
                        lifecycleScope.launch {
                            noteDao.deleteNote(note)
                        }
                    }
                )
            }
        }
    }

    @Composable
    fun EmptyNotesView() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Add Note",
                fontSize = 26.sp,
                color = Color.White,
                fontFamily = FontFamily.Cursive,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }

    @Composable
    fun NotesGridView(
        notes: List<Notesdata>,
        textname: String,
        onNoteClick: (Notesdata) -> Unit,
        onDeleteClick: (Notesdata) -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .padding()
                .padding(top = 100.dp)
        ) {
            Text(
                text = "Type - $textname",
                fontSize = 17.sp,
                color = Color.White,
                modifier = Modifier.padding(start = 15.dp)
            )

            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                items(notes) { note ->
                    NoteCard(
                        note = note,
                        onNoteClick = { onNoteClick(note) },
                        onDeleteClick = { onDeleteClick(note) }
                    )
                }
            }
        }
    }

    @Composable
    fun NoteCard(
        note: Notesdata,
        onNoteClick: () -> Unit,
        onDeleteClick: () -> Unit
    ) {
        Card(
            modifier = Modifier
                .padding(5.dp)
                .clickable { onNoteClick() },
            colors = CardDefaults.cardColors(
                containerColor = Color.DarkGray
            )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Date: ${note.date}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = if (note.title.length > 7) note.title.take(7) + "..." else note.title,
                            fontSize = 20.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Note",
                        tint = Color.Red,
                        modifier = Modifier.clickable { onDeleteClick() }
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note.content,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MyTopBar(
        expanded: Boolean,
        onMenuClick: () -> Unit,
        onDismissMenu: () -> Unit,
        onSortSelected: (SortType) -> Unit
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Notes",
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    modifier = Modifier.padding(start = 12.dp)
                )
            },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Black
            ),
            actions = {
                Box {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More options",
                            tint = Color.White
                        )
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = onDismissMenu,
                        containerColor = Color(50, 50, 50)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Old to New",
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            },
                            onClick = { onSortSelected(SortType.OLD_TO_NEW) }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "New to Old",
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            },
                            onClick = { onSortSelected(SortType.NEW_TO_OLD) }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "A to Z",
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            },
                            onClick = { onSortSelected(SortType.A_TO_Z) }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Z to A",
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            },
                            onClick = { onSortSelected(SortType.Z_TO_A) }
                        )
                    }
                }
            }
        )
    }

    fun SortType.displayName(): String {
        return when (this) {
            SortType.OLD_TO_NEW -> "Old to New"
            SortType.NEW_TO_OLD -> "New to Old"
            SortType.A_TO_Z -> "A to Z"
            SortType.Z_TO_A -> "Z to A"
        }
    }

    fun saveSortType(type: SortType) {
        sharedPref.edit()
            .putString("sort_type", type.name)
            .apply()
    }

    fun loadSortType(): SortType {
        val value = sharedPref.getString("sort_type", SortType.NEW_TO_OLD.name)
        return try {
            SortType.valueOf(value ?: SortType.NEW_TO_OLD.name)
        } catch (e: Exception) {
            SortType.NEW_TO_OLD
        }
    }

    override fun onResume() {
        super.onResume()
        // No need to reload data here - Flow will handle it automatically
    }
}