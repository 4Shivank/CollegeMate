package week11.st8752.finalproject.ui.timetable
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import androidx.compose.ui.window.Dialog
import java.time.DayOfWeek

// --- DAY TAB  ---

@Composable
fun DayTab(day: DayOfWeek, isSelected: Boolean, onClick: () -> Unit) {
    val buttonColor = if (isSelected) Color(0xFFC7BCEF) else Color(0xFFC7BCEF).copy(alpha = 0.5f)
    val contentColor = Color(0xFF333333) // Dark text for light button

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = buttonColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .padding(horizontal = 4.dp)
            .height(40.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 12.dp)
        ) {
            Text(
                text = day.name.take(3), // Mon, Tue, Wed, etc.
                color = contentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

// --- CLASS CARD --

@Composable
fun ClassCard(course: CourseClass) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFAEC6CF).copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.courseName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = course.professorName, fontSize = 14.sp, color = Color.DarkGray)
                Text(text = course.roomNumber, fontSize = 14.sp, color = Color.DarkGray)
            }


            Text(
                text = course.time,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = Color.Black
            )
        }
    }
}


// --- ADD CLASS DIALOG ---

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AddClassDialog(
    viewModel: TimetableViewModel,
    onDismiss: () -> Unit,
    onConfirm: (CourseClass) -> Unit
) {
    // State for the five input fields in the dialog
    var courseName by remember { mutableStateOf("") }
    var professorName by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var roomNumber by remember { mutableStateOf("") }
    var selectedDay by remember { mutableStateOf(viewModel.selectedDay) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Add New Class",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Input Fields
                OutlinedTextField(value = courseName, onValueChange = { courseName = it }, label = { Text("Course Name") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                OutlinedTextField(value = professorName, onValueChange = { professorName = it }, label = { Text("Professor Name") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g., 9 am)") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
                OutlinedTextField(value = roomNumber, onValueChange = { roomNumber = it }, label = { Text("Room Number") }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))

                Spacer(Modifier.height(16.dp))

                // Day Selection Dropdown (using a simple Row of Tabs for consistency)
                Text("Class Day:", style = MaterialTheme.typography.titleSmall)
                LazyRow(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(DayOfWeek.values()) { day ->
                        DayTab(
                            day = day,
                            isSelected = day == selectedDay,
                            onClick = { selectedDay = day }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Action Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (courseName.isNotBlank() && time.isNotBlank()) {
                                onConfirm(
                                    CourseClass(
                                        courseName = courseName.trim(),
                                        professorName = professorName.trim().ifBlank { "N/A" },
                                        roomNumber = roomNumber.trim().ifBlank { "TBD" },
                                        time = time.trim(),
                                        day = selectedDay
                                    )
                                )
                            }
                        },

                        enabled = courseName.isNotBlank() && time.isNotBlank()
                    ) {
                        Text("Add Class")
                    }
                }
            }
        }
    }
}


// --- Main Screen Composable (TimetableScreen) ---

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TimetableScreen(
    modifier: Modifier = Modifier,
    viewModel: TimetableViewModel = viewModel()
) {

    if (viewModel.isShowingAddDialog) {
        AddClassDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.hideAddDialog() },
            onConfirm = { newClass ->
                viewModel.addClass(newClass)
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add Class",
                    tint = Color.White
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F7FF))
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // --- Header Section ---
            Text(
                text = "Welcome, Harsh",
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
            )

            // --- Day Selector Tabs ---
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                items(DayOfWeek.values()) { day ->
                    DayTab(
                        day = day,
                        isSelected = day == viewModel.selectedDay,
                        onClick = { viewModel.selectDay(day) }
                    )
                }
            }

            // --- "Today's Classes" Title ---
            Text(
                text = "Today's Classes",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // --- Class List ---
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 60.dp) // Space for FAB
            ) {
                if (viewModel.classesForSelectedDay.isEmpty()) {
                    item {
                        Text(
                            text = "No classes scheduled for ${viewModel.selectedDay.name.lowercase().replaceFirstChar { it.uppercase() }}.",
                            modifier = Modifier.padding(top = 32.dp),
                            color = Color.Gray
                        )
                    }
                } else {
                    items(viewModel.classesForSelectedDay) { course ->
                        ClassCard(course = course)
                    }
                }
            }
        }
    }
}