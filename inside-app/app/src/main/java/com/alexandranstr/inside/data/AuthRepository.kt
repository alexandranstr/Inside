package com.alexandranstr.inside.data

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

    suspend fun login(email: String, password: String): Result<String> = authCall {
        auth.signInWithEmailAndPassword(email.trim(), password).await().user!!.uid
    }

    suspend fun register(email: String, password: String): Result<String> = authCall {
        auth.createUserWithEmailAndPassword(email.trim(), password).await().user!!.uid
    }

    fun logout() {
        auth.signOut()
    }

    private suspend fun authCall(block: suspend () -> String): Result<String> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(Exception(e.toMessage(), e))
        }

    private fun Exception.toMessage(): String = when (this) {
        is FirebaseAuthWeakPasswordException -> "Password is too weak"
        is FirebaseAuthInvalidUserException -> "No account found for this email"
        is FirebaseAuthInvalidCredentialsException -> "Wrong email or password"
        is FirebaseAuthUserCollisionException -> "This email is already in use"
        is FirebaseNetworkException -> "No internet connection"
        is FirebaseTooManyRequestsException -> "Too many attempts. Try again later"
        else -> "Authentication failed"
    }
}
