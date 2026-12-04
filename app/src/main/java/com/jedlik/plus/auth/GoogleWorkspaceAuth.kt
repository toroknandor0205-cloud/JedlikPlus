package com.jedlik.plus.auth

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.jedlik.plus.data.UserPreferences
import com.jedlik.plus.data.UserRole

data class GoogleAuthResult(
    val email: String,
    val displayName: String,
    val role: UserRole
)

object GoogleWorkspaceAuth {

    fun createClient(context: Context): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun signInIntent(context: Context): Intent = createClient(context).signInIntent

    fun silentAccount(context: Context): GoogleSignInAccount? =
        GoogleSignIn.getLastSignedInAccount(context)

    fun parseResult(data: Intent?): GoogleAuthResult {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        val account = try {
            task.getResult(ApiException::class.java)
        } catch (e: ApiException) {
            throw IllegalStateException(googleErrorMessage(e.statusCode), e)
        } ?: throw IllegalStateException("Nem érkezett Google-fiók")

        val email = account.email?.trim()?.lowercase()
            ?: throw IllegalStateException("A Google-fiókhoz nincs e-mail cím")

        if (!UserPreferences.isAllowedEmail(email)) {
            throw IllegalStateException(
                "Csak iskolai Workspace fiók engedélyezett:\n@students.jedlik.eu vagy @jedlik.eu\n\nMostani: $email"
            )
        }

        val role = when {
            email.endsWith("@students.jedlik.eu") -> UserRole.STUDENT
            else -> UserRole.TEACHER
        }
        val name = account.displayName?.trim().orEmpty()
            .ifBlank { email.substringBefore("@") }

        return GoogleAuthResult(email = email, displayName = name, role = role)
    }

    fun signOut(context: Context, onDone: () -> Unit = {}) {
        createClient(context).signOut().addOnCompleteListener { onDone() }
    }

    private fun googleErrorMessage(code: Int): String = when (code) {
        12501 -> "Bejelentkezés megszakítva"
        7 -> "Nincs hálózat – ellenőrizd az internetet"
        10 -> "Alkalmazás konfiguráció hiba (Google Sign-In)"
        else -> "Google bejelentkezés sikertelen (kód: $code)"
    }
}
