package com.example.pawhome.data.repository

import com.example.pawhome.data.model.ChatMessage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

object CommunityChatRepository {
    private val db = FirebaseFirestore.getInstance()
    private val messagesRef = db.collection("community_messages")

    /** Jumlah pesan terakhir yang dimuat per halaman (pagination sederhana, ambil terbaru). */
    private const val PAGE_SIZE = 50L

    /**
     * Pasang listener realtime untuk pesan-pesan terbaru di Chat Komunitas.
     * [onUpdate] dipanggil setiap kali ada perubahan (pesan baru masuk), dengan daftar
     * pesan terurut dari yang paling lama ke paling baru (siap ditampilkan top-to-bottom).
     *
     * Kembalikan [ListenerRegistration] supaya bisa di-remove() saat screen di-dispose
     * (penting untuk mencegah listener menumpuk / boros read quota).
     */
    fun listenToMessages(onUpdate: (List<ChatMessage>) -> Unit): ListenerRegistration {
        return messagesRef
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(PAGE_SIZE)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val messages = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ChatMessage::class.java)?.copy(id = doc.id)
                }.sortedBy { it.timestamp } // balik urutan jadi lama → baru untuk tampilan chat
                onUpdate(messages)
            }
    }

    suspend fun sendMessage(message: ChatMessage): Result<Unit> {
        return try {
            val docRef = messagesRef.document()
            messagesRef.document(docRef.id).set(message.copy(id = docRef.id)).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(messageId: String): Result<Unit> {
        return try {
            messagesRef.document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
