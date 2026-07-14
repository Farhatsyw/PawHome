package com.example.pawhome.ui.screen.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider

/**
 * Web Client ID dari Firebase Console > Project Settings > Your apps
 * (atau dari google-services.json, oauth_client dengan client_type = 3).
 */
private const val WEB_CLIENT_ID = "645342287424-0m3nlh1blptue2isdn5r0uieheeuuapi.apps.googleusercontent.com"

/**
 * Memunculkan dialog pilih akun Google lewat Credential Manager, lalu mengembalikan
 * [AuthCredential] Firebase yang siap dipakai untuk AuthRepository.signInWithGoogle().
 *
 * Mengembalikan null jika user membatalkan dialog atau terjadi error (sudah di-log).
 */
suspend fun getGoogleAuthCredential(context: Context): AuthCredential? {
    val credentialManager = CredentialManager.create(context)

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false) // tampilkan semua akun Google di device, bukan cuma yang sudah pernah dipakai
        .setServerClientId(WEB_CLIENT_ID)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return try {
        val result = credentialManager.getCredential(context = context, request = request)
        val credential = result.credential

        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
        } else {
            Log.e("GoogleSignIn", "Tipe credential tidak dikenali: ${credential.type}")
            null
        }
    } catch (e: GetCredentialException) {
        Log.e("GoogleSignIn", "Gagal mendapatkan credential: ${e.message}")
        null
    } catch (e: GoogleIdTokenParsingException) {
        Log.e("GoogleSignIn", "Gagal parsing Google ID token: ${e.message}")
        null
    }
}
