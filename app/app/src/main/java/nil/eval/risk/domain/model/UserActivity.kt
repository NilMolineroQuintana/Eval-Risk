package nil.eval.risk.domain.model

enum class UserActivity {
    STILL,
    WALKING,
    IN_VEHICLE,
    UNKNOWN,
}

data class ActivitySample(
    val activity: UserActivity,
    val confidence: Int,
    val timestamp: Long,
)
