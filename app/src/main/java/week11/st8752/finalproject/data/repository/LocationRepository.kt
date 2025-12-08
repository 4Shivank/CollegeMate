//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
package week11.st8752.finalproject.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import week11.st8752.finalproject.data.model.LocationData
import week11.st8752.finalproject.data.model.UserProfile

class LocationRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    private val currentUserId: String
        get() = auth.currentUser?.uid
            ?: throw IllegalStateException("User not authenticated")

    private val usersCollection
        get() = firestore.collection("users")

    /**
     * Ensure the current user's document exists in /users.
     * Called when StudyBuddy screen starts.
     */
    suspend fun ensureMyUserDocExists() {
        val uid = currentUserId
        val docSnap = usersCollection.document(uid).get().await()
        if (!docSnap.exists()) {
            val email = auth.currentUser?.email ?: ""
            val displayName = auth.currentUser?.displayName ?: email

            val user = mapOf(
                "uid" to uid,
                "email" to email,
                "displayName" to displayName
            )
            usersCollection.document(uid)
                .set(user, SetOptions.merge())
                .await()
        }
    }

    /**
     * Observe ALL user profiles, then filter in code to exclude the current user.
     */
    fun observeOtherUsers(): Flow<List<UserProfile>> = callbackFlow {
        val registration = usersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            val myUid = auth.currentUser?.uid
            val list = snapshot?.documents
                ?.mapNotNull { doc ->
                    // Use the built-in toObject(Class<T>) – no KTX extension needed
                    val profile = doc.toObject(UserProfile::class.java)
                    profile?.copy(
                        uid = if (profile.uid.isBlank()) doc.id else profile.uid
                    )
                }
                // Exclude myself
                ?.filter { it.uid.isNotBlank() && it.uid != myUid }
                ?: emptyList()

            trySend(list)
        }

        awaitClose { registration.remove() }
    }

    /**
     * Update my location (lat/lng + timestamp) and merge into my user doc.
     */
    suspend fun updateMyLocation(location: LocationData) {
        val uid = currentUserId
        val email = auth.currentUser?.email ?: ""
        val displayName = auth.currentUser?.displayName ?: email

        val data = mapOf(
            "uid" to uid,
            "email" to email,
            "displayName" to displayName,
            "location" to mapOf(
                "latitude" to location.latitude,
                "longitude" to location.longitude,
                "lastUpdated" to location.lastUpdated
            )
        )

        usersCollection.document(uid)
            .set(data, SetOptions.merge())
            .await()
    }
}
