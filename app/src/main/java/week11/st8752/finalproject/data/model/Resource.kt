package week11.st8752.finalproject.data.model
//Shivank Panchhi: 991676387
// Akshaj Rana: 991676952
sealed class Resource<out T> {
    object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : Resource<Nothing>()
}
