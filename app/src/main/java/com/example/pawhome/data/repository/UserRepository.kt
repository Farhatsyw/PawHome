package com.example.pawhome.data.repository

import com.example.pawhome.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

enum class BanDuration(val label: String, val millis: Long) {
    ONE_WEEK("1 Minggu", 7L * 24 * 60 * 60 * 1000),
    ONE_MONTH("1 Bulan", 30L * 24 * 60 * 60 * 1000),
    ONE_YEAR("1 Tahun", 365L * 24 * 60 * 60 * 1000),
    FIVE_YEARS("5 Tahun", 5L * 365 * 24 * 60 * 60 * 1000),
    TEN_YEARS("10 Tahun", 10L * 365 * 24 * 60 * 60 * 1000)
}

object UserRepository {
    private val db = FirebaseFirestore.getInstance()
    private val usersRef = db.collection("users")

    suspend fun addFavorite(userId: String, petId: String): Result<Unit> {
        return try {
            val doc = usersRef.document(userId).get().await()
            val current = doc.toObject(User::class.java)
            val favorites = (current?.favoriteIds ?: emptyList()).toMutableList()
            if (!favorites.contains(petId)) favorites.add(petId)
            usersRef.document(userId).update("favoriteIds", favorites).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFavorite(userId: String, petId: String): Result<Unit> {
        return try {
            val doc = usersRef.document(userId).get().await()
            val current = doc.toObject(User::class.java)
            val favorites = (current?.favoriteIds ?: emptyList()).toMutableList()
            favorites.remove(petId)
            usersRef.document(userId).update("favoriteIds", favorites).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserFavoriteIds(userId: String): List<String> {
        return try {
            val doc = usersRef.document(userId).get().await()
            doc.toObject(User::class.java)?.favoriteIds ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllUsers(): List<User> {
        return try {
            val snapshot = usersRef.orderBy("createdAt").get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(User::class.java)?.copy(uid = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun banUser(uid: String, durationMillis: Long): Result<Unit> {
        return try {
            val bannedUntil = System.currentTimeMillis() + durationMillis
            usersRef.document(uid).update("bannedUntil", bannedUntil).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unbanUser(uid: String): Result<Unit> {
        return try {
            usersRef.document(uid).update("bannedUntil", 0L).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Menambah adoptionCount milik user (pengadopsi) sebanyak 1.
     * Dipanggil saat pengajuan adopsi disetujui oleh pemilik pet.
     */
    suspend fun deleteUser(uid: String): Result<Unit> {
        return try {
            usersRef.document(uid).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun incrementAdoptionCount(uid: String): Result<Unit> {
        return try {
            val doc = usersRef.document(uid).get().await()
            val current = doc.toObject(User::class.java)?.adoptionCount ?: 0
            usersRef.document(uid).update("adoptionCount", current + 1).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUser(uid: String): User? {
        return try {
            val doc = usersRef.document(uid).get().await()
            doc.toObject(User::class.java)?.copy(uid = doc.id)
        } catch (e: Exception) {
            null
        }
    }
}