package nil.eval.risk.domain.interfaces

import nil.eval.risk.AppError
import nil.eval.risk.domain.model.UserConfig

interface UserRepository {
    suspend fun getUserConfig(): UserConfig?
    suspend fun saveMode(mode: String): AppError
    suspend fun savePin(pin: String): AppError
    fun clearLocalConfig()
}
