package nil.eval.risk.domain.interfaces

interface AuthRepository {
    fun registerUser(email: String, password: String)
    fun loginUser(email: String, password: String)
    fun logout(): Boolean
    fun isEmailVerified(): Boolean
}