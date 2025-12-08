package week11.st8752.finalproject.data.model

data class StudyRequest(
    val id: String = "",
    val fromUserId: String = "",
    val toUserId: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
