package nil.eval.risk.domain.interfaces

import nil.eval.risk.AppError

interface AuthRepository {
    suspend fun registerUser(email: String, password: String): AppError
    suspend fun loginUser(email: String, password: String): AppError
    suspend fun recoverPassword(email: String): AppError
    fun logout(): AppError
    fun isLoggedIn(): Boolean
}