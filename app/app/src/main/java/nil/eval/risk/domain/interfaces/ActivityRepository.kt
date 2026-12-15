package nil.eval.risk.domain.interfaces

import kotlinx.coroutines.flow.StateFlow
import nil.eval.risk.domain.model.ActivitySample

interface ActivityRepository {
    val lastActivity: StateFlow<ActivitySample?>
    fun start()
    fun stop()
    fun update(sample: ActivitySample)
}
