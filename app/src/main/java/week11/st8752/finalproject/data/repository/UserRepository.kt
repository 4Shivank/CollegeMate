//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
package week11.st8752.finalproject.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import week11.st8752.finalproject.data.model.UserProfile

class UserRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val usersCollection = firestore.collection("users")

    private val currentUserId: String
        get() = auth.currentUser?.uid
            ?: throw IllegalStateException("User not authenticated.")

    suspend fun getCurrentUserProfile(): UserProfile? {
        val doc = usersCollection.document(currentUserId).get().await()
        val profile = doc.toObject(UserProfile::class.java)
        return profile?.copy(uid = if (profile.uid.isBlank()) doc.id else profile.uid)
    }

    suspend fun createOrUpdateCurrentUserProfile(
        displayName: String? = null,
        email: String? = null
    ) {
        val uid = currentUserId
        val current = getCurrentUserProfile()

        val resolvedEmail = email ?: current?.email ?: auth.currentUser?.email.orEmpty()
        val resolvedName = displayName ?: current?.displayName ?: resolvedEmail

        val newProfile = (current ?: UserProfile(uid = uid)).copy(
            uid = uid,
            displayName = resolvedName,
            email = resolvedEmail
        )

        usersCollection.document(uid)
            .set(newProfile, SetOptions.merge())
            .await()
    }

    /**
     * Simple + safe: read all users and filter in code.
     * Avoids whereNotEqualTo() index issues.
     */
    suspend fun getAllOtherUsers(): List<UserProfile> {
        val myUid = currentUserId
        val snapshot = usersCollection.get().await()

        return snapshot.documents.mapNotNull { doc ->
            val profile = doc.toObject(UserProfile::class.java)
            profile?.copy(uid = if (profile.uid.isBlank()) doc.id else profile.uid)
        }.filter { it.uid.isNotBlank() && it.uid != myUid }
    }
}
