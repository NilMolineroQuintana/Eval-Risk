package nil.eval.risk.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import nil.eval.risk.AppError
import nil.eval.risk.domain.interfaces.LinkRepository
import nil.eval.risk.domain.model.LinkCode
import nil.eval.risk.domain.model.LinkCodeFormat
import java.util.Date
import kotlin.random.Random

class LinkRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
) : LinkRepository {

    private fun codeDoc(code: String) = firestore.collection(CODES).document(code)

    override suspend fun createLinkCode(): LinkCode? {
        val uid = firebaseAuth.currentUser?.uid ?: return null

        return try {
            repeat(MAX_ATTEMPTS) {
                val code = randomCode()
                val ref = codeDoc(code)
                val now = System.currentTimeMillis()
                val expiresAt = now + LinkCodeFormat.TTL_MS

                val created = withTimeout(TIMEOUT_MS) {
                    firestore.runTransaction<Boolean> { tx ->
                        val current = tx.get(ref)
                        val currentExpiry = current.getTimestamp("expiresAt")?.toDate()?.time ?: 0L
                        if (current.exists() && currentExpiry > now) return@runTransaction false
                        tx.set(
                            ref,
                            mapOf(
                                "seniorUid" to uid,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "expiresAt" to Timestamp(Date(expiresAt)),
                            )
                        )
                        true
                    }.await()
                }
                if (created) return LinkCode(code, expiresAt)
            }
            Log.w(TAG, "No se ha encontrado un código libre tras $MAX_ATTEMPTS intentos")
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "No se ha podido crear el código de vinculación", e)
            null
        }
    }

    override fun observeClaimed(code: String): Flow<Boolean> = callbackFlow {
        val registration = codeDoc(code).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.getString("claimedBy") != null)
        }
        awaitClose { registration.remove() }
    }

    override fun deleteLinkCode(code: String) {
        codeDoc(code).delete().addOnFailureListener { e ->
            Log.w(TAG, "No se ha podido borrar el código de vinculación", e)
        }
    }

    override suspend fun linkWithCode(code: String): AppError {
        val uid = firebaseAuth.currentUser?.uid ?: return AppError.NotLoggedIn
        if (!LinkCodeFormat.isValid(code)) return AppError.Link.InvalidCode

        val ref = codeDoc(code)
        return try {
            withTimeout(TIMEOUT_MS) {
                firestore.runTransaction<AppError> { tx ->
                    val snapshot = tx.get(ref)
                    val seniorUid = snapshot.getString("seniorUid")
                    val expiresAt = snapshot.getTimestamp("expiresAt")?.toDate()?.time ?: 0L

                    when {
                        !snapshot.exists() || seniorUid == null -> AppError.Link.InvalidCode
                        snapshot.getString("claimedBy") != null -> AppError.Link.InvalidCode
                        expiresAt < System.currentTimeMillis() -> AppError.Link.InvalidCode
                        seniorUid == uid -> AppError.Link.SelfLink
                        else -> {
                            val link = firestore.collection(LINKS).document("${seniorUid}_$uid")
                            tx.set(
                                link,
                                mapOf(
                                    "seniorUid" to seniorUid,
                                    "caregiverUid" to uid,
                                    "code" to code,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                            tx.update(ref, "claimedBy", uid)
                            AppError.Ok
                        }
                    }
                }.await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Error al vincular con el código", e)
            AppError.Network
        }
    }

    override suspend fun getLinkedSeniorUid(): String? {
        val uid = firebaseAuth.currentUser?.uid ?: return null

        return try {
            val result = withTimeoutOrNull(TIMEOUT_MS) {
                firestore.collection(LINKS)
                    .whereEqualTo("caregiverUid", uid)
                    .limit(1)
                    .get()
                    .await()
            }
            result?.documents?.firstOrNull()?.getString("seniorUid")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "No se ha podido consultar el Senior vinculado", e)
            null
        }
    }

    private fun randomCode(): String =
        Random.nextInt(0, 1_000_000).toString().padStart(LinkCodeFormat.LENGTH, '0')

    companion object {
        private const val TAG = "LinkRepository"
        private const val CODES = "linkCodes"
        private const val LINKS = "links"
        private const val MAX_ATTEMPTS = 5
        private const val TIMEOUT_MS = 10_000L
    }
}
