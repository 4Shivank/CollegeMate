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
import week11.st8752.finalproject.data.model.Note

class NotesRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val notesCollection
        get() = firestore.collection("notes")

    fun getNotes(): Flow<List<Note>> = callbackFlow {
        val query = notesCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("NotesRepository", "Listen failed", error)
                close(error)
                return@addSnapshotListener
            }

            val notes = snapshot?.documents?.map { doc ->
                Note(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    content = doc.getString("content") ?: "",
                    timestamp = doc.getLong("timestamp") ?: 0L
                )
            } ?: emptyList()

            trySend(notes)
        }

        awaitClose { registration.remove() }
    }

    suspend fun addNote(title: String, content: String) {
        val note = Note(
            title = title,
            content = content
        )
        notesCollection.add(note).await()
        Log.d("NotesRepository", "Note added: $title")
    }

    suspend fun deleteNote(noteId: String) {
        notesCollection.document(noteId).delete().await()
        Log.d("NotesRepository", "Note deleted: $noteId")
    }
}
