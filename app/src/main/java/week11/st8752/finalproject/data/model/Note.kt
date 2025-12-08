package week11.st8752.finalproject.data.model
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
