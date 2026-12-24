package com.example.data.remote

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.core.isFirebaseConfigured
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AuthResultState {
    data class Success(val user: FirebaseUser) : AuthResultState
    data object Cancelled : AuthResultState
    data class Error(val message: String) : AuthResultState
}

object AuthManager {
    private const val TAG = "Auth"
    private const val PRIMARY_ADMIN_EMAIL = "vorisstv@gmail.com"

    private fun getWebClientId(context: Context): String? {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId == 0) return null
        return try {
            context.getString(resId).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun attemptSilentSignIn(context: Context): FirebaseUser? {
        if (!isFirebaseConfigured(context)) return null
        Firebase.auth.currentUser?.let { return it }
        val clientId = getWebClientId(context) ?: return null
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        return try {
            val cred = credentialManager.getCredential(context, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val res = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                res.user
            } else {
                null
            }
        } catch (e: NoCredentialException) {
            Log.d(TAG, "No authorized Google credentials available for silent sign-in: ${e.message}")
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Silent sign-in unavailable: ${e.message}")
            null
        }
    }

    suspend fun signInWithGoogleInteractive(activity: Activity): AuthResultState {
        if (!isFirebaseConfigured(activity)) {
            return AuthResultState.Error("Firebase configuration missing (google-services.json). Continue in Guest Mode.")
        }
        val clientId = getWebClientId(activity)
            ?: return AuthResultState.Error("Google Sign-In configuration missing: default_web_client_id not found")
        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val res = Firebase.auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token, null)
                ).await()
                val user = res.user
                if (user != null) {
                    AuthResultState.Success(user)
                } else {
                    AuthResultState.Error("Google sign-in returned null user.")
                }
            } else {
                AuthResultState.Error("Unexpected credential type.")
            }
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account found on device: ${e.message}")
            AuthResultState.Error("Bu cihazda Google hesabı tapılmadı. Əvvəlcə cihaz ayarlarında Google hesabı əlavə edin.")
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            AuthResultState.Cancelled
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            AuthResultState.Error(e.localizedMessage ?: "Google Sign-In failed")
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            try {
                val credentialManager = CredentialManager.create(context)
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                if (isFirebaseConfigured(context)) {
                    runCatching { Firebase.auth.signOut() }
                }
            }
        }
    }

    suspend fun deleteAuthenticatedAccount(
        activity: Activity?,
        cloudCleanup: suspend (uid: String) -> Unit
    ): Result<Unit> {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
            ?: return Result.failure(IllegalStateException("No signed-in user."))

        return try {
            val uid = user.uid
            val lastSignIn = user.metadata?.lastSignInTimestamp ?: 0L
            val isStaleSession = (System.currentTimeMillis() - lastSignIn) > 4 * 60_000L

            if (isStaleSession && activity != null) {
                val clientId = getWebClientId(activity)
                if (clientId != null) {
                    val credentialManager = CredentialManager.create(activity)
                    val option = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
                    val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
                    val cred = credentialManager.getCredential(activity, request).credential
                    if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                        user.reauthenticate(GoogleAuthProvider.getCredential(token, null)).await()
                    }
                }
            }

            cloudCleanup(uid)
            user.delete().await()

            withContext(NonCancellable) {
                activity?.let { act ->
                    try {
                        CredentialManager.create(act).clearCredentialState(ClearCredentialStateRequest())
                    } catch (_: Exception) {
                    }
                }
            }
            Result.success(Unit)
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credentials found for account deletion re-auth: ${e.message}")
            Result.failure(e)
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Account deletion re-authentication cancelled: ${e.message}", e)
            Result.failure(e)
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            Log.w(TAG, "Recent login required for account deletion", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete authenticated account", e)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(context: Context, user: FirebaseUser?): Boolean {
        if (user == null) return false
        if (user.email.equals(PRIMARY_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        if (!isFirebaseConfigured(context)) return false
        return try {
            val db = FirebaseFirestore.getInstance(context.applicationContext.getString(R.string.firestore_database_id))
            val doc = db.collection("admins").document(user.uid).get().await()
            doc.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }
}
