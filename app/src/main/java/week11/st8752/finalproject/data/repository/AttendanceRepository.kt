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
import week11.st8752.finalproject.data.model.AttendanceRecord

class AttendanceRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val attendanceCollection
        get() = firestore.collection("attendance")

    fun getAttendance(): Flow<List<AttendanceRecord>> = callbackFlow {
        val query = attendanceCollection
            .orderBy("date", Query.Direction.DESCENDING)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("AttendanceRepository", "Listen failed", error)
                close(error)
                return@addSnapshotListener
            }

            val records = snapshot?.documents?.map { doc ->
                AttendanceRecord(
                    id = doc.id,
                    courseName = doc.getString("courseName") ?: "",
                    date = doc.getLong("date") ?: 0L,
                    present = doc.getBoolean("present") ?: true
                )
            } ?: emptyList()

            trySend(records)
        }

        awaitClose { registration.remove() }
    }

    suspend fun addRecord(courseName: String, present: Boolean) {
        val record = AttendanceRecord(
            courseName = courseName,
            present = present
        )
        attendanceCollection.add(record).await()
        Log.d("AttendanceRepository", "Attendance added: $courseName")
    }

    suspend fun deleteRecord(id: String) {
        attendanceCollection.document(id).delete().await()
        Log.d("AttendanceRepository", "Attendance deleted: $id")
    }
}
