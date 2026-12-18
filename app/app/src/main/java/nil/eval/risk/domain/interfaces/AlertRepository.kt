package nil.eval.risk.domain.interfaces

import kotlinx.coroutines.flow.Flow
import nil.eval.risk.domain.model.SeniorAlert

interface AlertRepository {
    suspend fun savePending(alert: SeniorAlert)
    suspend fun sendPending()

    suspend fun saveReceived(alert: SeniorAlert): Boolean

    fun observeAlerts(): Flow<List<SeniorAlert>>
    suspend fun clear()
}
