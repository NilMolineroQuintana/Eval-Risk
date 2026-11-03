package nil.eval.risk.data.repository

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import kotlinx.coroutines.tasks.await
import nil.eval.risk.AppError
import nil.eval.risk.domain.interfaces.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {
    override suspend fun registerUser(email: String, password: String): AppError {
        return try {
            firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            AppError.Ok
        } catch (e: FirebaseAuthUserCollisionException) {
            AppError.Auth.UserAlreadyExists
        } catch (e: FirebaseNetworkException) {
            AppError.Network
        } catch (e: Exception) {
            AppError.Unknown
        }
    }

    override suspend fun loginUser(email: String, password: String): AppError {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            AppError.Ok
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AppError.Auth.InvalidCredentials
        } catch (e: FirebaseAuthInvalidUserException) {
            AppError.Auth.InvalidCredentials
        } catch (e: FirebaseNetworkException) {
            AppError.Network
        } catch (e: Exception) {
            AppError.Unknown
        }
    }

    override suspend fun recoverPassword(email: String): AppError {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            AppError.Ok
        } catch (e: FirebaseNetworkException) {
            AppError.Network
        } catch (e: Exception) {
            AppError.Unknown
        }
    }

    override fun logout(): AppError {
        firebaseAuth.signOut()
        return AppError.Ok
    }

    override fun isLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }
}