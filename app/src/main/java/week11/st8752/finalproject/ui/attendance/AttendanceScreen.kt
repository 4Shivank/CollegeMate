package week11.st8752.finalproject.ui.attendance
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import week11.st8752.finalproject.data.model.AttendanceRecord

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var courseName by remember { mutableStateOf("") }
    var present by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = courseName,
            onValueChange = { courseName = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Course name") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Present?")
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = present,
                onCheckedChange = { present = it }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            viewModel.addRecord(courseName, present)
            courseName = ""
            present = true
        }) {
            Text("Add Attendance")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isLoading && uiState.records.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn {
                items(uiState.records) { record ->
                    AttendanceRow(
                        record = record,
                        onDelete = { viewModel.deleteRecord(record.id) }
                    )
                }
            }
        }

        uiState.error?.let { err ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = err, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun AttendanceRow(
    record: AttendanceRecord,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = record.courseName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
                        .format(java.util.Date(record.date)),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = if (record.present) "Present" else "Absent",
                    color = if (record.present)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete record")
            }
        }
    }
}
