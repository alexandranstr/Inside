package com.alexandranstr.inside.repository

import com.alexandranstr.inside.models.AuthFailure
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth) {

    val currentUserId: String?
        get() = auth.currentUser?.uid

    suspend fun login(email: String, password: String): AuthFailure? = authCall {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
    }

    suspend fun register(email: String, password: String): AuthFailure? = authCall {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()
    }

    suspend fun sendPasswordReset(email: String): AuthFailure? = authCall {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    fun logout() {
        auth.signOut()
    }

    private suspend fun authCall(block: suspend () -> Unit): AuthFailure? =
        try {
            block()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.toFailure()
        }

    private fun Exception.toFailure(): AuthFailure = when (this) {
        is FirebaseAuthWeakPasswordException -> AuthFailure.WEAK_PASSWORD
        is FirebaseAuthUserCollisionException -> AuthFailure.EMAIL_IN_USE
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> AuthFailure.INVALID_CREDENTIALS
        is FirebaseNetworkException -> AuthFailure.NETWORK
        is FirebaseTooManyRequestsException -> AuthFailure.TOO_MANY_REQUESTS
        else -> AuthFailure.UNKNOWN
    }
}
