package week11.st8752.finalproject.data.model
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
data class AttendanceRecord(
    val id: String = "",
    val courseName: String = "",
    val date: Long = System.currentTimeMillis(),
    val present: Boolean = true
)
