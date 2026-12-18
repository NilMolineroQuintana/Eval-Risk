package nil.eval.risk.domain.interfaces

import nil.eval.risk.AppError
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.domain.model.UserConfig

interface UserRepository {
    suspend fun syncFromCloud(): Boolean
    suspend fun getUserConfig(): UserConfig
    suspend fun saveMode(mode: String): AppError
    suspend fun savePin(pin: String): AppError
    suspend fun getSafeZone(): SafeZone?
    suspend fun saveSafeZone(zone: SafeZone): AppError
    suspend fun saveFcmFid(fid: String? = null): AppError
    suspend fun clearFcmFid()
    fun clearLocalConfig()
}
