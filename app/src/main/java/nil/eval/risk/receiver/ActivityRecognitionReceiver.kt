package nil.eval.risk.receiver

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.ActivityRecognitionResult
import com.google.android.gms.location.DetectedActivity
import dagger.hilt.android.AndroidEntryPoint
import nil.eval.risk.domain.interfaces.ActivityRepository
import nil.eval.risk.domain.model.ActivitySample
import nil.eval.risk.domain.model.UserActivity
import javax.inject.Inject

@AndroidEntryPoint
class ActivityRecognitionReceiver : BaseReceiver() {

    @Inject lateinit var activityRepository: ActivityRepository

    private val TAG = "ActivityRecognitionReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        if (!ActivityRecognitionResult.hasResult(intent)) return
        val result = ActivityRecognitionResult.extractResult(intent) ?: return

        val detected = result.mostProbableActivity
        val activity = toUserActivity(detected.type)
        Log.i(TAG, "onReceive: $activity (google=${detected.type}) confianza=${detected.confidence}")

        activityRepository.update(ActivitySample(activity, detected.confidence, result.time))
    }
}

// Único sitio donde se traduce el tipo de Google a nuestro modelo
fun toUserActivity(detectedType: Int): UserActivity = when (detectedType) {
    DetectedActivity.WALKING, DetectedActivity.ON_FOOT, DetectedActivity.RUNNING -> UserActivity.WALKING
    DetectedActivity.IN_VEHICLE, DetectedActivity.ON_BICYCLE -> UserActivity.IN_VEHICLE
    DetectedActivity.STILL -> UserActivity.STILL
    else -> UserActivity.UNKNOWN
}
