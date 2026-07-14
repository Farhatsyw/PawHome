package com.example.pawhome.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class CommunityLinks(
    val whatsappLink: String = "",
    val discordLink: String = ""
)

object SettingsRepository {
    private val db = FirebaseFirestore.getInstance()
    private val settingsRef = db.collection("settings").document("community")

    suspend fun getCommunityLinks(): CommunityLinks {
        return try {
            val doc = settingsRef.get().await()
            doc.toObject(CommunityLinks::class.java) ?: CommunityLinks()
        } catch (e: Exception) {
            CommunityLinks()
        }
    }

    suspend fun updateCommunityLinks(whatsappLink: String, discordLink: String): Result<Unit> {
        return try {
            settingsRef.set(CommunityLinks(whatsappLink = whatsappLink, discordLink = discordLink)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
