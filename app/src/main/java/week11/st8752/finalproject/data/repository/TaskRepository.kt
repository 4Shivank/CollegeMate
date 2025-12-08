package week11.st8752.finalproject.data.repository
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import week11.st8752.finalproject.data.model.Task

class TaskRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val tasksCollection
        get() = firestore.collection("tasks")

    // REAL-TIME LISTEN
    fun getTasks(): Flow<List<Task>> = callbackFlow {
        val query = tasksCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("TaskRepository", "Listen failed", error)
                close(error)
                return@addSnapshotListener
            }

            val tasks = snapshot?.documents?.map { doc ->
                Task(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    done = doc.getBoolean("done") ?: false,
                    timestamp = doc.getLong("timestamp") ?: 0L,
                    userId = doc.getString("userId") ?: ""
                )
            } ?: emptyList()

            trySend(tasks)
        }

        awaitClose { registration.remove() }
    }

    // ADD
    suspend fun addTask(title: String, userId: String = "") {
        val task = Task(
            title = title,
            done = false,
            userId = userId
        )
        tasksCollection.add(task).await()
        Log.d("TaskRepository", "Task added: $title")
    }

    // DELETE
    suspend fun deleteTask(taskId: String) {
        tasksCollection.document(taskId).delete().await()
        Log.d("TaskRepository", "Task deleted: $taskId")
    }

    // TOGGLE DONE
    suspend fun toggleDone(task: Task) {
        tasksCollection.document(task.id)
            .update("done", !task.done)
            .await()
        Log.d("TaskRepository", "Task toggled: ${task.id}")
    }
}
