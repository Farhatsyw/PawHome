package com.example.pawhome.data.repository

import android.net.Uri
import android.util.Log
import com.example.pawhome.data.model.Pet
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object PetRepository {
    private val db = FirebaseFirestore.getInstance()
    private val petsRef = db.collection("pets")

    // Cloudinary Configs
    private const val CLOUD_NAME = "dlqcqkvve"
    private const val UPLOAD_PRESET = "t8rxvx6y"

    /**
     * Fetch all published pets.
     * NOTE: The compound query (status + orderBy createdAt) requires a Firestore composite index.
     * If the index doesn't exist yet, we fall back to a simple status filter and sort in-memory.
     */
    suspend fun getPublishedPets(): List<Pet> {
        return try {
            // Try compound query first (needs composite index in Firestore)
            val snapshot = petsRef
                .whereEqualTo("status", "published")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Pet::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.w("PetRepository", "Composite index missing or query failed, falling back: ${e.message}")
            // Fallback: filter by status only, sort in-memory
            try {
                val snapshot = petsRef
                    .whereEqualTo("status", "published")
                    .get().await()
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Pet::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.createdAt }
            } catch (e2: Exception) {
                Log.e("PetRepository", "getPublishedPets fallback also failed: ${e2.message}", e2)
                emptyList()
            }
        }
    }

    suspend fun getPendingPets(): List<Pet> {
        return try {
            val snapshot = petsRef
                .whereEqualTo("status", "waiting_verification")
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Pet::class.java)?.copy(id = doc.id)
            }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            Log.e("PetRepository", "getPendingPets failed: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun getPetsByOwnerId(ownerId: String): List<Pet> {
        return try {
            val snapshot = petsRef
                .whereEqualTo("ownerId", ownerId)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Pet::class.java)?.copy(id = doc.id)
            }.sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            Log.e("PetRepository", "getPetsByOwnerId failed: ${e.message}", e)
            emptyList()
        }
    }

    // Unfiltered fetch of every pet document, used for admin statistics (all statuses, all owners)
    suspend fun getAllPets(): List<Pet> {
        return try {
            val snapshot = petsRef.get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Pet::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("PetRepository", "getAllPets failed: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun getPetsByCategory(category: String): List<Pet> {
        return try {
            // Try compound query first
            val snapshot = petsRef
                .whereEqualTo("status", "published")
                .whereEqualTo("category", category)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Pet::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.w("PetRepository", "getPetsByCategory compound query failed, falling back: ${e.message}")
            // Fallback: filter in-memory
            try {
                val snapshot = petsRef
                    .whereEqualTo("status", "published")
                    .whereEqualTo("category", category)
                    .get().await()
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Pet::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.createdAt }
            } catch (e2: Exception) {
                emptyList()
            }
        }
    }

    suspend fun getPetById(id: String): Pet? {
        return try {
            val doc = petsRef.document(id).get().await()
            doc.toObject(Pet::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun searchPets(query: String): List<Pet> {
        return try {
            val all = getPublishedPets()
            val q = query.lowercase()
            all.filter { pet ->
                pet.name.lowercase().contains(q) ||
                        pet.breed.lowercase().contains(q) ||
                        pet.city.lowercase().contains(q) ||
                        pet.category.lowercase().contains(q)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addPet(pet: Pet, imageUri: Uri?, context: android.content.Context): Result<String> {
        return try {
            var imageUrl = ""
            if (imageUri != null) {
                // Upload to Cloudinary using standard multipart post
                val uploadUrl = uploadImageToCloudinary(imageUri, context) ?: throw Exception("Failed to upload image to Cloudinary")
                imageUrl = uploadUrl
            }
            val petWithImage = pet.copy(imageUrl = imageUrl)
            val docRef = petsRef.add(petWithImage).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e("PetRepository", "addPet failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    /** Admin upload — skips verification, status is immediately "published". */
    suspend fun addPetByAdmin(pet: Pet, imageUri: Uri?, context: android.content.Context): Result<String> {
        return try {
            var imageUrl = ""
            if (imageUri != null) {
                val uploadUrl = uploadImageToCloudinary(imageUri, context)
                    ?: throw Exception("Failed to upload image to Cloudinary")
                imageUrl = uploadUrl
            }
            val petWithImage = pet.copy(imageUrl = imageUrl, status = "published")
            val docRef = petsRef.add(petWithImage).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e("PetRepository", "addPetByAdmin failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    private suspend fun uploadImageToCloudinary(uri: Uri, context: android.content.Context): String? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val inputStream: InputStream = contentResolver.openInputStream(uri) ?: return@withContext null

            val url = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
            val conn = url.openConnection() as HttpURLConnection
            val boundary = "Boundary-${UUID.randomUUID()}"
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.doInput = true
            conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

            val outputStream = DataOutputStream(conn.outputStream)

            // Write upload_preset
            writeFormField(outputStream, boundary, "upload_preset", UPLOAD_PRESET)

            // Write file field
            outputStream.writeBytes("--$boundary\r\n")
            outputStream.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"pet_image.jpg\"\r\n")
            outputStream.writeBytes("Content-Type: image/jpeg\r\n\r\n")

            val buffer = ByteArray(1024)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                outputStream.write(buffer, 0, bytesRead)
            }
            outputStream.writeBytes("\r\n")
            outputStream.writeBytes("--$boundary--\r\n")
            outputStream.flush()
            outputStream.close()
            inputStream.close()

            val responseCode = conn.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val resStream = conn.inputStream
                val responseText = resStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)
                json.getString("secure_url") // Retrieve the Cloudinary CDN image URL
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun writeFormField(outputStream: DataOutputStream, boundary: String, name: String, value: String) {
        outputStream.writeBytes("--$boundary\r\n")
        outputStream.writeBytes("Content-Disposition: form-data; name=\"$name\"\r\n\r\n")
        outputStream.writeBytes("$value\r\n")
    }

    suspend fun approvePet(petId: String): Result<Unit> {
        return try {
            petsRef.document(petId).update("status", "published").await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("PetRepository", "approvePet failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun rejectPet(petId: String, reason: String): Result<Unit> {
        return try {
            petsRef.document(petId).update(
                mapOf("status" to "rejected", "rejectionReason" to reason)
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePet(petId: String): Result<Unit> {
        return try {
            petsRef.document(petId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update an existing pet's data, used when an owner edits a previously rejected listing.
     * If a new image is selected, it's uploaded to Cloudinary and replaces the old imageUrl.
     * Status is reset to "waiting_verification" so admin re-reviews the edited listing.
     */
    suspend fun updatePet(
        petId: String,
        pet: Pet,
        newImageUri: Uri?,
        context: android.content.Context
    ): Result<Unit> {
        return try {
            var imageUrl = pet.imageUrl
            if (newImageUri != null) {
                val uploadedUrl = uploadImageToCloudinary(newImageUri, context)
                    ?: throw Exception("Failed to upload image to Cloudinary")
                imageUrl = uploadedUrl
            }
            val updatedPet = pet.copy(
                imageUrl = imageUrl,
                status = "waiting_verification",
                rejectionReason = ""
            )
            petsRef.document(petId).set(updatedPet).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("PetRepository", "updatePet failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getFavoritesByIds(ids: List<String>): List<Pet> {
        if (ids.isEmpty()) return emptyList()
        return try {
            ids.chunked(10).flatMap { chunk ->
                val snapshot = petsRef.whereIn("__name__", chunk).get().await()
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Pet::class.java)?.copy(id = doc.id)
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}