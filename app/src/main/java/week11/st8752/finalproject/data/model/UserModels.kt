package week11.st8752.finalproject.data.model
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
data class LocationData(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
)

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val location: LocationData? = null
)
