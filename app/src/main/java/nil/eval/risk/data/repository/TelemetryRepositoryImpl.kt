package nil.eval.risk.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import nil.eval.risk.data.dao.ContextSnapshotDao
import nil.eval.risk.data.entity.toDomain
import nil.eval.risk.data.entity.toEntity
import nil.eval.risk.domain.interfaces.TelemetryRepository
import nil.eval.risk.domain.model.ContextSnapshot
import javax.inject.Inject

class TelemetryRepositoryImpl @Inject constructor(
    private val dao: ContextSnapshotDao,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : TelemetryRepository {

    private val TAG = "TelemetryRepository"

    override suspend fun save(snapshot: ContextSnapshot) {
        val id = dao.insert(snapshot.toEntity())
        Log.d(TAG, "save: snapshot id=$id dentro=${snapshot.insideZone} distancia=${snapshot.distance} actividad=${snapshot.activity}")

        val uid = firebaseAuth.currentUser?.uid ?: return
        val userDoc = firestore.collection("users").document(uid)
        val data = snapshot.copy(id = id)

        firestore.batch()
            .set(userDoc.collection("snapshots").document(id.toString()), data)
            .set(userDoc, mapOf("lastStatus" to data), SetOptions.merge())
            .commit()
            .addOnFailureListener { e -> Log.e(TAG, "save: error al subir el snapshot id=$id", e) }
    }

    override fun observeLatest(): Flow<ContextSnapshot?> =
        dao.observeLatest().map { it?.toDomain() }
}
