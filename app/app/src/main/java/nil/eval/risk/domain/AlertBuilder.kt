package nil.eval.risk.domain

import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.domain.model.SeniorAlert
import nil.eval.risk.domain.model.SnapshotTrigger
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

const val ALERT_METHOD = "rules"

fun buildAlert(previous: ContextSnapshot?, snapshot: ContextSnapshot): SeniorAlert? {
    if (previous == null) return null

    val hasZone = previous.zoneRadius > 0f && snapshot.zoneRadius > 0f

    if (snapshot.trigger == SnapshotTrigger.START) {
        val since = SimpleDateFormat("dd/MM 'a las' HH:mm", Locale.getDefault()).format(Date(previous.timestamp))
        val zone = when {
            snapshot.zoneRadius <= 0f -> ""
            snapshot.insideZone -> " Ahora está dentro de la zona segura."
            else -> " Ahora está fuera de la zona segura."
        }
        return alert(snapshot, "La app se ha vuelto a activar", "Ha estado sin enviar datos desde el $since.$zone", "MEDIUM")
    }

    if (!hasZone || previous.insideZone == snapshot.insideZone) return null

    val distance = "Está a ${snapshot.distance.roundToInt()} m del centro de la zona."
    return if (snapshot.insideZone) {
        alert(snapshot, "Ha vuelto a la zona segura", distance, "LOW")
    } else {
        alert(snapshot, "Ha salido de la zona segura", distance, "HIGH")
    }
}

private fun alert(snapshot: ContextSnapshot, title: String, description: String, riskLevel: String) =
    SeniorAlert(
        id = snapshot.timestamp.toString(),
        title = title,
        description = description,
        riskLevel = riskLevel,
        method = ALERT_METHOD,
        detectedAt = snapshot.timestamp,
    )
