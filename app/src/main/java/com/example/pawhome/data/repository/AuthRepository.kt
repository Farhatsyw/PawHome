package com.example.pawhome.data.repository

import com.example.pawhome.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.AuthCredential
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // In-memory cache to avoid repeated Firestore reads
    private var cachedUser: User? = null

    val currentUserId: String?
        get() = auth.currentUser?.uid

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val uid = result.user?.uid ?: throw Exception("Login failed")
            val user = getUserById(uid) ?: throw Exception("User data not found")
            if (user.bannedUntil > System.currentTimeMillis()) {
                auth.signOut()
                val untilDate = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
                    .format(java.util.Date(user.bannedUntil))
                throw Exception("Akun Anda dibanned sampai $untilDate")
            }
            cachedUser = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val uid = result.user?.uid ?: throw Exception("Register failed")

            val user = User(
                uid = uid,
                name = name.trim(),
                email = email.trim(),
                phone = "",
                address = "",
                bio = "",
                authProvider = "email",
                role = "user"
            )
            db.collection("users").document(uid).set(user).await()
            cachedUser = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sign-in/sign-up dengan Google lewat Firebase Auth Credential.
     * Panggil ini setelah mendapat [AuthCredential] dari Credential Manager / Google Identity SDK.
     * Jika user baru, dokumen Firestore otomatis dibuat dengan data dari akun Google.
     */
    suspend fun signInWithGoogle(credential: AuthCredential): Result<User> {
        return try {
            val result = auth.signInWithCredential(credential).await()
            val fbUser = result.user ?: throw Exception("Login Google gagal")
            val uid = fbUser.uid

            val existingUser = getUserById(uid)
            val user = if (existingUser != null) {
                existingUser
            } else {
                val newUser = User(
                    uid = uid,
                    name = fbUser.displayName ?: "",
                    email = fbUser.email ?: "",
                    photoUrl = fbUser.photoUrl?.toString() ?: "",
                    authProvider = "google",
                    role = "user"
                )
                db.collection("users").document(uid).set(newUser).await()
                newUser
            }

            if (user.bannedUntil > System.currentTimeMillis()) {
                auth.signOut()
                val untilDate = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale("id", "ID"))
                    .format(java.util.Date(user.bannedUntil))
                throw Exception("Akun Anda dibanned sampai $untilDate")
            }

            cachedUser = user
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUser(): User? {
        val uid = auth.currentUser?.uid ?: return null
        // Return cache if same user, otherwise fetch from Firestore
        if (cachedUser?.uid == uid) return cachedUser
        val user = getUserById(uid)
        cachedUser = user
        return user
    }

    /** Force-refresh user data from Firestore and update cache. */
    suspend fun refreshCurrentUser(): User? {
        val uid = auth.currentUser?.uid ?: return null
        val user = getUserById(uid)
        cachedUser = user
        return user
    }

    private suspend fun getUserById(uid: String): User? {
        return try {
            val doc = db.collection("users").document(uid).get().await()
            doc.toObject(User::class.java)?.copy(uid = uid)
        } catch (e: Exception) {
            null
        }
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun logout() {
        cachedUser = null
        auth.signOut()
    }
}