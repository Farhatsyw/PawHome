package com.example.pawhome.data.repository

import com.example.pawhome.data.model.AdoptionRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

object AdoptionRepository {
    private val db = FirebaseFirestore.getInstance()
    private val adoptionsRef = db.collection("adoptions")

    suspend fun submitAdoption(request: AdoptionRequest): Result<String> {
        return try {
            val docRef = adoptionsRef.add(request).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserAdoptions(userId: String): List<AdoptionRequest> {
        return try {
            val snapshot = adoptionsRef
                .whereEqualTo("userId", userId)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(AdoptionRequest::class.java)?.copy(id = doc.id)
            }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllAdoptions(): List<AdoptionRequest> {
        return try {
            val snapshot = adoptionsRef
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await()

            val adoptions = snapshot.documents.mapNotNull { doc ->
                try {
                    doc.toObject(AdoptionRequest::class.java)?.copy(id = doc.id)
                } catch (e: Exception) {
                    android.util.Log.e("AdoptionRepo", "Error parsing document ${doc.id}: ${e.message}")
                    null
                }
            }
            android.util.Log.d("AdoptionRepo", "Loaded ${adoptions.size} adoptions")
            adoptions
        } catch (e: Exception) {
            android.util.Log.e("AdoptionRepo", "Error loading adoptions: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Mengambil semua pengajuan adopsi untuk pet-pet yang dimiliki oleh [ownerId],
     * digunakan agar pemilik pet (uploader) bisa melihat & meninjau pelamar adopsinya sendiri.
     */
    suspend fun getAdoptionsForOwner(ownerId: String): List<AdoptionRequest> {
        return try {
            val snapshot = adoptionsRef
                .whereEqualTo("petOwnerId", ownerId)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(AdoptionRequest::class.java)?.copy(id = doc.id)
            }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            android.util.Log.e("AdoptionRepo", "Error loading owner adoptions: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Mengambil pengajuan adopsi khusus untuk satu pet tertentu (dipakai saat melihat
     * pelamar dari satu listing spesifik).
     */
    suspend fun getAdoptionsForPet(petId: String): List<AdoptionRequest> {
        return try {
            val snapshot = adoptionsRef
                .whereEqualTo("petId", petId)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(AdoptionRequest::class.java)?.copy(id = doc.id)
            }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            android.util.Log.e("AdoptionRepo", "Error loading pet adoptions: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun updateAdoptionStatus(id: String, status: String, petId: String = ""): Result<Unit> {
        return try {
            adoptionsRef.document(id).update("status", status).await()
            // Jika adopsi disetujui, ubah status hewan menjadi 'adopted'
            // sehingga tidak muncul lagi di Home screen
            if (status == "approved" && petId.isNotEmpty()) {
                val petsRef = db.collection("pets")
                petsRef.document(petId).update("status", "adopted").await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}