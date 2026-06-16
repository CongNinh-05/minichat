
// Generic async task with callbacks
class AsyncTask<T> {
    private var successCallback: ((T) -> Unit)? = null
    private var failureCallback: ((String) -> Unit)? = null

    fun onSuccess(callback: (T) -> Unit): AsyncTask<T> {
        successCallback = callback
        return this
    }

    fun onFailure(callback: (String) -> Unit): AsyncTask<T> {
        failureCallback = callback
        return this
    }

    // Simulate async execution
    fun execute(result: Result<T>) {
        when (result) {
            is Result.Success -> successCallback?.invoke(result.data)
            is Result.Failure -> failureCallback?.invoke(result.error)
        }
    }
}

// Result sealed class
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Failure(val error: String) : Result<Nothing>()
}

// Simulate Firebase User
data class FirebaseUser(
    val uid: String,
    val email: String
)

fun main() {
    // Success case
    println("=== Success Case ===")
    val userTask = AsyncTask<FirebaseUser>()
    userTask
        .onSuccess { user ->
            println("✓ User login successful")
            println("UID: ${user.uid}")
            println("Email: ${user.email}")
        }
        .onFailure { error ->
            println("✗ Error: $error")
        }

    val successResult = Result.Success(
        FirebaseUser("user_123", "alice@example.com")
    )
    userTask.execute(successResult)

    // Failure case
    println("\n=== Failure Case ===")
    val failureTask = AsyncTask<FirebaseUser>()
    failureTask
        .onSuccess { user ->
            println("✓ User login successful")
        }
        .onFailure { error ->
            println("✗ Error: $error")
        }

    val failureResult = Result.Failure("Invalid credentials")
    failureTask.execute(failureResult)
}