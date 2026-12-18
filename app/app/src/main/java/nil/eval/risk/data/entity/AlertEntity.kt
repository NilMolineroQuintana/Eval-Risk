package nil.eval.risk.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import nil.eval.risk.domain.model.SeniorAlert

@Entity(
    tableName = "alerts"
)
data class AlertEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val riskLevel: String,
    val method: String,
    val detectedAt: Long,
    val sent: Boolean,
)

fun AlertEntity.toDomain() = SeniorAlert(
    id = id,
    title = title,
    description = description,
    riskLevel = riskLevel,
    method = method,
    detectedAt = detectedAt,
)

fun SeniorAlert.toEntity(sent: Boolean) = AlertEntity(
    id = id,
    title = title,
    description = description,
    riskLevel = riskLevel,
    method = method,
    detectedAt = detectedAt,
    sent = sent,
)
