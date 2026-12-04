package com.jedlik.plus.auth

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ApiException
import com.jedlik.plus.data.UserPreferences
import com.jedlik.plus.data.UserRole

data class GoogleAuthResult(
    val email: String,
    val displayName: String,
    val role: UserRole
)

object GoogleWorkspaceAuth {

    fun isPlayServicesOk(context: Context): String? {
        val code = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
        return if (code == ConnectionResult.SUCCESS) null
        else "Google Play Services hiányzik vagy elavult (kód: $code). Telepítsd / frissítsd a Play Services-t."
    }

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

    fun parseResult(resultCode: Int, data: Intent?): GoogleAuthResult {
        if (resultCode != Activity.RESULT_OK) {
            if (data != null) {
                try {
                    GoogleSignIn.getSignedInAccountFromIntent(data)
                        .getResult(ApiException::class.java)
                } catch (e: ApiException) {
                    throw IllegalStateException(googleErrorMessage(e.statusCode), e)
                } catch (_: Exception) {
                }
            }
            throw IllegalStateException(
                "Bejelentkezés megszakítva vagy sikertelen.\n\n" +
                    "• Válaszd a @students.jedlik.eu vagy @jedlik.eu fiókot\n" +
                    "• Ha azonnal bezárul a Google ablak: a debug SHA-1 nincs regisztrálva a Google Cloud Console-ban (lásd GOOGLE_SIGNIN.md)"
            )
        }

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
                "Csak iskolai Workspace fiók engedélyezett:\n" +
                    "@students.jedlik.eu vagy @jedlik.eu\n\nMostani: $email"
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
        12501 -> "Bejelentkezés megszakítva a Google ablakban"
        7 -> "Nincs hálózat – ellenőrizd az internetet"
        10 -> "Google Sign-In konfigurációs hiba (10).\n" +
            "A debug SHA-1 nincs hozzáadva a Google Cloud Console Android OAuth klienséhez.\n" +
            "Package: com.jedlik.plus\n" +
            "SHA-1: 2F:4A:38:D1:02:DD:E7:21:1A:58:52:27:10:43:CC:57:0A:B2:CA:3D"
        else -> "Google bejelentkezés sikertelen (kód: $code)"
    }
}
