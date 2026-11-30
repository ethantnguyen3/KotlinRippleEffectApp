package com.example.rippleeffect

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

// wraps Firebase Auth so screens never talk to Firebase directly
object AuthRepository {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    // null when nobody is signed in
    val currentUser: FirebaseUser? get() = auth.currentUser

    suspend fun signUp(email: String, password: String): Result<FirebaseUser> = runCatching {
        val user = auth.createUserWithEmailAndPassword(email, password).await().user
            ?: error("No user returned")
        // firebase emails the verification link itself, no email service needed.
        // if sending fails the account still exists and they can tap "resend"
        runCatching { user.sendEmailVerification().await() }
        user
    }

    // true once the user has tapped the link in their email
    val isEmailVerified: Boolean get() = auth.currentUser?.isEmailVerified == true

    // emails use the app's language when firebase supports it
    fun setLanguage(languageTag: String) {
        auth.setLanguageCode(languageTag)
    }

    suspend fun resendVerificationEmail(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: error("Not signed in")
        user.sendEmailVerification().await()
    }

    // asks firebase again whether the email is verified. the token refresh matters:
    // firestore rules read "email_verified" from the token, not from the account
    suspend fun refreshEmailVerified(): Result<Boolean> = runCatching {
        val user = auth.currentUser ?: error("Not signed in")
        user.reload().await()
        val verified = auth.currentUser?.isEmailVerified == true
        if (verified) auth.currentUser?.getIdToken(true)?.await()
        verified
    }

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await().user
            ?: error("No user returned")
    }

    fun signOut() = auth.signOut()
}