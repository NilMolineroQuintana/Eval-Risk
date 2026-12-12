package nil.eval.risk.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import nil.eval.risk.data.dao.ContextSnapshotDao
import nil.eval.risk.data.entity.toDomain
import nil.eval.risk.data.entity.toEntity
import nil.eval.risk.domain.interfaces.TelemetryRepository
import nil.eval.risk.domain.model.ContextSnapshot
import nil.eval.risk.domain.model.SafeZone
import nil.eval.risk.domain.model.SeniorStatus
import nil.eval.risk.domain.model.UserActivity
import javax.inject.Inject

class TelemetryRepositoryImpl @Inject constructor(
    private val dao: ContextSnapshotDao,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : TelemetryRepository {

    private val TAG = "TelemetryRepository"

    override suspend fun save(snapshot: ContextSnapshot) {
        val id = snapshot.timestamp.toString()
        dao.insert(snapshot.toEntity())
        Log.d(TAG, "save: snapshot id=$id dentro=${snapshot.insideZone} distancia=${snapshot.distance} actividad=${snapshot.activity}")

        val uid = firebaseAuth.currentUser?.uid ?: return
        val userDoc = firestore.collection("users").document(uid)

        firestore.batch()
            .set(userDoc.collection("snapshots").document(id), snapshot)
            .set(userDoc, mapOf("lastStatus" to snapshot), SetOptions.merge())
            .commit()
            .addOnFailureListener { e -> Log.e(TAG, "save: error al subir el snapshot id=$id", e) }
    }

    override fun observeLatest(): Flow<ContextSnapshot?> =
        dao.observeLatest().map { it?.toDomain() }

    override fun observeSeniorStatus(seniorUid: String): Flow<SeniorStatus> = callbackFlow {
        val registration = firestore.collection("users").document(seniorUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) trySend(snapshot.toSeniorStatus())
            }
        awaitClose { registration.remove() }
    }

    private fun DocumentSnapshot.toSeniorStatus(): SeniorStatus {
        val zoneLatitude = getDouble("safeZone.latitude")
        val zoneLongitude = getDouble("safeZone.longitude")
        val zoneRadius = getDouble("safeZone.radius")
        val zone = if (zoneLatitude != null && zoneLongitude != null && zoneRadius != null) {
            SafeZone(zoneLatitude, zoneLongitude, zoneRadius.toFloat())
        } else null

        return SeniorStatus(
            zone = zone,
            latitude = getDouble("lastStatus.latitude"),
            longitude = getDouble("lastStatus.longitude"),
            gpsAccuracy = getDouble("lastStatus.gpsAccuracy")?.toFloat() ?: 0f,
            timestamp = getLong("lastStatus.timestamp") ?: 0L,
            batteryLevel = getLong("lastStatus.batteryLevel")?.toInt() ?: 0,
            activity = UserActivity.entries.find { it.name == getString("lastStatus.activity") }
                ?: UserActivity.UNKNOWN,
        )
    }
}
