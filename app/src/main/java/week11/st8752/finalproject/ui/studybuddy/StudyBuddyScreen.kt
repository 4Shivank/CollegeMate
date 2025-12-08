///Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
package week11.st8752.finalproject.ui.studybuddy

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import week11.st8752.finalproject.data.model.StudyRequest
import week11.st8752.finalproject.data.model.UserProfile


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyBuddyScreen(
    modifier: Modifier = Modifier,
    vm: StudyBuddyViewModel = viewModel()
) {
    val otherUsers by vm.otherUsers.collectAsState()
    val incoming by vm.incomingRequests.collectAsState()
    val outgoing by vm.outgoingRequests.collectAsState()

    val context = LocalContext.current

    var dialogUser by remember { mutableStateOf<UserProfile?>(null) }
    var dialogMessage by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Study Buddy • Maps & Location") },
                actions = {
                    TextButton(onClick = { vm.updateMyLastLocationOnce(context) }) {
                        Text("Update Location")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // ---------- OTHER USERS + LOCATIONS ----------
            Text("Other users count: ${otherUsers.size}")

            Text(

                text = "Students & Last Locations",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            if (otherUsers.isEmpty()) {
                Text("No other users available yet.")
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .fillMaxWidth()
                ) {
                    items(otherUsers) { user ->
                        UserLocationCard(
                            user = user,
                            onRequestClick = {
                                dialogUser = user
                                dialogMessage = "Hey, want to study together?"
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ---------- INCOMING REQUESTS ----------
            Text(
                text = "Incoming Requests",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))

            if (incoming.isEmpty()) {
                Text("No incoming requests.")
            } else {
                IncomingRequestList(
                    requests = incoming,
                    onAccept = { vm.acceptStudyRequest(it) },
                    onReject = { vm.rejectStudyRequest(it) }
                )
            }

            Spacer(Modifier.height(12.dp))

            // ---------- OUTGOING REQUESTS ----------
            Text(
                text = "My Requests",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))

            if (outgoing.isEmpty()) {
                Text("You have not sent any requests yet.")
            } else {
                OutgoingRequestList(outgoing)
            }
        }

        // ---------- DIALOG FOR SENDING REQUEST ----------
        dialogUser?.let { targetUser ->
            SendRequestDialog(
                user = targetUser,
                message = dialogMessage,
                onMessageChange = { dialogMessage = it },
                onCancel = { dialogUser = null },
                onSend = { msg ->
                    vm.sendStudyRequest(targetUser.uid, msg)
                    dialogUser = null
                }
            )
        }
    }
}

// ======================= UI COMPONENTS =======================

@Composable
private fun UserLocationCard(
    user: UserProfile,
    onRequestClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                val name = when {
                    user.displayName.isNotBlank() -> user.displayName
                    user.email.isNotBlank() -> user.email
                    else -> "Unknown user"
                }

                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )

                val loc = user.location
                if (loc != null) {
                    Text(
                        text = "Lat: %.4f, Lng: %.4f".format(loc.latitude, loc.longitude),
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        text = "Location not shared yet",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Button(onClick = onRequestClick) {
                Text("Request")
            }
        }
    }
}

@Composable
private fun IncomingRequestList(
    requests: List<StudyRequest>,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit
) {
    Column {
        requests.forEach { request ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("From: ${request.fromUserId}")
                        Text("Message: ${request.message}")
                        Text("Status: ${request.status}")
                    }
                    Row {
                        TextButton(onClick = { onAccept(request.id) }) {
                            Text("Accept")
                        }
                        TextButton(onClick = { onReject(request.id) }) {
                            Text("Reject")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutgoingRequestList(
    requests: List<StudyRequest>
) {
    Column {
        requests.forEach { request ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                Column(Modifier.padding(8.dp)) {
                    Text("To: ${request.toUserId}")
                    Text("Message: ${request.message}")
                    Text("Status: ${request.status}")
                }
            }
        }
    }
}

// ---------- Dialog composable with NON-NULL user ----------

@Composable
private fun SendRequestDialog(
    user: UserProfile,
    message: String,
    onMessageChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSend: (String) -> Unit
) {
    val displayName = when {
        user.displayName.isNotBlank() -> user.displayName
        user.email.isNotBlank() -> user.email
        else -> "Unknown user"
    }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Send Study Request") },
        text = {
            Column {
                Text("To: $displayName")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = onMessageChange,
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSend(message) }) {
                Text("Send")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel")
            }
        }
    )
}
