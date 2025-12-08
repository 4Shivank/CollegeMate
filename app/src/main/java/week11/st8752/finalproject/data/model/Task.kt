package week11.st8752.finalproject.data.model
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
data class Task(
    val id: String = "",
    val title: String = "",
    val done: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = ""
)
