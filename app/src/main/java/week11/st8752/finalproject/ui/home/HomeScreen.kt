package week11.st8752.finalproject.ui.home
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import week11.st8752.finalproject.data.model.AttendanceRecord
import week11.st8752.finalproject.data.model.Note
import week11.st8752.finalproject.data.model.Task
import week11.st8752.finalproject.ui.attendance.AttendanceViewModel
import week11.st8752.finalproject.ui.notes.NotesViewModel
import week11.st8752.finalproject.ui.tasks.TasksViewModel

@Composable
fun HomeScreen() {
    // ViewModels for the 3 features we preview
    val tasksViewModel: TasksViewModel = viewModel()
    val notesViewModel: NotesViewModel = viewModel()
    val attendanceViewModel: AttendanceViewModel = viewModel()

    val tasksState by tasksViewModel.uiState.collectAsState()
    val notesState by notesViewModel.uiState.collectAsState()
    val attendanceState by attendanceViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Today at a glance",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.padding(top = 8.dp))

        // ---- Timetable ---
        SectionCard(title = "Timetable") {
            Text(
                text = "Open the Timetable tab below to view your full class schedule.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.padding(top = 8.dp))

        // ---- Attendance ----
        SectionCard(title = "Recent Attendance") {
            if (attendanceState.records.isEmpty()) {
                Text("No attendance records yet.")
            } else {
                attendanceState.records
                    .take(3)
                    .forEach { record ->
                        AttendanceItem(record)
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                    }
            }
        }

        Spacer(modifier = Modifier.padding(top = 8.dp))

        // ---- Tasks ----
        SectionCard(title = "Tasks") {
            if (tasksState.tasks.isEmpty()) {
                Text("No tasks added.")
            } else {
                tasksState.tasks
                    .take(3)
                    .forEach { task ->
                        TaskItem(task)
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                    }
            }
        }

        Spacer(modifier = Modifier.padding(top = 8.dp))

        // ---- Notes ----
        SectionCard(title = "Notes") {
            if (notesState.notes.isEmpty()) {
                Text("No notes yet.")
            } else {
                notesState.notes
                    .take(3)
                    .forEach { note ->
                        NoteItem(note)
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                    }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            content()
        }
    }
}

// --- Read-only item UIs ----

@Composable
private fun AttendanceItem(record: AttendanceRecord) {
    Text(
        text = record.courseName,
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = if (record.present) "Present" else "Absent",
        style = MaterialTheme.typography.bodySmall,
        color = if (record.present)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.error
    )
}

@Composable
private fun TaskItem(task: Task) {
    Text(
        text = task.title,
        style = MaterialTheme.typography.bodyLarge
    )
    Text(
        text = if (task.done) "Completed" else "Pending",
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun NoteItem(note: Note) {
    Text(
        text = note.title,
        style = MaterialTheme.typography.bodyLarge
    )
    if (note.content.isNotBlank()) {
        Text(
            text = note.content,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2
        )
    }
}
