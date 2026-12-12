package nil.eval.risk.domain.interfaces

import kotlinx.coroutines.flow.Flow
import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.domain.model.SeniorStatus

interface TelemetryRepository {
    suspend fun save(snapshot: ContextSnapshot)
    fun observeLatest(): Flow<ContextSnapshot?>

    fun observeSeniorStatus(seniorUid: String): Flow<SeniorStatus>
}
