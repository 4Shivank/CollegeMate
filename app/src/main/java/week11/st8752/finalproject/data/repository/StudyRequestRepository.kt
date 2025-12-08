package week11.st8752.finalproject.data.repository
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import week11.st8752.finalproject.data.model.StudyRequest

class StudyRequestRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val requestsCollection = firestore.collection("study_requests")

    private val currentUserId: String
        get() = auth.currentUser?.uid
            ?: throw IllegalStateException("User not authenticated.")

    suspend fun sendRequest(toUserId: String, message: String) {
        val request = StudyRequest(
            fromUserId = currentUserId,
            toUserId = toUserId,
            message = message,
            status = "PENDING"
        )
        requestsCollection.add(request).await()
    }

    fun observeIncomingRequests(): Flow<List<StudyRequest>> = callbackFlow {
        val registration = requestsCollection
            .whereEqualTo("toUserId", currentUserId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val list = snap?.documents?.mapNotNull { doc ->
                    val req = doc.toObject(StudyRequest::class.java)
                    req?.copy(id = doc.id)
                } ?: emptyList()

                trySend(list)
            }

        awaitClose { registration.remove() }
    }

    fun observeOutgoingRequests(): Flow<List<StudyRequest>> = callbackFlow {
        val registration = requestsCollection
            .whereEqualTo("fromUserId", currentUserId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val list = snap?.documents?.mapNotNull { doc ->
                    val req = doc.toObject(StudyRequest::class.java)
                    req?.copy(id = doc.id)
                } ?: emptyList()

                trySend(list)
            }

        awaitClose { registration.remove() }
    }

    suspend fun acceptRequest(requestId: String) {
        requestsCollection.document(requestId)
            .update("status", "ACCEPTED")
            .await()
    }

    suspend fun rejectRequest(requestId: String) {
        requestsCollection.document(requestId)
            .update("status", "REJECTED")
            .await()
    }
}
